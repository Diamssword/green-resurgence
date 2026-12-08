package com.diamssword.greenresurgence.items.helpers;

import com.diamssword.greenresurgence.containers.FilteredInventory;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ItemStorageHelper {

	public int maxItems;

	public ItemStorageHelper(int maxItems) {
		this.maxItems = maxItems;
	}

	public record BaseItemStorageTooltip(NonNullList<ItemStack> stacks) implements TooltipComponent {
	}

	public TooltipComponent getTooltipData(ItemStack stack) {
		return new ItemStorageHelper.BaseItemStorageTooltip(this.getAsInventory(stack).items);
	}

	public boolean onStackClicked(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
		if(clickType != ClickAction.SECONDARY) {
			return false;
		} else {
			ItemStack itemStack = slot.getItem();
			if(itemStack.isEmpty()) {
				this.playRemoveOneSound(player);
				addToBundle(stack, slot.safeInsert(removeFirstStack(stack)));
			} else if(this.isItemCompatible(stack, itemStack)) {
				int i = getEmptySlots(this.getAsInventory(stack));
				int j = addToBundle(stack, slot.safeTake(itemStack.getCount(), i, player));
				if(j > 0) {
					this.playInsertSound(player);
				}
			}
			return true;
		}
	}

	public boolean isItemCompatible(ItemStack container, ItemStack stack) {
		return true;
	}

	public SimpleContainer getAsInventory(ItemStack bundle) {
		var inv = new FilteredInventory(this.maxItems, (t, s) -> true).setSingleItem(true);
		inv.addListener(c -> bundle.addTagElement("Storage", inv.createTag()));
		CompoundTag nbtCompound = bundle.getOrCreateTag();
		if(nbtCompound.contains("Storage")) {
			ListTag nbtList = nbtCompound.getList("Storage", Tag.TAG_COMPOUND);
			inv.fromTag(nbtList);
		}
		return inv;
	}

	public static int getEmptySlots(Container inv) {
		if(inv.isEmpty())
			return inv.getContainerSize();
		int res = 0;
		for(int i = 0; i < inv.getContainerSize(); i++) {
			if(inv.getItem(i).isEmpty())
				res++;
		}
		return res;
	}

	private int addToBundle(ItemStack bundle, ItemStack stack) {
		var inv = this.getAsInventory(bundle);
		if(this.isItemCompatible(bundle, stack)) {
			var maxInsert = Math.min(getEmptySlots(inv), stack.getCount());
			for(int i = 0; i < maxInsert; i++) {
				var c = stack.copy();
				c.setCount(1);
				inv.addItem(c);
			}
			stack.shrink(maxInsert);
			inv.setChanged();
			return maxInsert;
		} else {
			return 0;
		}
	}

	public static int getSlotToEmpty(Container inv) {
		for(int i = 0; i < inv.getContainerSize(); i++) {
			var st = inv.getItem(i);
			if(st.getItem() != Items.AIR) {
				return i;
			}
		}
		return 0;
	}

	protected ItemStack removeFirstStack(ItemStack stack) {
		var inv = this.getAsInventory(stack);
		int sl = getSlotToEmpty(inv);
		var res = inv.removeItemNoUpdate(sl);
		inv.setChanged();
		return res;
	}

	protected void playRemoveOneSound(Entity entity) {
		entity.playSound(SoundEvents.BUNDLE_REMOVE_ONE, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
	}

	protected void playInsertSound(Entity entity) {
		entity.playSound(SoundEvents.BUNDLE_INSERT, 0.8F, 0.8F + entity.level().getRandom().nextFloat() * 0.4F);
	}


}
