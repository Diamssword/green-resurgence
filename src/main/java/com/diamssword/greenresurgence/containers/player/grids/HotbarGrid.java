package com.diamssword.greenresurgence.containers.player.grids;

import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;

public class HotbarGrid extends PlayerGrid {
	public HotbarGrid(String name, Container inv, int width, int height) {
		super(name, inv, width, height);
	}

	public HotbarGrid(String name, int width, int height) {
		super(name, width, height);
	}

	public HotbarGrid(String name, Player playerEntity) {

		super(name, CustomPlayerInventory.getSurvivalInventory(playerEntity).getHotBar(), CustomPlayerInventory.getHotbarSlotCount(playerEntity), 1);
	}

	public HotbarGrid(String name, Container inv, int width, int height, int index) {
		super(name, inv, width, height, index);
	}

}
