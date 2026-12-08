package com.diamssword.greenresurgence.genericBlocks;

import com.diamssword.greenresurgence.blocks.SideShelfBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class GenericConnectedPillar extends GlazedTerracottaBlock implements IChairable, SimpleWaterloggedBlock {
	public static final EnumProperty<SideShelfBlock.Model> MODEL = SideShelfBlock.MODEL;

	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private final GenericBlockSet.Transparency transparency;
	private final VoxelShape[] boxes;
	private final boolean noHitbox;
	private final float damage;
	private final boolean isChair;
	private final float chairLvl;

	public GenericConnectedPillar(Properties settings, GenericBlockSet.GenericBlockProp props) {
		super(settings);
		boxes = GenericPillar.CompileRotatedVoxels(props.hitbox.shape, true, props.hitbox.needRotate, props.hitbox.horizontal);
		this.transparency = props.transparency;
		this.noHitbox = !props.solid;
		this.damage = props.damage;
		this.isChair = props.isSeat;
		this.chairLvl = props.seatLevel;
		this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false));
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		if (state.getValue(WATERLOGGED)) {
			return Fluids.WATER.getSource(false);
		}
		return super.getFluidState(state);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		return super.getStateForPlacement(ctx).setValue(MODEL, getModelFor(ctx.getClickedPos(), ctx.getLevel(), ctx.getHorizontalDirection().getOpposite())).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
	}

	private SideShelfBlock.Model getModelFor(BlockPos pos, LevelAccessor world, Direction facing) {
		var axis = facing.getAxis() == Direction.Axis.Z ? Direction.Axis.X : Direction.Axis.Z;
		var left = pos;
		var right = pos;
		if (facing == Direction.SOUTH) {
			left = pos.east();
			right = pos.west();
		} else if (facing == Direction.NORTH) {
			left = pos.west();
			right = pos.east();
		} else if (facing == Direction.EAST) {
			left = pos.north();
			right = pos.south();
		} else {
			left = pos.south();
			right = pos.north();
		}

		var st1 = world.getBlockState(left);
		var bleft = st1.getBlock() == this && st1.getValue(FACING) == facing;
		st1 = world.getBlockState(right);
		var bright = st1.getBlock() == this && st1.getValue(FACING) == facing;
		return bleft && bright ? SideShelfBlock.Model.CENTER : (bleft ? SideShelfBlock.Model.LEFT : (bright ? SideShelfBlock.Model.RIGHT : SideShelfBlock.Model.SINGLE));
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if (state.getValue(WATERLOGGED)) {
			world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		if (direction.get2DDataValue() > -1) {
			return super.updateShape(state, direction, neighborState, world, pos, neighborPos).setValue(MODEL, getModelFor(pos, world, state.getValue(FACING)));
		}
		return state;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		super.createBlockStateDefinition(builder);
		builder.add(MODEL, WATERLOGGED);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if (noHitbox)
			return Shapes.empty();
		return super.getCollisionShape(state, world, pos, context);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return boxes[state.getValue(FACING).get3DDataValue()];
	}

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
	public float sittingHeight() {
		return chairLvl;
	}

	@Deprecated
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!world.isClientSide && canUse()) {
			this.sit(player, pos);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public boolean canUse() {
		return isChair;
	}

}
