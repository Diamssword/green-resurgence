package com.diamssword.greenresurgence.gui.animation;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * Screen-wide layer that plays {@link ItemAnimation}s on top of the HUD.
 *
 * <p>Registered on {@code HudRenderCallback} after the custom HUD, and drawn at a higher z, so
 * animations always end up above every HUD component. Visibility follows the vanilla HUD: nothing
 * is drawn while a screen is open or the HUD is hidden, but animations keep advancing so their end
 * callbacks still fire.
 */
public final class ItemAnimator {
	/** Safety net for runaway callers; the oldest animation is dropped first. */
	private static final int MAX_ACTIVE = 128;
	private static final float MAX_FRAME_TIME = 0.1f;

	private static final List<ItemAnimation> ACTIVE = new CopyOnWriteArrayList<>();
	private static long lastRenderNanos;

	private ItemAnimator() {
	}

	public static ItemAnimation play(ItemAnimation animation) {
		if(animation == null)
			return null;

		while(ACTIVE.size() >= MAX_ACTIVE)
			ACTIVE.remove(0);
		ACTIVE.add(animation);
		return animation;
	}

	/**
	 * Number of animations currently playing with the given tag, so callers can offset or throttle
	 * animations of the same kind.
	 */
	public static int count(String tag) {
		int count = 0;
		for(ItemAnimation animation : ACTIVE) {
			if(animation.tag().equals(tag == null ? "" : tag))
				count++;
		}
		return count;
	}

	public static boolean isPlaying(String tag) {
		return count(tag) > 0;
	}

	public static int activeCount() {
		return ACTIVE.size();
	}

	public static void clear() {
		ACTIVE.clear();
	}

	public static void render(GuiGraphics context, float partialTick) {
		// Wall-clock delta. Minecraft#getFrameTimeNs() is measured *before* Window#updateDisplay(),
		// so with VSync it only reports the CPU part of the frame (~2-5ms instead of 16.7ms) and
		// would make every animation run several times slower than its duration.
		long now = Util.getNanos();
		float frameTime = lastRenderNanos == 0L ? 0f : (now - lastRenderNanos) / 1_000_000_000f;
		lastRenderNanos = now;

		if(ACTIVE.isEmpty())
			return;

		Minecraft minecraft = Minecraft.getInstance();
		boolean visible = minecraft.level != null
				&& minecraft.player != null
				&& minecraft.screen == null
				&& !minecraft.options.hideGui;

		frameTime = Mth.clamp(frameTime, 0f, MAX_FRAME_TIME);

		List<ItemAnimation> finished = null;
		if(visible) {
			context.pose().pushPose();
			context.pose().translate(0f, 0f, 300f); // above the HUD (z=100) and the crosshair icon (z=200)
		}

		for(ItemAnimation animation : ACTIVE) {
			animation.update(frameTime);
			if(visible)
				animation.render(context);

			if(animation.isFinished()) {
				ACTIVE.remove(animation);
				if(finished == null)
					finished = new ArrayList<>(2);
				finished.add(animation);
			}
		}

		if(visible)
			context.pose().popPose();

		// Run the end callbacks after the pose is restored and the animations are detached, so a
		// callback can freely start a new animation.
		if(finished != null) {
			for(ItemAnimation animation : finished)
				animation.finish();
		}
	}
}
