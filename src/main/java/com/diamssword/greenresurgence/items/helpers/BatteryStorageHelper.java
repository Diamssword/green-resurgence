package com.diamssword.greenresurgence.items.helpers;

import com.diamssword.greenresurgence.items.materials.BatteryItem;
import com.diamssword.greenresurgence.items.materials.BatteryTiers;
import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import team.reborn.energy.api.base.SimpleEnergyItem;

public class BatteryStorageHelper extends ItemStorageHelper implements SimpleEnergyItem {

	public final BatteryTiers minTier;
	public final BatteryTiers maxTier;

	public record BatteryHolderTooltipData(NonNullList<ItemStack> stacks, BatteryTiers min, BatteryTiers max) implements TooltipComponent {
	}

	public BatteryStorageHelper(int maxBatteries, BatteryTiers minTier) {
		super(maxBatteries);
		this.minTier = minTier;
		this.maxTier = minTier;
	}

	public BatteryStorageHelper(int maxBatteries, BatteryTiers minTier, BatteryTiers maxTier) {
		super(maxBatteries);
		this.minTier = minTier;
		this.maxTier = maxTier;
	}

	public TooltipComponent getTooltipData(ItemStack stack) {
		return new BatteryHolderTooltipData(this.getAsInventory(stack).items, this.minTier, this.maxTier);
	}

	@Override
	public boolean isItemCompatible(ItemStack container, ItemStack stack) {
		return !stack.isEmpty() && stack.getItem() instanceof BatteryItem bat && bat.getEnergyMaxOutput(stack) >= this.minTier.maxIO && bat.getEnergyMaxOutput(stack) <= this.maxTier.maxIO;
	}

	public static int getMostDischargedSlot(Container inv) {
		int index = 0;
		long energy = Long.MAX_VALUE;
		for(int i = 0; i < inv.getContainerSize(); i++) {
			var st = inv.getItem(i);
			if(st.getItem() instanceof ISimpleEnergyItemTiered ti) {
				var l = ti.getStoredEnergy(st);
				if(l < energy) {
					energy = l;
					index = i;
					if(energy == 0)
						return index;
				}
			}
		}
		return index;
	}

	@Override
	public ItemStack removeFirstStack(ItemStack stack) {
		var inv = this.getAsInventory(stack);
		int sl = getMostDischargedSlot(inv);
		var res = inv.removeItemNoUpdate(sl);
		inv.setChanged();
		return res;
	}

	public long getEnergyCapacity(ItemStack stack) {
		var inv = this.getAsInventory(stack);
		long cap = 0;
		for(int i = 0; i < inv.getContainerSize(); i++) {
			var st = inv.getItem(i);
			if(st.getItem() instanceof SimpleEnergyItem it) {
				cap += it.getEnergyCapacity(st);
			}
		}
		return cap;
	}

	@Override
	public long getEnergyMaxInput(ItemStack stack) {
		if(this.getAsInventory(stack).isEmpty())
			return 0;
		return this.minTier.maxIO;
	}

	@Override
	public long getEnergyMaxOutput(ItemStack stack) {
		return 0;
	}

	@Override
	public long getStoredEnergy(ItemStack stack) {
		var inv = this.getAsInventory(stack);
		long cap = 0;
		for(int i = 0; i < inv.getContainerSize(); i++) {
			var st = inv.getItem(i);
			if(st.getItem() instanceof SimpleEnergyItem it) {
				cap += it.getStoredEnergy(st);
			}
		}
		return cap;
	}

	@Override
	public void setStoredEnergy(ItemStack stack, long newAmount) {
		var inv = this.getAsInventory(stack);
		var btc = this.maxItems - getEmptySlots(inv);
		if(btc <= 0)
			return;
		// Integer division leaves a remainder; keep it for the overflow pass.
		long reste = newAmount % btc;
		var splited = newAmount / btc;
		for(int i = 0; i < inv.getContainerSize(); i++) {
			var st = inv.getItem(i);
			if(st.getItem() instanceof SimpleEnergyItem it) {
				var max = it.getEnergyCapacity(st);
				if(splited > max) {
					reste += splited - max;
					it.setStoredEnergy(st, max);
				} else
					it.setStoredEnergy(st, splited);
			}
		}
		if(reste > 0) {
			for(int i = 0; i < inv.getContainerSize(); i++) {
				var st = inv.getItem(i);
				if(st.getItem() instanceof SimpleEnergyItem it) {
					var s = it.getStoredEnergy(st);
					var max = it.getEnergyCapacity(st);
					if(s < max) {
						var room = max - s;
						var added = Math.min(room, reste);
						reste -= added;
						it.setStoredEnergy(st, s + added);
						if(reste == 0)
							break;
					}
				}
			}
		}
		inv.setChanged();
	}

}
