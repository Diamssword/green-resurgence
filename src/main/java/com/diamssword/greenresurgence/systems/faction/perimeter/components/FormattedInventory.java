package com.diamssword.greenresurgence.systems.faction.perimeter.components;

import com.google.common.collect.Lists;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class FormattedInventory implements Container {
	public final Container parent;
	private final List<ItemStack> items = new ArrayList<>();
	@Nullable
	private List<ContainerListener> listeners;

	public FormattedInventory(Container parent) {
		this.parent = parent;
		refresh();
	}

	void refresh() {
		items.clear();
		for(int i = 0; i < parent.getContainerSize(); i++) {
			var d = parent.getItem(i);
			if(!d.isEmpty()) {
				var d3 = items.stream().filter(v -> ItemStack.isSameItemSameTags(v, d)).findAny();
				if(d3.isPresent()) {
					d3.get().setCount(d3.get().getCount() + d.getCount());

				} else
					items.add(d.copy());
			}
		}
		items.sort(Comparator.comparingInt(ItemStack::getCount).reversed());
		if(items.isEmpty())
			items.add(ItemStack.EMPTY);
		this.setChanged();
	}

	public void addListener(ContainerListener listener) {
		if(this.listeners == null) {
			this.listeners = Lists.newArrayList();
		}

		this.listeners.add(listener);
	}

	public void removeListener(ContainerListener listener) {
		if(this.listeners != null) {
			this.listeners.remove(listener);
		}

	}

	@Override
	public int getContainerSize() {
		return items.size();
	}

	@Override
	public boolean isEmpty() {
		return items.isEmpty();
	}

	@Override
	public ItemStack getItem(int slot) {
		return getDisplayInSlot(slot);
	}

	private int findStackInParent(ItemStack stack) {
		for(int i = 0; i < parent.getContainerSize(); i++) {
			if(ItemStack.isSameItemSameTags(parent.getItem(i), stack))
				return i;
		}
		return -1;
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		var stack = getDisplayInSlot(slot);
		var s1 = findStackInParent(stack);
		if(s1 > -1) {
			var re = parent.removeItem(s1, amount);
			if(re.getCount() < amount) {
				s1 = findStackInParent(stack);
				var re1 = parent.removeItem(s1, amount - re.getCount());
				re.setCount(re.getCount() + re1.getCount());
			}
			return re;
		}
		return ItemStack.EMPTY;

	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return this.removeItem(slot, getDisplayInSlot(slot).getMaxStackSize());
	}

	public boolean canInsert(ItemStack stack) {
		for(int i = 0; i < parent.getContainerSize(); i++) {
			var st1 = parent.getItem(i);
			if(st1.isEmpty())
				return true;
			if(ItemStack.isSameItemSameTags(st1, stack))
				if(st1.getCount() < st1.getMaxStackSize())
					//  if(st1.getCount()+stack.getCount()<=st1.getMaxCount())
					return true;
		}
		return false;
	}

	/**
	 * @param stack
	 * @return le nombre d'item ne pouvant pas être inseré
	 */
	public int inserStack(ItemStack stack) {
		var ret = stack.getCount();
		for(int i = 0; i < parent.getContainerSize(); i++) {
			var st1 = parent.getItem(i);
			if(ItemStack.isSameItemSameTags(st1, stack)) {
				var ins = Math.min(st1.getMaxStackSize() - st1.getCount(), stack.getCount());
				if(ins > 0) {
					if(ret < ins)
						ins = ret;
					ret -= ins;
					st1.grow(ins);
					parent.setItem(i, st1);
					if(ret == 0) {
						refresh();
						return 0;
					}
				}
			}
		}
		for(int i = 0; i < parent.getContainerSize(); i++) {
			var st1 = parent.getItem(i);
			if(st1.isEmpty()) {
				var s1 = stack.copy();
				s1.setCount(ret);
				parent.setItem(i, s1);
				refresh();
				return 0;
			}
		}
		return ret;
	}

	public ItemStack getDisplayStack(ItemStack stack) {
		var d = this.items.stream().filter(v -> ItemStack.isSameItemSameTags(stack, v)).findAny();
		return d.orElse(ItemStack.EMPTY);
	}

	public ItemStack getDisplayInSlot(int slot) {
		if(slot >= items.size())
			return ItemStack.EMPTY;
		return items.get(slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		if(stack.isEmpty()) {
			var s1 = findStackInParent(getDisplayInSlot(slot));
			if(s1 > -1) {
				parent.setItem(s1, stack);
				refresh();
			}
			return;
		}
		for(int i = 0; i < parent.getContainerSize(); i++) {
			var i1 = parent.getItem(i);
			if(ItemStack.isSameItemSameTags(i1, stack)) {
				var ins = Math.min(i1.getMaxStackSize() - i1.getCount(), stack.getCount());
				stack.shrink(ins);
				i1.grow(ins);
				parent.setItem(i, i1);
				if(stack.isEmpty())
					break;
			}

		}
		if(!stack.isEmpty())
			for(int i = 0; i < parent.getContainerSize(); i++) {
				if(parent.getItem(i).isEmpty()) {
					parent.setItem(i, stack);
					break;
				}
			}
		refresh();
	}

	@Override
	public void setChanged() {
		if(this.listeners != null) {
			for(ContainerListener inventoryChangedListener : this.listeners) {
				inventoryChangedListener.containerChanged(this);
			}
		}
	}

	public int getMaxStackSize() {
		return Integer.MAX_VALUE;
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public void clearContent() {

	}

	public static class MySlot extends Slot {
		private final FormattedInventory inv;

		public MySlot(FormattedInventory inventory, int index, int x, int y) {
			super(inventory, index, x, y);
			this.inv = inventory;
		}

		@Override
		public ItemStack getItem() {
			return inv.getDisplayInSlot(this.getContainerSlot());
		}

		@Override
		public void set(ItemStack stack) {
			if(inv.items.size() <= this.getContainerSlot())
				inv.items.add(stack);
			else
				inv.items.set(this.getContainerSlot(), stack);
//            super.setStackNoCallbacks(stack);
		}

		@Override
		public void setByPlayer(ItemStack stack) {
			inv.setItem(this.getContainerSlot(), stack);
		}

		public ItemStack remove(int amount) {
			return inv.removeItem(this.getContainerSlot(), amount);
		}

		public ItemStack getRealStack() {
			return this.container.getItem(this.getContainerSlot());
		}

		@Override
		public void onTake(Player player, ItemStack stack) {

		}

		@Override
		public int getMaxStackSize(ItemStack stack) {
			return stack.getMaxStackSize();
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return inv.canInsert(stack);
		}

		@Override
		public ItemStack safeInsert(ItemStack stack, int count) {
			var stack1 = stack.copy();
			stack1.setCount(count);
			if(!stack.isEmpty() && this.mayPlace(stack)) {
				var r = inv.inserStack(stack1);
				stack.setCount(stack.getCount() - (count - r));
			}
			return stack;
		}

		public Optional<ItemStack> tryRemove(int min, int max, Player player) {
			if(!this.mayPickup(player)) {
				return Optional.empty();
			} else if(!this.allowModification(player) && max < this.getItem().getCount()) {
				return Optional.empty();
			} else {
				min = Math.min(min, Math.min(getItem().getMaxStackSize(), max));
				ItemStack itemStack = this.remove(min);
				if(itemStack.isEmpty()) {
					return Optional.empty();
				} else {
					if(this.getItem().isEmpty()) {
						this.setByPlayer(ItemStack.EMPTY);
					}

					return Optional.of(itemStack);
				}
			}
		}
	}
}
