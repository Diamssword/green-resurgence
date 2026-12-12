package com.diamssword.greenresurgence.gui.hud;

import com.diamssword.greenresurgence.gui.animation.Easing;
import com.diamssword.greenresurgence.gui.animation.ItemAnimation;
import com.diamssword.greenresurgence.gui.animation.ItemAnimator;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;

import java.util.List;

/**
 * Pickup popup played when a lootable block gives loot.
 *
 * <p>The item pops at a fixed point, scales from 0 to 2 in a fraction of a second, then flies to the
 * collected-items feed while scaling back to 1. When the flight ends the stack is pushed into the
 * feed, so the list entry appears exactly where the icon lands.
 *
 * <p>Every popup runs for the exact same time. When several are already on screen, the newer ones
 * are simply offset upward (start and end) so they don't overlap instead of being delayed.
 */
public final class LootPopupAnimation {
	private static final String TAG = "loot_popup";
	private static final float POP_TIME = 0.2f;
	private static final float TRAVEL_TIME = 0.80f;
	private static final float TOTAL_TIME = POP_TIME + TRAVEL_TIME;
	private static final float POP_FRACTION = POP_TIME / TOTAL_TIME;
	/**
	 * Vertical distance between concurrent popups, in GUI pixels.
	 */
	private static final float SLOT_OFFSET = 24f;
	private static final int MAX_SLOTS = 6;

	private LootPopupAnimation() {
	}

	public static void play(List<ItemStack> stacks) {
		int offset = ItemAnimator.count(TAG);
		Minecraft.getInstance().player.playSound(SoundEvents.ITEM_PICKUP);
		for(int i = 0; i < stacks.size(); i++) {play(stacks.get(i), offset + i);}
	}

	public static void play(ItemStack stack) {
		play(stack, ItemAnimator.count(TAG));
	}

	private static void play(ItemStack stack, int slot) {
		if(stack.isEmpty())
			return;

		Vec2 target = CustomHud.collectedItemsAnchor();
		if(target == null) {
			CustomHud.addItemToList(stack);
			return;
		}

		Minecraft minecraft = Minecraft.getInstance();
		float startX = minecraft.getWindow().getGuiScaledWidth() * 0.6f;
		float shift = -Math.min(slot, MAX_SLOTS) * SLOT_OFFSET;
		float startY = minecraft.getWindow().getGuiScaledHeight() * 0.6f + shift;
		float endY = target.y + shift;
		float dif = (target.x - startX);
		ItemAnimation.of(stack)
				.duration(2)
				.scale(0f, POP_FRACTION, 0f, 2f, Easing.EASE_IN_BOUNCE)
				.position(0f, POP_FRACTION, startX, startY)
				.position(POP_FRACTION, 0.5f, startX, startY, startX + (dif / 2), startY + 20, Easing.EASE_IN_EXPO)
				.position(0.5f, 1f, startX + (dif / 2), startY + 20, target.x, endY, Easing.EASE_OUT_EXPO)
				.scale(POP_FRACTION, 1f, 2f, 1f, Easing.EASE_IN_BOUNCE)
				.tag(TAG)
				.onEnd(() -> CustomHud.addItemToList(stack))
				.play();
	}
}
