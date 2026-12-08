package com.diamssword.greenresurgence.containers;

import java.util.function.BiFunction;
import net.minecraft.world.item.ItemStack;

public class FilteredInventory extends SlotedSimpleInventory {

	private BiFunction<FilteredInventory, ItemStack, Boolean> filter;
	private boolean singleItem = false;

	public FilteredInventory(int size, BiFunction<FilteredInventory, ItemStack, Boolean> filter) {
		super(size);
		this.filter = filter;
	}

	public FilteredInventory(BiFunction<FilteredInventory, ItemStack, Boolean> filter, ItemStack... items) {
		super(items);
		this.filter = filter;
	}

	public FilteredInventory setSingleItem(boolean single) {
		this.singleItem = single;
		return this;
	}

	public boolean getSingleItem() {
		return singleItem;
	}

	public void setFilter(BiFunction<FilteredInventory, ItemStack, Boolean> filter) {
		this.filter = filter;
	}

	public BiFunction<FilteredInventory, ItemStack, Boolean> getFilter() {
		return filter;
	}


	@Override
	public boolean canAddItem(ItemStack stack) {
		return filter.apply(this, stack);
	}

	@Override
	public ItemStack addItem(ItemStack stack) {

		if(stack.isEmpty()) {
			return ItemStack.EMPTY;
		} else {

			ItemStack itemStack = stack.copy();

			if(filter.apply(this, itemStack)) {
				if(!singleItem)
					this.moveItemToOccupiedSlotsWithSameType(itemStack);
				if(itemStack.isEmpty()) {
					return ItemStack.EMPTY;
				} else {
					this.moveItemToEmptySlots(itemStack);
					return itemStack.isEmpty() ? ItemStack.EMPTY : itemStack;
				}
			}
			return itemStack;
		}
	}

	private void moveItemToOccupiedSlotsWithSameType(ItemStack stack) {
		for(int i = 0; i < this.getContainerSize(); i++) {
			ItemStack itemStack = this.getItem(i);
			if(ItemStack.isSameItemSameTags(itemStack, stack)) {
				this.moveItemsBetweenStacks(stack, itemStack);
				if(stack.isEmpty()) {
					return;
				}
			}
		}
	}

	@Override
	public int getMaxStackSize() {
		return this.singleItem ? 1 : 64;
	}

	private void moveItemsBetweenStacks(ItemStack source, ItemStack target) {
		int i = Math.min(this.getMaxStackSize(), target.getMaxStackSize());
		int j = Math.min(source.getCount(), i - target.getCount());
		if(j > 0) {
			target.grow(j);
			source.shrink(j);
			this.setChanged();
		}
	}

	private void moveItemToEmptySlots(ItemStack stack) {
		for(int i = 0; i < this.getContainerSize(); i++) {
			ItemStack itemStack = this.getItem(i);
			if(itemStack.isEmpty()) {
				this.setItem(i, stack.copyAndClear());
				return;
			}
		}
	}
}
