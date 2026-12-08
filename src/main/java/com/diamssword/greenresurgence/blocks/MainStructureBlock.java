package com.diamssword.greenresurgence.blocks;

import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

public class MainStructureBlock extends LayeredBlock{
    public MainStructureBlock(Properties settings) {
        super(settings);
    }
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
