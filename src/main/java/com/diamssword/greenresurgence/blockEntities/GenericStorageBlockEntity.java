package com.diamssword.greenresurgence.blockEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class GenericStorageBlockEntity extends BlockEntity implements Container {
	private int size = 9;
	private SimpleContainer inventory;

	public GenericStorageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		this.inventory = new SimpleContainer(size);
		this.inventory.addListener(l -> {
			setChanged();
		});
	}

	public GenericStorageBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, int size) {
		super(type, pos, state);
		this.size = size;
		this.inventory = new SimpleContainer(size);
		this.inventory.addListener(l -> {
			setChanged();
		});
	}

	public void addListener(ContainerListener l) {
		this.inventory.addListener(l);
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		// Save the current value of the number to the nbt
		nbt.putInt("size", size);
		ContainerHelper.saveAllItems(nbt, inventory.items);
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);

		if(nbt.contains("size")) {
			this.size = nbt.getInt("size");
			inventory = new SimpleContainer(size);
			this.inventory.addListener(l -> {
				setChanged();
			});
		}
		ContainerHelper.loadAllItems(nbt, inventory.items);
	}

	@Override
	public int getContainerSize() {
		return inventory.getContainerSize();
	}

	@Override
	public boolean isEmpty() {
		return inventory.isEmpty();
	}

	@Override
	public ItemStack getItem(int slot) {
		return inventory.getItem(slot);
	}

	@Override
	public ItemStack removeItem(int slot, int amount) {
		return inventory.removeItem(slot, amount);
	}

	@Override
	public ItemStack removeItemNoUpdate(int slot) {
		return inventory.removeItemNoUpdate(slot);
	}

	@Override
	public void setItem(int slot, ItemStack stack) {
		inventory.setItem(slot, stack);
	}

	@Override
	public boolean stillValid(Player player) {
		return inventory.stillValid(player);
	}

	@Override
	public void clearContent() {
		inventory.clearContent();
	}
}
