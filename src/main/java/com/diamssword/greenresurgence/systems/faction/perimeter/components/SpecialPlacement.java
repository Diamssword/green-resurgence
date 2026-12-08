package com.diamssword.greenresurgence.systems.faction.perimeter.components;

import com.diamssword.greenresurgence.systems.faction.perimeter.FactionArea;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;

public interface SpecialPlacement {
	Map<Block, SpecialPlacement> REGISTRY = new HashMap<>();

	boolean onPlacement(Player player, FactionArea terrain, BlockPos pos);

	boolean onBreak(Player player, FactionArea terrain, BlockPos pos);
}
