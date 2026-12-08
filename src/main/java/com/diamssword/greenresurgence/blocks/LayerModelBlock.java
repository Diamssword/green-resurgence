package com.diamssword.greenresurgence.blocks;

import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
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
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class LayerModelBlock extends Block implements SimpleWaterloggedBlock {
	private IntegerProperty LAYERS;

	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	protected final VoxelShape[] LAYERS_TO_SHAPE;

	public LayerModelBlock(Properties settings) {
		super(settings);
		this.registerDefaultState(this.stateDefinition.any().setValue(LAYERS, 1).setValue(WATERLOGGED, false));
		// LAYERS=IntProperty.of("layers", 1, layers);
		LAYERS_TO_SHAPE = new VoxelShape[layers()];
		for(int i = 0; i < layers(); i++) {
			LAYERS_TO_SHAPE[i] = Block.box(2, 0, 2, 14, 1 + (((double) i / (double) layers()) * 15), 14);
		}
	}

	@Override
	public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
		var st = super.getDrops(state, builder);
		var i = state.getValue(LAYERS);

		return st.stream().map(sta -> sta.copyWithCount(sta.getCount() * i)).toList();
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		if(state.getValue(WATERLOGGED)) {
			return Fluids.WATER.getSource(false);
		}
		return super.getFluidState(state);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if(state.getValue(WATERLOGGED)) {
			world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
	}

	public abstract int layers();

	private IntegerProperty genProp() {
		if(LAYERS == null)
			LAYERS = IntegerProperty.create("layers", 1, layers());
		return LAYERS;
	}

	public boolean isPathfindable(BlockState state, BlockGetter world, BlockPos pos, PathComputationType type) {
		switch(type) {
			case LAND:
				return state.getValue(LAYERS) < 5;
			default:
				return false;
		}
	}

	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return LAYERS_TO_SHAPE[state.getValue(LAYERS) - 1];
	}

	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return LAYERS_TO_SHAPE[state.getValue(LAYERS) - 1];
	}

	public VoxelShape getBlockSupportShape(BlockState state, BlockGetter world, BlockPos pos) {
		return LAYERS_TO_SHAPE[state.getValue(LAYERS) - 1];
	}

	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return LAYERS_TO_SHAPE[state.getValue(LAYERS) - 1];
	}

	public boolean useShapeForLightOcclusion(BlockState state) {
		return true;
	}

	public float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos) {
		return 1f;
	}

	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		BlockState blockState = world.getBlockState(pos.below());
		if(blockState.is(this) && blockState.getValue(LAYERS) != layers()) {
			return false;
		}
		return super.canSurvive(state, world, pos);

	}

	public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
		int i = state.getValue(LAYERS);
		if(context.getItemInHand().is(this.asItem()) && i < layers()) {
			if(context.replacingClickedOnBlock()) {
				return context.getClickedFace() == Direction.UP;
			} else {
				return true;
			}
		} else {
			return i == 1;
		}
	}

	@Nullable
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		BlockState blockState = ctx.getLevel().getBlockState(ctx.getClickedPos());
		if(blockState.is(this)) {
			int i = blockState.getValue(LAYERS);
			return blockState.setValue(LAYERS, Math.min(layers(), i + 1)).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
		} else {
			return super.getStateForPlacement(ctx).setValue(FACING, ctx.getHorizontalDirection().getOpposite()).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
		}
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(genProp(), FACING, WATERLOGGED);
	}
}
