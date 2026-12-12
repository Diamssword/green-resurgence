package com.diamssword.greenresurgence.gui.animation;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/**
 * One on-screen item animation.
 *
 * <p>An animation is a set of independent property channels ({@code x}, {@code y}, {@code scale},
 * {@code rotation}, {@code alpha}). Each channel is a small timeline: segments are added with a
 * start and end progress, a value range and an {@link Easing}.
 *
 * <p>Segment times are expressed as a fraction of the animation duration: {@code 0} is the start
 * and {@code 1} is the end. The total length is set with {@link #duration(float)} in seconds and
 * defaults to {@value #DEFAULT_DURATION} seconds. Segments on different channels can cover
 * different windows, so the scale can pop during the first 15% while the position travels for the
 * remaining 85%, each with its own curve.
 *
 * <pre>{@code
 * ItemAnimation.of(stack)
 *     .duration(1.5f)                                  // total length in seconds
 *     .position(0.00f, 0.15f, startX, startY, startX, startY, Easing.LINEAR)
 *     .scale(0.00f, 0.15f, 0f, 2f, Easing.EASE_OUT_CUBIC)
 *     .position(0.15f, 1.00f, startX, startY, endX, endY, Easing.EASE_IN_OUT_SINE)
 *     .scale(0.15f, 1.00f, 2f, 1f, Easing.EASE_IN_OUT_CUBIC)
 *     .onEnd(() -> CustomHud.addItemToList(stack))
 *     .play();
 * }</pre>
 *
 * <p>Times before the first segment of a channel use that segment's start value; times after its
 * last segment use that segment's end value. Segments sharing a channel should not overlap.
 *
 * <p>The {@link Drawer} is called with the pose already translated to the animated position,
 * rotated and scaled, so it should draw around {@code (0, 0)}; a vanilla item icon is centered with
 * {@code context.renderItem(stack, -8, -8)}.
 */
public final class ItemAnimation {
	/** Default animation length, in seconds. */
	public static final float DEFAULT_DURATION = 2f;

	@FunctionalInterface
	public interface Drawer {
		/**
		 * @param alpha the current animation alpha, so custom drawers can fade themselves
		 */
		void draw(GuiGraphics context, ItemStack stack, float alpha);
	}

	private static final Drawer DEFAULT_DRAWER = (context, stack, alpha) -> context.renderItem(stack, -8, -8);

	private final ItemStack stack;
	private final Channel positionX = new Channel(0f);
	private final Channel positionY = new Channel(0f);
	private final Channel scale = new Channel(1f);
	private final Channel rotation = new Channel(0f);
	private final Channel alpha = new Channel(1f);
	private final List<Runnable> endCallbacks = new ArrayList<>();

	private Drawer drawer = DEFAULT_DRAWER;
	private String tag = "";
	private float elapsed;
	private float duration = DEFAULT_DURATION;
	private boolean finished;

	private ItemAnimation(ItemStack stack) {
		this.stack = stack;
		this.stack.setCount(1);
	}

	public static ItemAnimation of(ItemStack stack) {
		return new ItemAnimation(stack.copy());
	}

	/**
	 * Total length of the animation, in seconds. Can be called before or after adding segments,
	 * since their times are normalized to it.
	 */
	public ItemAnimation duration(float seconds) {
		this.duration = Math.max(0f, seconds);
		return this;
	}

	/**
	 * Adds a position segment on both axes. The position is in GUI-scaled pixels; the animation is
	 * drawn fullscreen, so these are screen coordinates. {@code start} and {@code end} are fractions
	 * of the animation duration ({@code 0} = start, {@code 1} = end).
	 */
	public ItemAnimation position(float start, float end, float fromX, float fromY, float toX, float toY, Easing easing) {
		positionX.add(start, end, fromX, toX, easing);
		positionY.add(start, end, fromY, toY, easing);
		return this;
	}

	/**
	 * Holds a fixed position for the given window (no movement, useful as a starting anchor).
	 */
	public ItemAnimation position(float start, float end, float x, float y) {
		return position(start, end, x, y, x, y, Easing.LINEAR);
	}

	public ItemAnimation scale(float start, float end, float from, float to, Easing easing) {
		scale.add(start, end, from, to, easing);
		return this;
	}

	public ItemAnimation rotation(float start, float end, float fromDegrees, float toDegrees, Easing easing) {
		rotation.add(start, end, fromDegrees, toDegrees, easing);
		return this;
	}

	public ItemAnimation alpha(float start, float end, float from, float to, Easing easing) {
		alpha.add(start, end, from, to, easing);
		return this;
	}

	public ItemAnimation draw(Drawer drawer) {
		this.drawer = drawer == null ? DEFAULT_DRAWER : drawer;
		return this;
	}

	/**
	 * Optional label used by {@link ItemAnimator#count(String)} to know how many animations of this
	 * kind are already on screen.
	 */
	public ItemAnimation tag(String tag) {
		this.tag = tag == null ? "" : tag;
		return this;
	}

	/**
	 * Called once, on the render thread, after the final frame has been drawn and the animation has
	 * been removed from the screen.
	 */
	public ItemAnimation onEnd(Runnable callback) {
		if(callback != null)
			endCallbacks.add(callback);
		return this;
	}

	/**
	 * Registers this animation with {@link ItemAnimator} so it starts rendering next frame.
	 */
	public ItemAnimation play() {
		ItemAnimator.play(this);
		return this;
	}

	public ItemStack stack() {
		return stack;
	}

	public String tag() {
		return tag;
	}

	public float duration() {
		return duration;
	}

	public float elapsed() {
		return elapsed;
	}

	public boolean isFinished() {
		return duration <= 0f || elapsed >= duration;
	}

	/**
	 * Normalized progress through the animation, {@code 0} at the start and {@code 1} at the end.
	 */
	public float progress() {
		return duration <= 0f ? 1f : Mth.clamp(elapsed / duration, 0f, 1f);
	}

	void update(float deltaSeconds) {
		if(finished)
			return;
		elapsed = Math.min(Math.max(0f, duration), elapsed + Math.max(0f, deltaSeconds));
	}

	void render(GuiGraphics context) {
		float progress = progress();
		float currentScale = scale.at(progress);
		if(currentScale <= 0.0001f)
			return;

		float currentAlpha = Mth.clamp(alpha.at(progress), 0f, 1f);
		if(currentAlpha <= 0.002f)
			return;

		float[] previous = RenderSystem.getShaderColor().clone();

		var pose = context.pose();
		pose.pushPose();
		pose.translate(positionX.at(progress), positionY.at(progress), 0f);

		float rotationDegrees = rotation.at(progress);
		if(rotationDegrees != 0f)
			pose.mulPose(Axis.ZP.rotationDegrees(rotationDegrees));
		pose.scale(currentScale, currentScale, 1f);

		context.setColor(1f, 1f, 1f, currentAlpha);
		drawer.draw(context, stack, currentAlpha);
		context.setColor(previous[0], previous[1], previous[2], previous[3]);
		pose.popPose();
	}

	void finish() {
		if(finished)
			return;
		finished = true;
		for(Runnable callback : endCallbacks)
			callback.run();
	}

	private static final class Channel {
		private final float fallback;
		private final List<Segment> segments = new ArrayList<>();

		private Channel(float fallback) {
			this.fallback = fallback;
		}

		private void add(float start, float end, float from, float to, Easing easing) {
			segments.add(new Segment(Math.min(start, end), Math.max(start, end), from, to, easing));
			segments.sort(Comparator.comparingDouble(segment -> segment.start));
		}

		private float at(float progress) {
			if(segments.isEmpty())
				return fallback;

			float value = segments.get(0).from;
			for(Segment segment : segments) {
				if(progress < segment.start)
					break;
				if(progress >= segment.end) {
					value = segment.to;
					continue;
				}
				return segment.at(progress);
			}
			return value;
		}
	}

	private record Segment(float start, float end, float from, float to, Easing easing) {
		private float at(float progress) {
			if(end <= start)
				return to;
			return Mth.lerp(easing.apply((progress - start) / (end - start)), from, to);
		}
	}
}
