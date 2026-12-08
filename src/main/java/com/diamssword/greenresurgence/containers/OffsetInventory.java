package com.diamssword.greenresurgence.containers;

import com.diamssword.greenresurgence.utils.TriConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class OffsetInventory implements Container {

	public final Container parent;
	private final int offset;
	private final int length;
	List<TriConsumer<Integer, ItemStack, ItemStack>> listeners = new ArrayList<>();

	public OffsetInventory(Container parent, int offset, int length) {
		this.length = length;
		this.offset = offset;
		this.parent = parent;
	}

	@Override
	public int getContainerSize() {
		return length;
	}

	@Override
	public boolean isEmpty() {
		for(int i = 0; i < getContainerSize(); i++) {
			if(!getItem(i).isEmpty()) {return false;}
		}
		return true;
	}

	@Override
	public ItemStack getItem(int slot) {
		return parent.getItem(slot + offset);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		var r = parent.removeItem(slot + offset, amount);
		triggerChange(slot, r);
		return r;
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		var r = parent.removeItemNoUpdate(slot + offset);
		triggerChange(slot, r);
		return r;
	}

	private void triggerChange(int slot, ItemStack old) {
		listeners.forEach(c -> c.accept(slot, old, this.getItem(slot)));
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		var old = getItem(slot);
		parent.setItem(slot + offset, stack);
		triggerChange(slot, old);
	}

	@Override
	public void setChanged() {
		parent.setChanged();
	}

	@Override
	public boolean stillValid(Player player) {
		return parent.stillValid(player);
	}

	@Override
	public void clearContent() {
		parent.clearContent();
	}

	/**
	 *
	 * @param listener called with the slot id and the old stack and the new stack
	 */
	public void onSlotChange(TriConsumer<Integer, ItemStack, ItemStack> listener) {
		this.listeners.add(listener);

	}
}