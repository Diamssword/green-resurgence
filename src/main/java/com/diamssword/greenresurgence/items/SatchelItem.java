package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.items.helpers.AbstractBackpackItem;
import net.minecraft.world.item.ItemStack;

public class SatchelItem extends AbstractBackpackItem {
	private final int w, h;

	public SatchelItem(Properties settings, int w, int h) {
		super(PackSlot.Satchel, settings);
		this.w = w;
		this.h = h;
	}

	@Override
	public String getGuiTexture() {
		return "satchel";
	}

	@Override
	public int inventoryWidth(ItemStack stack) {
		return w;
	}

	@Override
	public int inventoryHeight(ItemStack stack) {
		return h;
	}
}
