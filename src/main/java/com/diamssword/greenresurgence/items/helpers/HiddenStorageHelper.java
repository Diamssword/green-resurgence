package com.diamssword.greenresurgence.items.helpers;

import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;

public class HiddenStorageHelper extends ItemStorageHelper {


	public HiddenStorageHelper(int maxSlot) {
		super(maxSlot);
	}

	@Override
	public TooltipComponent getTooltipData(ItemStack stack) {
		return null;
	}

	@Override
	public ItemStack removeFirstStack(ItemStack stack) {
		var inv = this.getAsInventory(stack);
		var res = ItemStack.EMPTY;
		for(int i = 0; i < inv.getContainerSize(); i++) {
			var st = inv.getItem(i);
			if(!st.isEmpty()) {
				res = inv.removeItemNoUpdate(i);
				inv.setChanged();
				break;
			}
		}

		return res;
	}

}
