package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import com.diamssword.greenresurgence.blockEntities.SpawnerBlockEntity;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.CreativeMultiInvScreenHandler;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class SpawnerBlock extends ModBlockEntity<SpawnerBlockEntity> {
	public SpawnerBlock(Properties settings) {
		super(settings);
		this.setTickerFactory((w, p) -> w.isClientSide ? null : SpawnerBlockEntity::serverTick);
	}

	@Override
	public Class<SpawnerBlockEntity> getBlockEntityClass() {
		return SpawnerBlockEntity.class;
	}

	@Override
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(!world.isClientSide && player.isCreative()) {
			var te = SpawnerBlock.this.getBlockEntity(pos, world);
			Containers.createHandler(player, pos, (sync, inv, p1) -> new SpawnerBlock.ScreenHandler(sync, player, te.getContainer(), te.getCamoContainer()));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.PASS;
	}

	public static class ScreenHandler extends CreativeMultiInvScreenHandler {

		public ScreenHandler(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public ScreenHandler(int syncId, Player player, IGridContainer... inventories) {
			super(syncId, player.getInventory(), inventories);
		}

		@Override
		public MenuType<SpawnerBlock.ScreenHandler> type() {
			return Containers.SPAWNER_BLOCK;
		}

	}
}
