package com.diamssword.greenresurgence.render.blockEntityRenderer;

import com.diamssword.greenresurgence.blockEntities.DeployableLadderEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public class DeployableLadderEntityRenderer implements BlockEntityRenderer<DeployableLadderEntity> {

	private final BlockRenderDispatcher blockRenderManager;

	public DeployableLadderEntityRenderer(BlockEntityRendererProvider.Context ctx) {

		this.blockRenderManager = ctx.getBlockRenderDispatcher();
	}

	@Override
	public void render(DeployableLadderEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {

		BlockState blockState = blockEntity.getOriginalState();
		if(blockState == null || blockState.getRenderShape() != RenderShape.MODEL) {
			return;
		}
		Level world = blockEntity.getLevel();

		matrices.pushPose();
		this.blockRenderManager.getModelRenderer().tesselateBlock(world, this.blockRenderManager.getBlockModel(blockState), blockState, blockEntity.getBlockPos(), matrices, vertexConsumers.getBuffer(ItemBlockRenderTypes.getMovingBlockRenderType(blockState)), false, RandomSource.create(), blockState.getSeed(blockEntity.getBlockPos()), OverlayTexture.NO_OVERLAY);
		matrices.popPose();
	}
}