package com.diamssword.greenresurgence.containers;

import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;

public class GenericContainer extends MultiInvScreenHandler {
	public GenericContainer(int syncId, Inventory playerInventory) {
		super(syncId, playerInventory);
	}

	public GenericContainer(int syncId, Player player, IGridContainer... inventories) {
		super(syncId, player, inventories);
	}

	public GenericContainer(int syncId, Player player, boolean empty) {
		super(syncId, player, empty);
	}

	@Override
	public MenuType<? extends MultiInvScreenHandler> type() {
		return Containers.GENERIC_CONTAINER;
	}
}
