package com.diamssword.greenresurgence.render.blockEntityRenderer;

import com.diamssword.greenresurgence.blockEntities.LootedBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class LootedBlockEntityRenderer implements BlockEntityRenderer<LootedBlockEntity> {

	private final BlockRenderDispatcher blockRenderManager;

	public LootedBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {

		this.blockRenderManager = ctx.getBlockRenderDispatcher();
	}

	@Override
	public void render(LootedBlockEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {


		BlockState blockState = blockEntity.getDisplayBlock();
		if (blockState == null || blockState.getRenderShape() != RenderShape.MODEL) {
			return;
		}
		Level world = blockEntity.getLevel();

		matrices.pushPose();
		this.blockRenderManager.getModelRenderer().tesselateBlock(world, this.blockRenderManager.getBlockModel(blockState), blockState, blockEntity.getBlockPos(), matrices, vertexConsumers.getBuffer(ItemBlockRenderTypes.getMovingBlockRenderType(blockState)), false, RandomSource.create(), blockState.getSeed(blockEntity.getBlockPos()), OverlayTexture.NO_OVERLAY);
		if (blockEntity.durability > 0) {
			BlockPos blockPos = blockEntity.getBlockPos();
			PoseStack.Pose entry3 = matrices.last();
			int tot = (int) (((LootedBlockEntity.MAX - blockEntity.durability) / (float) LootedBlockEntity.MAX) * 9);
			SheetedDecalTextureGenerator vertexConsumer2 = new SheetedDecalTextureGenerator(Minecraft.getInstance().renderBuffers().outlineBufferSource().getBuffer(ModelBakery.DESTROY_TYPES.get(Math.max(0, Math.min(tot, 9)))), entry3.pose(), entry3.normal(), 1f);
			this.blockRenderManager.renderBreakingTexture(blockState, blockPos, blockEntity.getLevel(), matrices, vertexConsumer2);
		}
		matrices.popPose();
	}
}