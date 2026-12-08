package com.diamssword.greenresurgence.render;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
public interface BlockHighlightContext {
    boolean shouldHighlight(BlockState state, LevelAccessor w, BlockPos pos);
}