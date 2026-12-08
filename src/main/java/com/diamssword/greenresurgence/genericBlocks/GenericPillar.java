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
import net.minecraft.world.level.block.GlazedTerracottaBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class GenericPillar extends GlazedTerracottaBlock implements IChairable, SimpleWaterloggedBlock {

	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	private final GenericBlockSet.Transparency transparency;
	private final VoxelShape[] boxes;
	private final boolean noHitbox;
	private final float damage;
	private final boolean isChair;
	private final float chairLvl;

	public GenericPillar(Properties settings, GenericBlockSet.GenericBlockProp props) {
		super(settings);
		boxes = CompileRotatedVoxels(props.hitbox.shape, true, props.hitbox.needRotate, props.hitbox.horizontal);
		this.transparency = props.transparency;
		this.noHitbox = !props.solid;
		this.damage = props.damage;
		this.isChair = props.isSeat;
		this.chairLvl = props.seatLevel;
		this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false));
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
	@Nullable
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		return super.getStateForPlacement(ctx).setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER);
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
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, WATERLOGGED);
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if(state.getValue(WATERLOGGED)) {
			world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if(noHitbox)
			return Shapes.empty();
		return super.getCollisionShape(state, world, pos, context);
	}

	@Override
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return boxes[state.getValue(FACING).get3DDataValue()];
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

	@Override
	public float sittingHeight() {
		return chairLvl;
	}

	@Deprecated
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(!world.isClientSide && canUse()) {
			this.sit(player, pos);
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Override
	public boolean canUse() {
		return isChair;
	}

	public static AABB rotateBox(Direction dir, AABB base) {
		switch(dir) {
			case DOWN -> {
				return base;
			}
			case UP -> {
				return new AABB(base.minX, 1f - base.maxY, base.minZ, base.maxX, 1f - base.minY, base.maxZ);
			}
			case NORTH -> {
				return new AABB(base.minX, base.minZ, base.minY, base.maxX, base.maxZ, base.maxY);
			}
			case SOUTH -> {
				return new AABB(base.minX, 1f - base.maxZ, 1f - base.maxY, base.maxX, 1f - base.minZ, 1f - base.minY);
			}
			case WEST -> {
				return new AABB(base.minY, base.minX, base.minZ, base.maxY, base.maxX, base.maxZ);
			}
			case EAST -> {
				return new AABB(1f - base.maxY, 1f - base.maxX, base.minZ, 1f - base.minY, 1f - base.minX, base.maxZ);
			}
		}
		return base;
	}

	public static AABB rotateBoxHorizontal(Direction dir, AABB base) {
		switch(dir) {
			case NORTH -> {
				return new AABB(base.minX, base.minY, base.minZ, base.maxX, base.maxY, base.maxZ);
			}
			case SOUTH -> {
				return new AABB(1f - base.minX, base.minY, 1f - base.minZ, 1f - base.maxX, base.maxY, 1f - base.maxZ);
			}
			case WEST -> {
				return new AABB(base.minZ, base.minY, base.minX, base.maxZ, base.maxY, base.maxX);
			}
			case EAST -> {
				return new AABB(1f - base.minZ, base.minY, 1f - base.minX, 1f - base.maxZ, base.maxY, 1f - base.maxX);
			}
		}
		return base;
	}

	public static VoxelShape rotateVoxel(Direction dir, VoxelShape base, boolean horizontalOnly) {

		VoxelShape n = null;

		for(AABB b : base.toAabbs()) {
			var b1 = Shapes.create(horizontalOnly ? rotateBoxHorizontal(dir, b) : rotateBox(dir, b));
			if(n == null)
				n = b1;
			else
				n = Shapes.or(n, b1);
		}
		if(n != null)
			n = n.optimize();
		return n;
	}

	public static VoxelShape[] CompileRotatedVoxels(VoxelShape base, boolean inverted, boolean needed, boolean horizontalOnly) {
		var res = new VoxelShape[6];
		for(Direction dir : Direction.values()) {
			if(!needed)
				res[dir.get3DDataValue()] = base;
			else if(inverted)
				res[dir.get3DDataValue()] = rotateVoxel(dir.getOpposite(), base, horizontalOnly);
			else
				res[dir.get3DDataValue()] = rotateVoxel(dir, base, horizontalOnly);
		}
		return res;
	}

}
