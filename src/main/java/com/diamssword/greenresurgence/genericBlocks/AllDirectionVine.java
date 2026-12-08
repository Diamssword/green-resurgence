package com.diamssword.greenresurgence.genericBlocks;

import com.google.common.collect.ImmutableMap;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class AllDirectionVine extends Block implements SimpleWaterloggedBlock {
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final BooleanProperty DOWN = PipeBlock.DOWN;
	public static final BooleanProperty UP = PipeBlock.UP;
	public static final BooleanProperty NORTH = PipeBlock.NORTH;
	public static final BooleanProperty EAST = PipeBlock.EAST;
	public static final BooleanProperty SOUTH = PipeBlock.SOUTH;
	public static final BooleanProperty WEST = PipeBlock.WEST;
	public static final Map<Direction, BooleanProperty> FACING_PROPERTIES = PipeBlock.PROPERTY_BY_DIRECTION
			.entrySet()
			.stream()
			.collect(Util.toMap());
	private static final VoxelShape UP_SHAPE = Block.box(0.0, 15.0, 0.0, 16.0, 16.0, 16.0);
	private static final VoxelShape DOWN_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 1.0, 16.0);
	private static final VoxelShape EAST_SHAPE = Block.box(0.0, 0.0, 0.0, 1.0, 16.0, 16.0);
	private static final VoxelShape WEST_SHAPE = Block.box(15.0, 0.0, 0.0, 16.0, 16.0, 16.0);
	private static final VoxelShape SOUTH_SHAPE = Block.box(0.0, 0.0, 0.0, 16.0, 16.0, 1.0);
	private static final VoxelShape NORTH_SHAPE = Block.box(0.0, 0.0, 15.0, 16.0, 16.0, 16.0);
	private final Map<BlockState, VoxelShape> shapesByState;
	private final GenericBlockSet.Transparency transparency;
	private final boolean noHitbox;
	private final float damage;

	public AllDirectionVine(BlockBehaviour.Properties settings, GenericBlockSet.GenericBlockProp props) {
		super(settings);
		this.registerDefaultState(
				this.stateDefinition
						.any()
						.setValue(UP, Boolean.FALSE)
						.setValue(DOWN, Boolean.FALSE)
						.setValue(NORTH, Boolean.FALSE)
						.setValue(EAST, Boolean.FALSE)
						.setValue(SOUTH, Boolean.FALSE)
						.setValue(WEST, Boolean.FALSE)
						.setValue(WATERLOGGED, false)
		);
		this.noHitbox = !props.solid;
		this.shapesByState = ImmutableMap.copyOf(this.stateDefinition.getPossibleStates().stream().collect(Collectors.toMap(Function.identity(), AllDirectionVine::getShapeForState)));
		this.transparency = props.transparency;
		this.damage = props.damage;
	}

	public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
		if (damage > 0)
			entity.hurt(world.damageSources().cactus(), damage);
	}

	private static VoxelShape getShapeForState(BlockState state) {
		VoxelShape voxelShape = Shapes.empty();
		if (state.getValue(UP)) {
			voxelShape = UP_SHAPE;
		}
		if (state.getValue(DOWN)) {
			voxelShape = Shapes.or(voxelShape, DOWN_SHAPE);
		}
		if (state.getValue(NORTH)) {
			voxelShape = Shapes.or(voxelShape, SOUTH_SHAPE);
		}
		if (state.getValue(SOUTH)) {
			voxelShape = Shapes.or(voxelShape, NORTH_SHAPE);
		}

		if (state.getValue(EAST)) {
			voxelShape = Shapes.or(voxelShape, WEST_SHAPE);
		}

		if (state.getValue(WEST)) {
			voxelShape = Shapes.or(voxelShape, EAST_SHAPE);
		}
		return voxelShape.isEmpty() ? Shapes.block() : voxelShape;
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return this.shapesByState.get(state);
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
		return true;
	}

	@Override
	public boolean canSurvive(BlockState state, LevelReader world, BlockPos pos) {
		return this.hasAdjacentBlocks(this.getPlacementShape(state, world, pos));
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if (noHitbox)
			return Shapes.empty();
		return super.getCollisionShape(state, world, pos, context);
	}

	public float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos) {
		if (transparency == GenericBlockSet.Transparency.UNDEFINED || transparency == GenericBlockSet.Transparency.OPAQUE)
			return super.getShadeBrightness(state, world, pos);
		return 1.0F;
	}

	private boolean hasAdjacentBlocks(BlockState state) {
		return this.getAdjacentBlockCount(state) > 0;
	}

	private int getAdjacentBlockCount(BlockState state) {
		int i = 0;

		for (BooleanProperty booleanProperty : FACING_PROPERTIES.values()) {
			if (state.getValue(booleanProperty)) {
				i++;
			}
		}

		return i;
	}

	private boolean shouldHaveSide(BlockGetter world, BlockPos pos, Direction side) {
		BlockPos blockPos = pos.relative(side);
		if (shouldConnectTo(world, blockPos, side)) {
			return true;
		} else if (side.getAxis() == Direction.Axis.Y) {
			return false;
		} else {
			BooleanProperty booleanProperty = FACING_PROPERTIES.get(side);
			BlockState blockState = world.getBlockState(pos.above());
			return blockState.is(this) && blockState.getValue(booleanProperty);
		}
	}

	public static boolean shouldConnectTo(BlockGetter world, BlockPos pos, Direction direction) {
		return MultifaceBlock.canAttachTo(world, direction, pos, world.getBlockState(pos));
	}

	private BlockState getPlacementShape(BlockState state, BlockGetter world, BlockPos pos) {
		BlockPos blockPos = pos.above();
		BlockState blockState = null;
		for (Direction direction : Direction.values()) {
			BooleanProperty booleanProperty = getFacingProperty(direction);
			if (state.getValue(booleanProperty)) {
				boolean bl = this.shouldHaveSide(world, pos, direction);
				if (!bl) {
					if (blockState == null) {
						blockState = world.getBlockState(blockPos);
					}

					bl = blockState.is(this) && blockState.getValue(booleanProperty);
				}

				state = state.setValue(booleanProperty, bl);
			}
		}
		return state;
	}

	@Override
	public BlockState updateShape(
			BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos
	) {
		if (state.getValue(WATERLOGGED)) {
			world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		BlockState blockState = this.getPlacementShape(state, world, pos);
		return !this.hasAdjacentBlocks(blockState) ? Blocks.AIR.defaultBlockState() : blockState;
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		if (state.getValue(WATERLOGGED)) {
			return Fluids.WATER.getSource(false);
		}
		return super.getFluidState(state);
	}

	@Override
	public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
		BlockState blockState = context.getLevel().getBlockState(context.getClickedPos());
		if (context.getItemInHand().getItem() == this.asItem())
			return this.getAdjacentBlockCount(blockState) < FACING_PROPERTIES.size();
		return super.canBeReplaced(state, context);
	}

	@Nullable
	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		BlockState blockState = ctx.getLevel().getBlockState(ctx.getClickedPos());
		boolean bl = blockState.is(this);
		BlockState blockState2 = bl ? blockState : this.defaultBlockState();
		for (Direction direction : ctx.getNearestLookingDirections()) {
			BooleanProperty booleanProperty = getFacingProperty(direction);
			boolean bl2 = bl && blockState.getValue(booleanProperty);
			if (!bl2 && this.shouldHaveSide(ctx.getLevel(), ctx.getClickedPos(), direction)) {
				return blockState2.setValue(booleanProperty, Boolean.TRUE);
			}
		}
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		return bl ? blockState2.setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER) : null;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(UP, DOWN, NORTH, EAST, SOUTH, WEST, WATERLOGGED);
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

	public static BooleanProperty getFacingProperty(Direction direction) {
		return FACING_PROPERTIES.get(direction);
	}
}
