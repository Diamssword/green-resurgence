package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.genericBlocks.OmniBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MetroCorridorFull extends OmniBlock {
    public static final VoxelShape SHAPE_N=Block.box(0,0,0,32,16,16);
    public static final VoxelShape SHAPE_S=Block.box(-16,0,0,16,16,16);
    public static final VoxelShape SHAPE_E=Block.box(0,0,0,16,16,32);
    public static final VoxelShape SHAPE_W=Block.box(0,0,-16,16,16,16);

    public static final VoxelShape SHAPE_N1=Block.box(0,0,0,32,16,2);
    public static final VoxelShape SHAPE_S1=Block.box(-16,0,14,16,16,16);
    public static final VoxelShape SHAPE_E1=Block.box(14,0,0,16,16,32);
    public static final VoxelShape SHAPE_W1=Block.box(0,0,-16,2,16,16);
    public static final VoxelShape SHAPE_N2=Block.box(-16,0,0,16,16,2);
    public static final VoxelShape SHAPE_S2=Block.box(0,0,14,32,16,16);
    public static final VoxelShape SHAPE_E2=Block.box(14,0,-16,16,16,16);
    public static final VoxelShape SHAPE_W2=Block.box(0,0,0,2,16,32);
    public final int type;
    public MetroCorridorFull(Properties settings,int type) {
        super(settings);
        this.type=type;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {

        Direction slabType = state.getValue(OmniBlock.TYPE);
        switch (slabType) {
            case SOUTH -> {
                return type==0?SHAPE_S:type==1?SHAPE_S1:SHAPE_S2;
            }
            case WEST -> {
                return type==0?SHAPE_W:type==1?SHAPE_W1:SHAPE_W2;
            }
            case EAST -> {
                return type==0?SHAPE_E:type==1?SHAPE_E1:SHAPE_E2;
            }
        }
        return type==0?SHAPE_N:type==1?SHAPE_N1:SHAPE_N2;
    }

}
