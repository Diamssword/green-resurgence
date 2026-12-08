package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.LootableItemBlockEntity;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import com.diamssword.greenresurgence.containers.Containers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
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
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class LootableItemBlock extends ModBlockEntity<LootableItemBlockEntity> implements SimpleWaterloggedBlock {
	public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
	public static final VoxelShape SHAPE = Block.box(0, 0, 0, 16, 5, 16);

	public LootableItemBlock(Properties settings) {
		super(settings);
		this.defaultBlockState().setValue(FACING, Direction.NORTH).setValue(WATERLOGGED, false);
		this.setTickerFactory((w, b) -> LootableItemBlockEntity::tick);
	}

	@Override
	public ResourceLocation getCustomBlockEntityName() {
		return GreenResurgence.asRessource("loot_item_block");
	}

	@Override
	public Class<LootableItemBlockEntity> getBlockEntityClass() {
		return LootableItemBlockEntity.class;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable BlockGetter world, List<Component> tooltip, TooltipFlag options) {
		CompoundTag nbtCompound = BlockItem.getBlockEntityData(stack);
		if (nbtCompound != null) {
			if (nbtCompound.contains("item")) {
				var item = ItemStack.of(nbtCompound.getCompound("item"));
				tooltip.add(Component.literal("Item: ").append(item.getHoverName()));
			}
			if (nbtCompound.contains("positionX")) {
				tooltip.add(Component.literal("Position: " + nbtCompound.getInt("positionX") + "," + nbtCompound.getInt("positionY") + "," + nbtCompound.getInt("positionZ")));
			}
			if (nbtCompound.contains("rotationX")) {
				tooltip.add(Component.literal("Rotation: " + nbtCompound.getInt("rotationX") + "," + nbtCompound.getInt("rotationY") + "," + nbtCompound.getInt("rotationZ")));
			}
			if (nbtCompound.contains("size")) {
				tooltip.add(Component.literal("Taille: " + nbtCompound.getDouble("size")));
			}
		}

	}

	@Override
	@Deprecated
	public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return SHAPE;
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		FluidState fluidState = ctx.getLevel().getFluidState(ctx.getClickedPos());
		return this.defaultBlockState().setValue(WATERLOGGED, fluidState.getType() == Fluids.WATER).setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
		return Shapes.empty();
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING, WATERLOGGED);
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

	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if (!world.isClientSide && player.isCreative()) {
			Containers.createHandler(player, pos, (sync, inv, p1) -> new ItemBlock.ScreenHandler(sync, player, LootableItemBlock.this.getBlockEntity(pos, world).getContainer()));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}
}
