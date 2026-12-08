package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.blockEntities.LootedBlockEntity;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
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

public class LootedBlock extends ModBlockEntity<LootedBlockEntity> implements SimpleWaterloggedBlock {


	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	public LootedBlock(Properties settings) {
		super(settings);
		this.setTickerFactory((w, s) -> w.isClientSide ? null : LootedBlockEntity::tick);
	}

	@Override
	public Class<LootedBlockEntity> getBlockEntityClass() {
		return LootedBlockEntity.class;
	}

	@Override
	public BlockState getAppearance(BlockState state, BlockAndTintGetter renderView, BlockPos pos, Direction side, @Nullable BlockState sourceState, @Nullable BlockPos sourcePos) {
		return getBlockEntity(pos, renderView).getDisplayBlock();
		//return super.getAppearance(state, renderView, pos, side, sourceState, sourcePos);
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		// With inheriting from BlockWithEntity this defaults to INVISIBLE, so we need to change that!
		return RenderShape.INVISIBLE;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(WATERLOGGED);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		if(state.getValue(WATERLOGGED)) {
			return Fluids.WATER.getSource(false);
		}
		return super.getFluidState(state);
	}

	/*
	@Override
	@Nullable
	public <T extends BlockEntity> BlockEntityTicker<T> getTicker(World world, BlockState state, BlockEntityType<T> type) {
		return world.isClient?null: LootedBlock.checkType(type, MBlockEntities.LOOTED_BLOCk, LootedBlockEntity::tick);
	}
	@Nullable
	@Override
	public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
		return new LootedBlockEntity(pos,state);
	}
	public LootedBlockEntity getBlockEntity(BlockPos pos, BlockView world)
	{
		return (LootedBlockEntity) world.getBlockEntity(pos);
	}*/
	@Override
	public boolean propagatesSkylightDown(BlockState state, BlockGetter world, BlockPos pos) {
		return true;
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
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {

		LootedBlockEntity et = getBlockEntity(pos, world);
		if(et != null && et.getDisplayBlock() != null) {
			return et.getDisplayBlock().getShape(world, pos, context);
		}

		return Shapes.block();
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		LootedBlockEntity et = getBlockEntity(pos, world);
		if(et != null && et.getDisplayBlock() != null) {
			return getBlockEntity(pos, world).getDisplayBlock().getCollisionShape(world, pos, context);
		}
		return Shapes.block();
	}

	@Override
	public VoxelShape getBlockSupportShape(BlockState state, BlockGetter world, BlockPos pos) {
		LootedBlockEntity et = getBlockEntity(pos, world);
		if(et != null && et.getDisplayBlock() != null) {
			return getBlockEntity(pos, world).getDisplayBlock().getBlockSupportShape(world, pos);
		}
		return Shapes.block();
	}

	@Override
	public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		LootedBlockEntity et = getBlockEntity(pos, world);
		if(et != null) {
			if(et.durability <= 0)
				return Shapes.empty();
			return getBlockEntity(pos, world).getRealBlock().getVisualShape(world, pos, context);
		}
		return Shapes.block();
	}

	@Nullable
	public static <E extends BlockEntity, A extends BlockEntity> BlockEntityTicker<A> createTickerHelper(BlockEntityType<A> givenType, BlockEntityType<E> expectedType, BlockEntityTicker<? super E> ticker) {
		return expectedType == givenType ? (BlockEntityTicker<A>) ticker : null;
	}
}
