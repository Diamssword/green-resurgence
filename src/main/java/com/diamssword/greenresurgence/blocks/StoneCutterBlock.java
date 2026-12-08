package com.diamssword.greenresurgence.blocks;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import com.diamssword.greenresurgence.blockEntities.StoneCutterBlockEntity;
import com.diamssword.greenresurgence.containers.Containers;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

public class StoneCutterBlock extends ModBlockEntity<StoneCutterBlockEntity> {
	public StoneCutterBlock() {
		super(Properties.of().sound(SoundType.METAL).strength(5).mapColor(MapColor.COLOR_BLACK));
	}

	@Override
	protected StoneCutterBlockEntity createBlockEntity(BlockEntityType<StoneCutterBlockEntity> type, BlockPos pos, BlockState state) {
		return new StoneCutterBlockEntity(type, pos, state).setCollection(GreenResurgence.asRessource("stone_cutter"));
	}

	@Override
	public RenderShape getRenderShape(BlockState state) {
		return RenderShape.MODEL;
	}

	@Override
	public Class<StoneCutterBlockEntity> getBlockEntityClass() {
		return StoneCutterBlockEntity.class;
	}

	@Override
	public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
		if(state.getBlock() != newState.getBlock()) {
			var blockEntity = getBlockEntity(pos, world);
			net.minecraft.world.Containers.dropContents(world, pos, blockEntity.getSlot());
			blockEntity.getSlot().clearContent();
		}
		super.onRemove(state, world, pos, newState, moved);
	}

	@Deprecated
	public InteractionResult use(BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
		if(!world.isClientSide) {
			Containers.createHandler(player, pos, (sync, inv, p1) -> new StoneCutterBlockEntity.ScreenHandler(sync, player, this.getBlockEntity(pos, world)).setPos(pos));
			return InteractionResult.SUCCESS;
		}
		return InteractionResult.SUCCESS;
	}

}
