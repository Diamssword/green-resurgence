package com.diamssword.greenresurgence.items.helpers;

import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public interface ISecondaryDurabilityBar {

	default boolean isSecondItemBarVisible(ItemStack stack) {
		return true;
	}

	default int getSecondItemBarStep(ItemStack stack) {
		return Math.round(getSecondDurabilityProgress(stack) * 13f);
	}

	public float getSecondDurabilityProgress(ItemStack stack);

	default int getSecondItemBarColor(ItemStack stack) {
		return Mth.hsvToRgb(getSecondDurabilityProgress(stack) / 3.0F, 1.0F, 1.0F);
	}
}
