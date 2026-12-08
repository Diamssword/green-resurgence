package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.blockEntities.GenericStorageBlockEntity;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.MultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.perimeter.FactionArea;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.SpecialPlacement;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.*;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.InvocationTargetException;

public class BaseStorageBlock extends ModBlockEntity<GenericStorageBlockEntity> {
	public final int inventorySize;
	public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

	public BaseStorageBlock(Properties settings, int inventorySize) {
		super(settings);
		this.inventorySize = inventorySize;
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
		builder.add(FACING);
	}

	@Override
	public BlockState getStateForPlacement(BlockPlaceContext ctx) {
		return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
	}

	@Override
	public BlockState rotate(BlockState state, Rotation rotation) {
		return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
	}

	@Override
	public BlockState mirror(BlockState state, Mirror mirror) {
		return state.rotate(mirror.getRotation(state.getValue(FACING)));
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(!world.isClientSide) {
			MenuProvider screenHandlerFactory = state.getMenuProvider(world, pos);
			if(screenHandlerFactory != null) {
				player.openMenu(screenHandlerFactory);
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
		if(state.getBlock() != newState.getBlock()) {
			BlockEntity blockEntity = world.getBlockEntity(pos);
			var ls = world.getComponent(Components.BASE_LIST);
			var terr = ls.getAreaAt(pos);
			terr.ifPresent(terrainInstance -> terrainInstance.getStorage().removeInventory(pos));
			if(blockEntity instanceof GenericStorageBlockEntity) {
				net.minecraft.world.Containers.dropContents(world, pos, (Container) blockEntity);
				((GenericStorageBlockEntity) blockEntity).clearContent();
				world.updateNeighbourForOutputSignal(pos, this);
			}
			super.onRemove(state, world, pos, newState, moved);
		}
	}

	@Override
	public boolean hasAnalogOutputSignal(BlockState state) {
		return true;
	}

	@Override
	public int getAnalogOutputSignal(BlockState state, Level world, BlockPos pos) {
		return ScreenHandler.getRedstoneSignalFromBlockEntity(world.getBlockEntity(pos));
	}

	@Deprecated
	public MenuProvider getMenuProvider(BlockState state, Level world, BlockPos pos) {
		var te = world.getBlockEntity(pos);
		if(te instanceof Container inv) {
			return new MenuProvider() {
				@Override
				public Component getDisplayName() {
					return BaseStorageBlock.this.getName();
				}

				@Override
				public ScreenHandler createMenu(int syncId, Inventory playerInventory, Player player) {

					return new ScreenHandler(syncId, player, new GridContainer("storage", inv, inv.getContainerSize() <= 9 ? 3 : 6, inv.getContainerSize() <= 9 ? 3 : inv.getContainerSize() / 6));
				}
			};
		}
		return null;
	}

	@Override
	protected GenericStorageBlockEntity createBlockEntity(BlockEntityType<GenericStorageBlockEntity> type, BlockPos pos, BlockState state) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
		return new GenericStorageBlockEntity(type, pos, state, inventorySize);
	}

	@Override
	public Class<GenericStorageBlockEntity> getBlockEntityClass() {
		return GenericStorageBlockEntity.class;
	}

	@Override
	public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
		super.randomTick(state, world, pos, random);
		var ls = world.getComponent(Components.BASE_LIST);
		var terr = ls.getAreaAt(pos);
		if(terr.isPresent()) {
			var te = world.getBlockEntity(pos);
			if(te instanceof GenericStorageBlockEntity te1) {terr.get().getStorage().addIfMissing(pos, te1);}
		}
	}

	@Override
	public boolean isRandomlyTicking(BlockState state) {
		return true;
	}

	@Override
	public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
		super.setPlacedBy(world, pos, state, placer, itemStack);
		var ls = world.getComponent(Components.BASE_LIST);
		var terr = ls.getAreaAt(pos);
		if(terr.isPresent()) {
			var te = world.getBlockEntity(pos);
			if(te instanceof GenericStorageBlockEntity te1) {terr.get().getStorage().addIfMissing(pos, te1);}
		}
	}

	public static class ScreenHandler extends MultiInvScreenHandler {

		public ScreenHandler(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public ScreenHandler(int syncId, Player player, IGridContainer... containers) {
			super(syncId, player, containers);
		}

		@Override
		public MenuType<? extends MultiInvScreenHandler> type() {
			return Containers.FAC_CHEST;
		}
	}

	static {
		var i = new SpecialPlacement() {
			@Override
			public boolean onPlacement(Player player, FactionArea terrain, BlockPos pos) {
				return true;
			}

			@Override
			public boolean onBreak(Player player, FactionArea terrain, BlockPos pos) {
				terrain.getStorage().removeInventory(pos);
				return true;
			}
		};
		SpecialPlacement.REGISTRY.put(MBlocks.BASE_CRATE_T1, i);
		SpecialPlacement.REGISTRY.put(MBlocks.BASE_CRATE_T2, i);
	}
}
