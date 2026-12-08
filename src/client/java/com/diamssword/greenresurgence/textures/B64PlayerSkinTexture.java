package com.diamssword.greenresurgence.textures;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.logging.LogUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.apache.commons.io.FileUtils;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.io.*;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;

@Environment(EnvType.CLIENT)
public class B64PlayerSkinTexture extends SimpleTexture {
	private static final Logger LOGGER = LogUtils.getLogger();
	private static final int WIDTH = 64;
	private static final int HEIGHT = 64;
	private static final int OLD_HEIGHT = 32;
	@Nullable
	private final File cacheFile;
	private final String base64;
	@Nullable
	private final Runnable loadedCallback;
	@Nullable
	private CompletableFuture<?> loader;
	private boolean loaded;

	public B64PlayerSkinTexture(@Nullable File cacheFile, String base64, ResourceLocation fallbackSkin, @Nullable Runnable callback) {
		super(fallbackSkin);
		this.cacheFile = cacheFile;
		this.base64 = base64;
		this.loadedCallback = callback;
	}

	private void onTextureLoaded(NativeImage image) {
		if (this.loadedCallback != null) {
			this.loadedCallback.run();
		}

		Minecraft.getInstance().execute(() -> {
			this.loaded = true;
			if (!RenderSystem.isOnRenderThread()) {
				RenderSystem.recordRenderCall(() -> this.uploadTexture(image));
			} else {
				this.uploadTexture(image);
			}
		});
	}

	private void uploadTexture(NativeImage image) {
		TextureUtil.prepareImage(this.getId(), image.getWidth(), image.getHeight());
		image.upload(0, 0, 0, true);
	}

	@Override
	public void load(ResourceManager manager) throws IOException {
		Minecraft.getInstance().execute(() -> {
			if (!this.loaded) {
				try {
					super.load(manager);
				} catch (IOException var3x) {
					LOGGER.warn("Failed to load texture: {}", this.location, var3x);
				}

				this.loaded = true;
			}
		});
		if (this.loader == null) {
			NativeImage nativeImage;
			if (this.cacheFile != null && this.cacheFile.isFile()) {
				LOGGER.debug("Loading http texture from local cache ({})", this.cacheFile);
				FileInputStream fileInputStream = new FileInputStream(this.cacheFile);
				nativeImage = this.loadTexture(fileInputStream);
			} else {
				nativeImage = null;
			}

			if (nativeImage != null) {
				this.onTextureLoaded(nativeImage);
			} else {
				this.loader = CompletableFuture.runAsync(() -> {
					LOGGER.debug("Getting base64 texture from {} to {}", this.base64, this.cacheFile);

					try {
						InputStream inputStream = base64ToString(base64);
						if (this.cacheFile != null && inputStream != null) {
							FileUtils.copyInputStreamToFile(inputStream, this.cacheFile);
							inputStream = new FileInputStream(this.cacheFile);
						}
						InputStream finalInputStream = inputStream;
						Minecraft.getInstance().execute(() -> {
							NativeImage nativeImagex = this.loadTexture(finalInputStream);
							if (nativeImagex != null) {
								this.onTextureLoaded(nativeImagex);
							}
						});
					} catch (Exception var6) {
						LOGGER.error("Couldn't download http texture", var6);
					}
				}, Util.backgroundExecutor());
			}
		}
	}

	@Nullable
	private NativeImage loadTexture(InputStream stream) {
		NativeImage nativeImage = null;

		try {
			nativeImage = NativeImage.read(stream);

		} catch (Exception var4) {
			LOGGER.warn("Error while loading the skin texture", var4);
		}

		return nativeImage;
	}

	@Nullable
	private InputStream base64ToString(String base64String) {
		byte[] imageBytes = Base64.getDecoder().decode(base64String);
		try (ByteArrayInputStream bais = new ByteArrayInputStream(imageBytes)) {
			return bais;
		} catch (IOException e) {
			LOGGER.warn("Error while loading the base64 stream's texture", e);
		}
		return null;
	}
}
