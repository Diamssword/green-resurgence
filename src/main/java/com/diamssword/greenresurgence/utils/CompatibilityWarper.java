package com.diamssword.greenresurgence.utils;

import java.util.HashMap;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Tuple;
import net.minecraft.world.level.block.state.BlockState;

public class CompatibilityWarper {

	public static Function<ServerLevel, Optional<Tuple<HashMap<BlockPos, BlockState>, ServerLevel>>> getCreateSimulatedWorld = (w) -> Optional.empty();
}
