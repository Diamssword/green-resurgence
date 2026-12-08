package com.diamssword.greenresurgence.genericBlocks;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import java.util.Map;

public class GenericTable extends Block implements SimpleWaterloggedBlock {
	protected static final Map<Direction, BooleanProperty> FACING_PROPERTIES = PipeBlock.PROPERTY_BY_DIRECTION
			.entrySet()
			.stream()
			.filter(entry -> entry.getKey().getAxis().isHorizontal())
			.collect(Util.toMap());
	private final GenericBlockSet.Transparency transparency;
	private final VoxelShape boxe;
	private final boolean noHitbox;
	private final float damage;
	public static final BooleanProperty NORTH = PipeBlock.NORTH;
	public static final BooleanProperty EAST = PipeBlock.EAST;
	public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
	public static final BooleanProperty WEST = PipeBlock.WEST;
	public static final BooleanProperty NORTH_EAST = BooleanProperty.create("north_east");
	public static final BooleanProperty NORTH_WEST = BooleanProperty.create("north_west");
	public static final BooleanProperty SOUTH_EAST = BooleanProperty.create("south_east");
	public static final BooleanProperty SOUTH_WEST = BooleanProperty.create("south_west");
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	public GenericTable(Properties settings, GenericBlockSet.GenericBlockProp props) {
		super(settings);
		boxe = props.hitbox.shape;
		this.transparency = props.transparency;
		this.noHitbox = !props.solid;
		this.damage = props.damage;
		this.registerDefaultState(
				this.stateDefinition
						.any()
						.setValue(NORTH, Boolean.FALSE)
						.setValue(EAST, Boolean.FALSE)
						.setValue(SOUTH, Boolean.FALSE)
						.setValue(WEST, Boolean.FALSE)
						.setValue(NORTH_EAST, Boolean.FALSE)
						.setValue(NORTH_WEST, Boolean.FALSE)
						.setValue(SOUTH_EAST, Boolean.FALSE)
						.setValue(SOUTH_WEST, Boolean.FALSE)
						.setValue(WATERLOGGED, Boolean.FALSE)
		);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if (noHitbox)
			return Shapes.empty();
		return super.getCollisionShape(state, world, pos, context);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return boxe;
	}

	@Override
	public float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos) {
		if (transparency == GenericBlockSet.Transparency.UNDEFINED || transparency == GenericBlockSet.Transparency.OPAQUE)
			return super.getShadeBrightness(state, world, pos);
		return 1.0F;
	}

	public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
		if (damage > 0)
			entity.hurt(world.damageSources().cactus(), damage);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(NORTH, EAST, WEST, SOUTH, NORTH_EAST, NORTH_WEST, SOUTH_EAST, SOUTH_WEST, WATERLOGGED);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockGetter blockView = ctx.getLevel();
		BlockPos blockPos = ctx.getClickedPos();
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		BlockPos blockPos2 = blockPos.north();
		BlockPos blockPos3 = blockPos.east();
		BlockPos blockPos4 = blockPos.south();
		BlockPos blockPos5 = blockPos.west();
		BlockState blockState = blockView.getBlockState(blockPos2);
		BlockState blockState2 = blockView.getBlockState(blockPos3);
		BlockState blockState3 = blockView.getBlockState(blockPos4);
		BlockState blockState4 = blockView.getBlockState(blockPos5);

		BlockState blockState5 = blockView.getBlockState(blockPos.north().east());
		BlockState blockState6 = blockView.getBlockState(blockPos3.north().west());
		BlockState blockState7 = blockView.getBlockState(blockPos4.south().east());
		BlockState blockState8 = blockView.getBlockState(blockPos5.south().west());
		return super.getStateForPlacement(ctx)
				.setValue(NORTH, this.canConnectToFence(blockState))
				.setValue(EAST, this.canConnectToFence(blockState2))
				.setValue(SOUTH, this.canConnectToFence(blockState3))
				.setValue(WEST, this.canConnectToFence(blockState4))

				.setValue(NORTH_EAST, this.canConnectToFence(blockState5))
				.setValue(NORTH_WEST, this.canConnectToFence(blockState6))
				.setValue(SOUTH_EAST, this.canConnectToFence(blockState7))
				.setValue(SOUTH_WEST, this.canConnectToFence(blockState8))
				.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
	}

	private boolean canConnectToFence(BlockState state) {
		return state.getBlock() instanceof GenericTable;
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) {
			world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		if (direction.getAxis().getPlane() == Direction.Plane.HORIZONTAL) {
			var st = state.setValue(FACING_PROPERTIES.get(direction), this.canConnectToFence(neighborState));
			switch (direction) {
				case SOUTH ->
						st = st.setValue(SOUTH_WEST, this.canConnectToFence(world.getBlockState(pos.south().west()))).setValue(SOUTH_EAST, this.canConnectToFence(world.getBlockState(pos.south().east())));
				case NORTH ->
						st = st.setValue(NORTH_WEST, this.canConnectToFence(world.getBlockState(pos.north().west()))).setValue(NORTH_EAST, this.canConnectToFence(world.getBlockState(pos.north().east())));
				case EAST ->
						st = st.setValue(NORTH_EAST, this.canConnectToFence(world.getBlockState(pos.north().east()))).setValue(SOUTH_EAST, this.canConnectToFence(world.getBlockState(pos.south().east())));
				case WEST ->
						st = st.setValue(NORTH_WEST, this.canConnectToFence(world.getBlockState(pos.north().west()))).setValue(SOUTH_WEST, this.canConnectToFence(world.getBlockState(pos.south().west())));
			}
			return st;
		}
		return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		switch (rotation) {
			case CLOCKWISE_180:
				return state.setValue(NORTH, state.getValue(SOUTH))
						.setValue(EAST, state.getValue(WEST))
						.setValue(SOUTH, state.getValue(NORTH))
						.setValue(WEST, state.getValue(EAST));
			case COUNTERCLOCKWISE_90:
				return state.setValue(NORTH, state.getValue(EAST))
						.setValue(EAST, state.getValue(SOUTH))
						.setValue(SOUTH, state.getValue(WEST))
						.setValue(WEST, state.getValue(NORTH));
			case CLOCKWISE_90:
				return state.setValue(NORTH, state.getValue(WEST))
						.setValue(EAST, state.getValue(NORTH))
						.setValue(SOUTH, state.getValue(EAST))
						.setValue(WEST, state.getValue(SOUTH));
			default:
				return state;
		}
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		switch (mirror) {
			case LEFT_RIGHT:
				return state.setValue(NORTH, state.getValue(SOUTH)).setValue(SOUTH, state.getValue(NORTH));
			case FRONT_BACK:
				return state.setValue(EAST, state.getValue(WEST)).setValue(WEST, state.getValue(EAST));
			default:
				return super.mirror(state, mirror);
		}
	}
}
