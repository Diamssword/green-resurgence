package com.diamssword.greenresurgence.systems.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;

public record CraftExtraControl(boolean shift, boolean ctrl) {

	public int getOperationCount(UniversalResource result) {
		if(result.getType().isItem) {
			var it = result.asItem();
			var max = it.getMaxStackSize();
			if(shift && !ctrl)
				return (int) Math.floor(max / (float) it.getCount());
			else if(shift && ctrl)
				return (int) Math.floor(100 / (float) it.getCount());
			else if(ctrl) {
				return (int) Math.ceil(10 / (float) it.getCount());
			} else
				return 1;
		}
		return 1;
	}

	public static List<ItemStack> applyMultiplierToItemStack(ItemStack stack, int multiplier) {
		var tot = stack.getCount() * multiplier;
		if(tot <= stack.getMaxStackSize())
			return List.of(stack.copyWithCount(tot));
		else {
			var ls = new ArrayList<ItemStack>();
			while(tot >= stack.getMaxStackSize()) {
				tot -= stack.getMaxStackSize();
				ls.add(stack.copyWithCount(stack.getMaxStackSize()));
			}
			if(tot > 0)
				ls.add(stack.copyWithCount(tot));
			return ls;
		}
	}
}