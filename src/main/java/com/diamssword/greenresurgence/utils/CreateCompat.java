package com.diamssword.greenresurgence.utils;

import net.createmod.catnip.levelWrappers.PlacementSimulationServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.block.state.BlockState;
import java.util.Optional;

public class CreateCompat {
	public static void init() {
		CompatibilityWarper.getCreateSimulatedWorld = (w) -> {
			var w1 = new PlacementSimulationServerLevel(w) {
				@Override
				public boolean setBlock(BlockPos pos, BlockState newState, int flags) {
					if(newState.isAir())
						return true;
					blocksAdded.put(pos.immutable(), newState);
					return true;
				}
			};
			return Optional.of(new Tuple<>(w1.blocksAdded, w1));
		};
	}
}
