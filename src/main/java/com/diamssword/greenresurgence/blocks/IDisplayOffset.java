package com.diamssword.greenresurgence.blocks;

import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public interface IDisplayOffset {

    public Vec3 getOffset(BlockState st, Level w);
    public float getScale(BlockState st, Level w);
}
