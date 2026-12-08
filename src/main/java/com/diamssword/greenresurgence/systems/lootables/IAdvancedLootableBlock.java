package com.diamssword.greenresurgence.systems.lootables;

import net.minecraft.world.entity.player.Player;

public interface IAdvancedLootableBlock {
    public boolean canBeInteracted();
    public void lootBlock(Player pl);
}
