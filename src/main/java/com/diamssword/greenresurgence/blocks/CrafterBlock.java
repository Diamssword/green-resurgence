package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.CrafterBlockEntity;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.MultiInvScreenHandler;
import java.lang.reflect.InvocationTargetException;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public class CrafterBlock extends ModBlockEntity<CrafterBlockEntity> {
	public CrafterBlock() {
		super(Properties.of().sound(SoundType.METAL).strength(5).mapColor(MapColor.COLOR_BLACK));
		this.setTickerFactory((p, w) -> CrafterBlockEntity::tick);
	}

	@Override
	protected CrafterBlockEntity createBlockEntity(BlockEntityType<CrafterBlockEntity> type, BlockPos pos, BlockState state) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException {
		return new CrafterBlockEntity(type, pos, state).setCollection(GreenResurgence.asRessource("saw"));
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public Class<CrafterBlockEntity> getBlockEntityClass() {
		return CrafterBlockEntity.class;
	}

	@Deprecated
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(!world.isClientSide) {
			Containers.createHandler(player, pos, (sync, inv, p1) -> new CrafterBlock.ScreenHandler(sync, inv, true).setPos(pos));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.SUCCESS;
	}

	public static class ScreenHandler extends MultiInvScreenHandler {

		public ScreenHandler(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public ScreenHandler(int syncId, Inventory playerInventory, boolean unused) {
			super(syncId, playerInventory.player, true);
		}

		@Override
		public void removed(Player player) {
			super.removed(player);
			if(player.level().getBlockEntity(this.getPos()) instanceof CrafterBlockEntity cb)
				cb.onClose(player);
		}

		@Override
		public MenuType<CrafterBlock.ScreenHandler> type() {
			return Containers.CRAFTER;
		}

	}
}
