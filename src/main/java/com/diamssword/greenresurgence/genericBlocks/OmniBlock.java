package com.diamssword.greenresurgence.genericBlocks;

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
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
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
import org.jetbrains.annotations.Nullable;

public class OmniBlock extends Block implements IChairable, SimpleWaterloggedBlock {

	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final EnumProperty<Direction> TYPE = BlockStateProperties.FACING;
	private final GenericBlockSet.Transparency transparency;
	private final boolean noHitbox;
	private final VoxelShape[] boxes;
	private final float damage;
	private final boolean isChair;
	private final float chairLvl;

	public OmniBlock(Properties settings, GenericBlockSet.GenericBlockProp props) {
		super(settings);
		this.registerDefaultState(this.defaultBlockState().setValue(TYPE, Direction.NORTH));
		this.transparency = props.transparency;
		this.noHitbox = !props.solid;
		this.boxes = GenericPillar.CompileRotatedVoxels(props.hitbox.shape, false, props.hitbox.needRotate, props.hitbox.horizontal);
		this.damage = props.damage;
		this.isChair = props.isSeat;
		this.chairLvl = props.seatLevel;
		this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false));
	}

	public OmniBlock(Properties settings) {
		super(settings);
		this.registerDefaultState(this.defaultBlockState().setValue(TYPE, Direction.NORTH));
		this.transparency = GenericBlockSet.Transparency.UNDEFINED;
		this.noHitbox = false;
		this.boxes = GenericPillar.CompileRotatedVoxels(GenericBlockSet.HitBox.FULL.shape, false, false, false);
		this.damage = 0;
		this.isChair = false;
		this.chairLvl = 0;
		this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false));
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		if(state.getValue(WATERLOGGED)) {
			return Fluids.WATER.getSource(false);
		}
		return super.getFluidState(state);
	}

	@Override
	public boolean skipRendering(BlockState state, BlockState stateFrom, Direction direction) {
		if(transparency == GenericBlockSet.Transparency.TRANSPARENT || transparency == GenericBlockSet.Transparency.CUTOUT)
			if(stateFrom.is(this)) {
				return true;
			}
		return super.skipRendering(state, stateFrom, direction);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if(state.getValue(WATERLOGGED)) {
			world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
	}

	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
		if(transparency == GenericBlockSet.Transparency.CUTOUT || transparency == GenericBlockSet.Transparency.TRANSPARENT)
			return true;
		return super.propagatesSkylightDown(state, world, pos);
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if(transparency == GenericBlockSet.Transparency.CUTOUT || transparency == GenericBlockSet.Transparency.TRANSPARENT)
			return Shapes.empty();
		return super.getVisualShape(state, world, pos, context);
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(TYPE, WATERLOGGED);
	}

	@Override
	@Nullable
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		return this.defaultBlockState().setValue(TYPE, ctx.getNearestLookingDirection()).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(TYPE, rotation.rotate(state.getValue(TYPE)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(TYPE)));
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if(noHitbox)
			return Shapes.empty();
		return super.getCollisionShape(state, world, pos, context);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return boxes[state.getValue(TYPE).get3DDataValue()];
	}

	public float getShadeBrightness(BlockState state, BlockGetter world, BlockPos pos) {
		if(transparency == GenericBlockSet.Transparency.UNDEFINED || transparency == GenericBlockSet.Transparency.OPAQUE)
			return super.getShadeBrightness(state, world, pos);
		return 1.0F;
	}

	public void entityInside(BlockState state, Level world, BlockPos pos, Entity entity) {
		if(damage > 0)
			entity.hurt(world.damageSources().cactus(), damage);
	}

	@Deprecated
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(!world.isClientSide && canUse()) {
			this.sit(player, pos);
			return InteractionResult.SUCCESS;
		} else
			return InteractionResult.PASS;
	}

	@Override
	public float sittingHeight() {
		return chairLvl;
	}

	@Override
	public boolean canUse() {
		return isChair;
	}
}

