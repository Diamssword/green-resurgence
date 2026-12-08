package com.diamssword.greenresurgence.containers;

import java.util.List;
import java.util.Optional;
import net.minecraft.util.Tuple;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class CombinedInventory implements Container {

	public final List<Container> parents;

	public CombinedInventory(List<Container> parents) {
		this.parents = parents;
	}

	@Override
	public int getContainerSize() {
		var r = 0;
		for(Container parent : parents) {
			r += parent.getContainerSize();
		}
		return r;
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
		return getParentInventory(slot).map(v -> v.getA().getItem(v.getB())).orElse(ItemStack.EMPTY);
	}

	public Optional<Tuple<Container, Integer>> getParentInventory(int slot) {
		var adv = 0;
		for(Container r : parents) {
			if(slot < adv + r.getContainerSize()) {
				return Optional.of(new Tuple<>(r, slot - adv));
			}
			adv += r.getContainerSize();
		}
		return Optional.empty();
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		return getParentInventory(slot).map(v -> v.getA().removeItem(v.getB(), amount)).orElse(ItemStack.EMPTY);
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {

		return getParentInventory(slot).map(v -> v.getA().removeItemNoUpdate(v.getB())).orElse(ItemStack.EMPTY);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		getParentInventory(slot).ifPresent(v -> v.getA().setItem(v.getB(), stack));
	}

	@Override
	public void setChanged() {
		parents.forEach(Container::setChanged);
	}

	@Override
	public boolean stillValid(Player player) {
		for(Container parent : parents) {
			if(!parent.stillValid(player))
				return false;
		}
		return true;
	}

	@Override
	public void clearContent() {
		for(Container parent : parents) {
			parent.clearContent();
		}
	}

}
