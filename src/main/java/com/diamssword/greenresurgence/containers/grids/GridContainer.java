package com.diamssword.greenresurgence.containers.grids;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public class GridContainer implements IGridContainer {
	private final Container inventory;
	private final String name;
	private final int width, height, index;

	public GridContainer(String name, int width, int height) {
		this(name, new SimpleContainer(width * height), width, height);
	}

	public GridContainer(String name, Container inv, int width, int height) {
		this(name, inv, width, height, 0);
	}

	public GridContainer(String name, Container inv, int width, int height, int index) {
		this.inventory = inv;
		this.width = width;
		this.height = height;
		this.index = index;
		this.name = name;
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public int getWidth() {
		return width;
	}

	@Override
	public int getHeight() {
		return height;
	}

	@Override
	public int getStartIndex() {
		return index;
	}

	@Override
	public Container getInventory() {
		return inventory;
	}

	@Override
	public boolean isPlayerContainer() {
		return false;
	}


	@Override
	public int getQuickSlotPriority(ItemStack item) {
		return 0;
	}
}
