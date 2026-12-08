package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.LootableShelfEntity;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.CreativeMultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ShelfBlock extends ModBlockEntity<LootableShelfEntity> implements SimpleWaterloggedBlock {
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final BooleanProperty BOTTOM = BlockStateProperties.BOTTOM;
	private static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 3, 16);
	private static final VoxelShape[] SHAPES = {

			Shapes.or(SHAPE, Block.box(0, 0, 15, 16, 16, 16)),
			Shapes.or(SHAPE, Block.box(0, 0, 0, 16, 16, 1)),
			Shapes.or(SHAPE, Block.box(15, 0, 0, 16, 16, 16)),
			Shapes.or(SHAPE, Block.box(0, 0, 0, 1, 16, 16)),
	};
	private final boolean fullHitbox;

	public ShelfBlock(Properties settings, boolean fullHitBox) {
		super(settings);
		this.fullHitbox = fullHitBox;
		this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false);
		this.setTickerFactory((w, p) -> LootableShelfEntity::tick);
	}

	public boolean hasBottomLogic() {
		return false;
	}

	@Override
	public ResourceLocation getCustomBlockEntityName() {
		return GreenResurgence.asRessource("lootable_shelf");
	}

	@Override
	public Class<LootableShelfEntity> getBlockEntityClass() {
		return LootableShelfEntity.class;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable BlockGetter world, List<Component> tooltip, TooltipFlag options) {
		CompoundTag nbtCompound = BlockItem.getBlockEntityData(stack);
		if(nbtCompound != null) {
			if(nbtCompound.contains("item")) {
				var item = ItemStack.of(nbtCompound.getCompound("item"));
				tooltip.add(Component.literal("Item: ").append(item.getHoverName()));
			}
		}

	}

	@Override
	@Deprecated
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		if(fullHitbox) {return super.getShape(state, world, pos, context);}
		return SHAPES[state.getValue(FACING).get3DDataValue() - 2];
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		var bst = ctx.getLevel().getBlockState(ctx.getClickedPos().below());

		var st = this.defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER).setValue(FACING, ctx.getHorizontalDirection().getOpposite());
		if(hasBottomLogic()) {
			var bot = bst.isFaceSturdy(ctx.getLevel(), ctx.getClickedPos().below(), Direction.UP, SupportType.FULL) && bst.getBlock() != this;
			st = st.setValue(BOTTOM, bot);
		}
		return st;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		if(hasBottomLogic()) {builder.add(FACING, BOTTOM, WATERLOGGED);} else {builder.add(FACING, WATERLOGGED);}
	}

	@Override
	public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
		if(state.getValue(WATERLOGGED)) {
			world.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(world));
		}
		if(hasBottomLogic() && direction == Direction.DOWN) {
			var bot = neighborState.isFaceSturdy(world, pos.below(), Direction.UP, SupportType.FULL) && neighborState.getBlock() != this;
			return super.updateShape(state, direction, neighborState, world, pos, neighborPos).setValue(BOTTOM, bot);
		}
		return super.updateShape(state, direction, neighborState, world, pos, neighborPos);
	}

	@Override
	public FluidState getFluidState(BlockState state) {
		if(state.getValue(WATERLOGGED)) {
			return Fluids.WATER.getSource(false);
		}
		return super.getFluidState(state);
	}

	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(!world.isClientSide && player.isCreative()) {
			Containers.createHandler(player, pos, (sync, inv, p1) -> new ShelfBlock.ScreenHandler(sync, p1, ShelfBlock.this.getBlockEntity(pos, world).getContainer()));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	@Deprecated
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	public static class ScreenHandler extends CreativeMultiInvScreenHandler {

		public ScreenHandler(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public ScreenHandler(int syncId, Player player, IGridContainer... inventories) {
			super(syncId, player.getInventory(), inventories);
		}

		@Override
		public MenuType<ShelfBlock.ScreenHandler> type() {
			return Containers.ITEMBLOCKSIMPLE;
		}
	}
}
