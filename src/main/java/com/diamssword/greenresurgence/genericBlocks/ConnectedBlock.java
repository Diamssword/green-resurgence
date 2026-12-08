package com.diamssword.greenresurgence.genericBlocks;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

public class ConnectedBlock extends GlazedTerracottaBlock implements SimpleWaterloggedBlock {
	private final boolean horizontal;
	public static final BooleanProperty LEFT = BooleanProperty.create("left");
	public static final BooleanProperty RIGHT = BooleanProperty.create("right");
	public static final BooleanProperty BOTTOM = BooleanProperty.create("bottom");
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	public ConnectedBlock(Properties settings, boolean horizontal) {
		super(settings);
		this.horizontal = horizontal;
		var st = this.defaultBlockState();
		if (horizontal)
			st = st.setValue(LEFT, false).setValue(RIGHT, false);
		else
			st = st.setValue(BOTTOM, false);
		this.registerDefaultState(st.setValue(WATERLOGGED, false));
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		if (horizontal)
			builder.add(LEFT, RIGHT, WATERLOGGED);
		else
			builder.add(BOTTOM, WATERLOGGED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		Level blockView = ctx.getLevel();
		BlockPos blockPos = ctx.getClickedPos();
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		var facing = ctx.getHorizontalDirection().getOpposite();
		boolean flag = false;
		BlockState bl = blockView.getBlockState(blockPos.relative(Direction.DOWN));
		if (bl.getBlock() == this) {
			if (bl.getValue(HorizontalDirectionalBlock.FACING) == facing)
				flag = true;
		}
		return this.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, facing).setValue(BOTTOM, flag).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) {
			world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		boolean d = state.getValue(BOTTOM);
		if (direction == Direction.DOWN) {
			if (neighborState.getBlock() == this) {
				var face = neighborState.getValue(HorizontalDirectionalBlock.FACING);
				if (face == state.getValue(HorizontalDirectionalBlock.FACING)) {
					d = true;
				}
			} else {
				d = false;
			}
		}
		return super.updateShape(state, direction, neighborState, world, pos, neighborPos).setValue(BOTTOM, d);
	}
}
