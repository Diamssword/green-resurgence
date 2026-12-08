package com.diamssword.greenresurgence.blocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class LayeredBlock extends Block implements SimpleWaterloggedBlock {
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    protected static final VoxelShape[] LAYERS_TO_SHAPE = new VoxelShape[]{Shapes.empty(), Block.box(0.0, 0.0, 0.0, 16.0, 4.0, 16.0), Block.box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0), Block.box(0.0, 0.0, 0.0, 16.0, 12.0, 16.0), Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0)};

    private static final VoxelShape[][] SHAPES=new VoxelShape[5][6];
    public static final IntegerProperty HEIGHT = IntegerProperty.create("layers", 1, 4);
    public static final DirectionProperty SIDE = BlockStateProperties.FACING;
    static {
        for(int i=0;i<5;i++)
        {
            SHAPES[i]=new VoxelShape[6];
            for(Direction d : Direction.values())
            {
                SHAPES[i][d.get3DDataValue()]=Shapes.joinUnoptimized(LAYERS_TO_SHAPE[i],getShapeForFacing(d), BooleanOp.AND).optimize();
            }

        }

    }

    public LayeredBlock(Properties settings) {
        super(settings);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(HEIGHT, 4).setValue(SIDE, Direction.UP).setValue(WATERLOGGED,false));

    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
        return this.defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
    }
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
        return true;
    }
    public static VoxelShape getShapeForFacing(Direction dir)
    {
        switch (dir)
        {

            case DOWN, UP -> {
                return Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);
            }
            case NORTH -> {
                return Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 8.0);
            }
            case SOUTH -> {
                return Block.box(0.0, 0.0, 8.0, 16.0, 16.0, 16.0);
            }
            case WEST -> {
                return Block.box(0.0, 0.0, 0.0, 8.0, 16.0, 16.0);
            }
            case EAST -> {
                return Block.box(8.0, 0.0, 0.0, 16.0, 16.0, 16.0);
            }
        }
        return Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 16.0);
    }
    @Override
    public RenderShape getRenderShape(BlockState state) {
        // With inheriting from BlockWithEntity this defaults to INVISIBLE, so we need to change that!
        return RenderShape.INVISIBLE;
    }
    @Override
    public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {

        return SHAPES[state.getValue(HEIGHT)][state.getValue(SIDE).get3DDataValue()];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(HEIGHT)][ state.getValue(SIDE).get3DDataValue()];
    }

    @Override
    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter world, BlockPos pos) {
        return SHAPES[state.getValue(HEIGHT)][state.getValue(SIDE).get3DDataValue()];
    }

    @Override
    public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(HEIGHT)][state.getValue(SIDE).get3DDataValue()];
    }

    @Override
    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos) {
        return 1f;
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(HEIGHT,SIDE,WATERLOGGED);
    }
    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue(SIDE, rotation.rotate(state.getValue(SIDE)));

    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(SIDE)));
    }
    @Override
    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
        }
        return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        if (state.getValue(WATERLOGGED)) {
            return Fluids.WATER.getSource(false);
        }
        return super.getFluidState(state);
    }
}
