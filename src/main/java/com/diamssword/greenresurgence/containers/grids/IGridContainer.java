package com.diamssword.greenresurgence.containers.grids;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public interface IGridContainer {
	String getName();

	default Slot createSlotFor(int index, int x, int y) {
		if(this.getInventory() instanceof SimpleContainer se)
			return new Slot(this.getInventory(), index, x, y) {
				@Override
				public void setByPlayer(ItemStack stack) {
					super.setByPlayer(stack);
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return se.canAddItem(stack);
				}
			};
		return new Slot(this.getInventory(), index, x, y);
	}

	default boolean revert() {
		return false;
	}

	int getWidth();

	int getHeight();

	int getStartIndex();

	default int getSize() {
		return getWidth() * getHeight();
	}

	Container getInventory();

	boolean isPlayerContainer();

	int getQuickSlotPriority(ItemStack item);
}
