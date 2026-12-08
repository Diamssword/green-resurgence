package com.diamssword.greenresurgence.render.images;

import com.diamssword.greenresurgence.GreenResurgence;
import com.mojang.blaze3d.platform.NativeImage;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;

public class TextureCache {

	private static final int MAX_CONCURRENT_LOADS = 2;
	private static final int MAX_QUEUED_LOADS = 32;
	private static final int MAX_IMAGE_DIMENSION = 1920;
	private static final long CONNECT_TIMEOUT_MS = 10_000L;
	private static final long READ_TIMEOUT_MS = 15_000L;
	private static final long LOAD_TIMEOUT_MS = 60_000L;
	private static final long RETRY_DELAY_MS = 30_000L;
	private static final long REJECT_RETRY_DELAY_MS = 10_000L;
	private static final long MAX_DOWNLOAD_BYTES = 32L * 1024L * 1024L;
	private static final long MAX_CACHE_BYTES = 512L * 1024L * 1024L;
	private static final int MAX_CACHE_ENTRIES = 512;

	private static final AtomicInteger LOAD_THREAD_ID = new AtomicInteger();
	private static final ThreadPoolExecutor LOADER = new ThreadPoolExecutor(
			MAX_CONCURRENT_LOADS,
			MAX_CONCURRENT_LOADS,
			0L,
			TimeUnit.MILLISECONDS,
			new ArrayBlockingQueue<>(MAX_QUEUED_LOADS),
			new ThreadFactory() {
				@Override
				public Thread newThread(Runnable runnable) {
					Thread thread = new Thread(runnable, "green-resurgence-image-" + LOAD_THREAD_ID.incrementAndGet());
					thread.setDaemon(true);
					return thread;
				}
			},
			new ThreadPoolExecutor.AbortPolicy()
	);

	static {
		// Remote images are downloaded into memory; don't mirror them through
		// ImageIO's disk cache.
		ImageIO.setUseCache(false);
	}

	/**
	 * URL -> texture. Access order is used for LRU eviction.
	 */
	private final Map<String, ResourceLocation> clientResourceCache;
	/**
	 * URL -> dimensions, used by the image block renderer.
	 */
	private final Map<ResourceLocation, Tuple<Integer, Integer>> ratioCache;
	/**
	 * URL -> in-flight request.
	 */
	private final Map<String, Pending> waitingCache;
	/**
	 * URL -> retry-after timestamp after a failed request.
	 */
	private final Map<String, Long> failedCache;
	/**
	 * URL -> callbacks waiting for the next successful load.
	 */
	private final Map<String, List<Consumer<ResourceLocation>>> callbacks;

	private long cacheBytes;
	private long nextToken;
	private int generation;

	public static TextureCache instance;

	public TextureCache() {
		waitingCache = new HashMap<>();
		failedCache = new HashMap<>();
		callbacks = new HashMap<>();
		ratioCache = new HashMap<>();
		clientResourceCache = new LinkedHashMap<>(16, 0.75f, true);
	}

	private record Pending(long startedAt, long token) {
	}

	/**
	 * Loads an image and returns it through the callback. The callback receives
	 * {@code null} if the image cannot be loaded; it may be retried later.
	 */
	public void getImage(String url, Consumer<ResourceLocation> callback) {
		getOrLoad(url, callback);
	}

	/**
	 * Returns the cached texture, or {@code null} while the image is loading.
	 * A failed image is retried after a short delay instead of on every frame.
	 */
	public ResourceLocation getImage(String url) {
		return getOrLoad(url, null);
	}

	private ResourceLocation getOrLoad(String url, Consumer<ResourceLocation> callback) {
		if(url == null || url.length() <= 1) {
			notify(url, callback, null);
			return null;
		}

		Minecraft client = Minecraft.getInstance();
		if(!client.isSameThread()) {
			client.execute(() -> getOrLoad(url, callback));
			return null;
		}

		ResourceLocation cached = clientResourceCache.get(url);
		if(cached != null) {
			notify(url, callback, cached);
			return cached;
		}

		long now = System.currentTimeMillis();
		Long retryAt = failedCache.get(url);
		if(retryAt != null) {
			if(now < retryAt) {
				notify(url, callback, null);
				return null;
			}
			failedCache.remove(url);
		}

		Pending pending = waitingCache.get(url);
		if(pending != null) {
			if(now - pending.startedAt() <= LOAD_TIMEOUT_MS) {
				addCallback(url, callback);
				return null;
			}

			// A worker got stuck (for example during a very slow download).
			// Notify the old listeners and start a fresh request below.
			waitingCache.remove(url);
			finishCallbacks(url, null);
		}

		long token = ++nextToken;
		waitingCache.put(url, new Pending(now, token));
		addCallback(url, callback);
		submitLoad(url, generation, token);
		return null;
	}

	private void submitLoad(String url, int submittedGeneration, long token) {
		try {
			LOADER.execute(() -> loadImage(url, submittedGeneration, token));
		} catch(RejectedExecutionException e) {
			GreenResurgence.LOGGER.warn("Image loader queue is full; deferring {}", url);
			onLoadFailed(submittedGeneration, url, token, REJECT_RETRY_DELAY_MS);
		}
	}

	private void loadImage(String url, int submittedGeneration, long token) {
		NativeImage nativeImage = null;
		try {
			var connection = new URL(url).openConnection();
			connection.setConnectTimeout((int) CONNECT_TIMEOUT_MS);
			connection.setReadTimeout((int) READ_TIMEOUT_MS);
			connection.setUseCaches(false);
			connection.setRequestProperty("User-Agent", "green-resurgence");

			long contentLength = connection.getContentLengthLong();
			if(contentLength > MAX_DOWNLOAD_BYTES)
				throw new IOException("Image is too large (" + contentLength + " bytes)");

			BufferedImage image;
			try(InputStream stream = connection.getInputStream()) {
				image = ImageIO.read(stream);
			}
			if(image == null)
				throw new IOException("Unsupported or empty image");

			image = limitSize(image);
			nativeImage = ImageTools.toNativeImage(image);
			NativeImage ready = nativeImage;
			nativeImage = null;

			try {
				Minecraft.getInstance().execute(() -> {
					if(!registerImage(submittedGeneration, url, ready))
						onLoadFailed(submittedGeneration, url, token, RETRY_DELAY_MS);
				});
			} catch(RuntimeException e) {
				ready.close();
				throw e;
			}
		} catch(Exception e) {
			if(nativeImage != null)
				nativeImage.close();
			GreenResurgence.LOGGER.error("Could not load image from {}", url, e);
			Minecraft.getInstance().execute(
					() -> onLoadFailed(submittedGeneration, url, token, RETRY_DELAY_MS));
		}
	}

	/**
	 * Stable texture id per URL so reloading an evicted image does not leave a
	 * new entry in RenderLayer's per-identifier cache every time.
	 */
	private static ResourceLocation textureId(String url) {
		try {
			byte[] hash = MessageDigest.getInstance("SHA-1")
					.digest(url.getBytes(StandardCharsets.UTF_8));
			return GreenResurgence.asRessource("textures/images/" + HexFormat.of().formatHex(hash));
		} catch(NoSuchAlgorithmException e) {
			return GreenResurgence.asRessource("textures/images/" + UUID.randomUUID());
		}
	}

	private static BufferedImage limitSize(BufferedImage image) {
		int width = image.getWidth();
		int height = image.getHeight();
		if(width <= MAX_IMAGE_DIMENSION && height <= MAX_IMAGE_DIMENSION)
			return image;

		float scale = Math.min(
				(float) MAX_IMAGE_DIMENSION / width,
				(float) MAX_IMAGE_DIMENSION / height
		);
		int newWidth = Math.max(1, Math.round(width * scale));
		int newHeight = Math.max(1, Math.round(height * scale));
		return ImageTools.resize(image, newWidth, newHeight);
	}

	/**
	 * Converts a decoded image into a texture. Must run on the client thread.
	 *
	 * @return true when the image was registered (or was already cached).
	 */
	private boolean registerImage(int submittedGeneration, String url, NativeImage image) {
		if(submittedGeneration != generation) {
			image.close();
			return false;
		}

		ResourceLocation existing = clientResourceCache.get(url);
		if(existing != null) {
			image.close();
			waitingCache.remove(url);
			failedCache.remove(url);
			finishCallbacks(url, existing);
			return true;
		}

		int width = image.getWidth();
		int height = image.getHeight();
		ResourceLocation id = textureId(url);
		try {
			Minecraft.getInstance().getTextureManager()
					.register(id, new ImageTextureObject(image));
		} catch(RuntimeException e) {
			image.close();
			GreenResurgence.LOGGER.error("Could not register image texture for {}", url, e);
			return false;
		}

		clientResourceCache.put(url, id);
		ratioCache.put(id, new Tuple<>(width, height));
		cacheBytes += (long) width * height * 4L;
		waitingCache.remove(url);
		failedCache.remove(url);
		evictIfNeeded();
		finishCallbacks(url, id);
		return true;
	}

	private void onLoadFailed(int submittedGeneration, String url, long token, long retryDelayMs) {
		if(submittedGeneration != generation)
			return;

		Pending pending = waitingCache.get(url);
		if(pending == null || pending.token() != token)
			return;

		ResourceLocation existing = clientResourceCache.get(url);
		if(existing != null) {
			waitingCache.remove(url);
			finishCallbacks(url, existing);
			return;
		}

		waitingCache.remove(url);
		failedCache.put(url, System.currentTimeMillis() + retryDelayMs);
		finishCallbacks(url, null);
	}

	private void addCallback(String url, Consumer<ResourceLocation> callback) {
		if(callback == null)
			return;
		List<Consumer<ResourceLocation>> listeners = callbacks.computeIfAbsent(url, ignored -> new ArrayList<>());
		if(!listeners.contains(callback))
			listeners.add(callback);
	}

	private void finishCallbacks(String url, ResourceLocation id) {
		List<Consumer<ResourceLocation>> listeners = callbacks.remove(url);
		if(listeners == null)
			return;

		for(Consumer<ResourceLocation> listener : listeners) {notify(url, listener, id);}
	}

	private static void notify(String url, Consumer<ResourceLocation> callback, ResourceLocation id) {
		if(callback == null)
			return;

		try {
			callback.accept(id);
		} catch(RuntimeException e) {
			GreenResurgence.LOGGER.error("Image load callback failed for {}", url, e);
		}
	}

	private void evictIfNeeded() {
		Iterator<Map.Entry<String, ResourceLocation>> iterator = clientResourceCache.entrySet().iterator();
		while((cacheBytes > MAX_CACHE_BYTES || clientResourceCache.size() > MAX_CACHE_ENTRIES)
				&& clientResourceCache.size() > 1
				&& iterator.hasNext()) {
			Map.Entry<String, ResourceLocation> eldest = iterator.next();
			iterator.remove();

			ResourceLocation id = eldest.getValue();
			Tuple<Integer, Integer> size = ratioCache.remove(id);
			if(size != null)
				cacheBytes -= (long) size.getA() * size.getB() * 4L;

			destroyTexture(id);
		}

		if(cacheBytes < 0)
			cacheBytes = 0;
	}

	private void destroyTexture(ResourceLocation id) {
		try {
			Minecraft.getInstance().getTextureManager().release(id);
		} catch(RuntimeException e) {
			GreenResurgence.LOGGER.warn("Could not destroy image texture {}", id, e);
		}
	}

	/**
	 * Drops all cached images and destroys their GPU textures. Called when
	 * leaving a world so a reconnect starts with a clean cache.
	 */
	public void clear() {
		Minecraft client = Minecraft.getInstance();
		if(!client.isSameThread()) {
			client.execute(this::clear);
			return;
		}

		generation++;
		LOADER.getQueue().clear();

		for(ResourceLocation id : clientResourceCache.values()) {destroyTexture(id);}

		clientResourceCache.clear();
		ratioCache.clear();
		waitingCache.clear();
		failedCache.clear();
		callbacks.clear();
		cacheBytes = 0;
	}

	public Tuple<Integer, Integer> getSize(ResourceLocation id) {
		return ratioCache.get(id);
	}

	/**
	 * Adds an already-decoded image to the cache. Kept for callers that supply
	 * their own image; normal URL loading goes through the worker pool.
	 */
	public void addImage(String url, BufferedImage image, Consumer<ResourceLocation> callback) {
		if(image == null) {
			GreenResurgence.LOGGER.error("Received null image from url: {}", url);
			notify(url, callback, null);
			return;
		}

		Minecraft client = Minecraft.getInstance();
		if(!client.isSameThread()) {
			client.execute(() -> addImage(url, image, callback));
			return;
		}

		if(url == null || url.length() <= 1) {
			notify(url, callback, null);
			return;
		}

		ResourceLocation existing = clientResourceCache.get(url);
		if(existing != null) {
			notify(url, callback, existing);
			return;
		}

		try {
			if(registerImage(generation, url, ImageTools.toNativeImage(limitSize(image))))
				notify(url, callback, clientResourceCache.get(url));
			else
				notify(url, callback, null);
		} catch(RuntimeException e) {
			GreenResurgence.LOGGER.error("Could not add image for {}", url, e);
			notify(url, callback, null);
		}
	}

	public class ImageTextureObject extends DynamicTexture {

		public ImageTextureObject(NativeImage image) {
			super(image);
		}
	}

	public static TextureCache instance() {
		if(instance == null) {
			instance = new TextureCache();
		}
		return instance;
	}

}
