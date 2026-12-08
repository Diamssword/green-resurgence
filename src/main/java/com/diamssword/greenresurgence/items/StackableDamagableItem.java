package com.diamssword.greenresurgence.items;

import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class StackableDamagableItem extends Item {
	private final int maxDamage;

	public StackableDamagableItem(Properties settings, int maxDamage) {
		super(settings);
		this.maxDamage = maxDamage;
	}

	public int getCustomMaxDamage() {
		return maxDamage;
	}

	public static int getDamage(ItemStack stack) {
		return stack.getTag() == null ? 0 : stack.getTag().getInt("CustomDamage");
	}

	public static void setDamage(ItemStack stack, int damage) {
		stack.getOrCreateTag().putInt("CustomDamage", damage);
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return stack.getDamageValue() > 0;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(13.0F - getDamage(stack) * 13.0F / this.getCustomMaxDamage());
	}

	@Override
	public int getBarColor(ItemStack stack) {
		float f = Math.max(0.0F, ((float) this.getCustomMaxDamage() - getDamage(stack)) / this.getCustomMaxDamage());
		return Mth.hsvToRgb(f / 3.0F, 1.0F, 1.0F);
	}
}
