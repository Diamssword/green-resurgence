package com.diamssword.greenresurgence.containers;

import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Player;

public interface IOptionalInventory extends HasCustomInventoryScreen {
	public boolean hasInventory(Player player);
}
