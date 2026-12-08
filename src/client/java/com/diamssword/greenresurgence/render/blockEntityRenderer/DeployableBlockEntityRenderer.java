package com.diamssword.greenresurgence.render.blockEntityRenderer;

import net.minecraft.util.Mth;

import com.diamssword.greenresurgence.blockEntities.DeployableMachineBlockEntity;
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
public class DeployableBlockEntityRenderer implements BlockEntityRenderer<DeployableMachineBlockEntity> {

	private final BlockRenderDispatcher blockRenderManager;

	public DeployableBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {

		this.blockRenderManager = ctx.getBlockRenderDispatcher();
	}

	@Override
	public void render(DeployableMachineBlockEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {


		BlockState blockState = blockEntity.getDisplayBlock();
		if(blockState == null || blockState.getRenderShape() != RenderShape.MODEL) {
			return;
		}
		Level world = blockEntity.getLevel();
		RandomSource rand = world != null ? world.random : RandomSource.create();
		matrices.pushPose();
		this.blockRenderManager.getModelRenderer().tesselateBlock(world, this.blockRenderManager.getBlockModel(blockState), blockState, blockEntity.getBlockPos(), matrices, vertexConsumers.getBuffer(ItemBlockRenderTypes.getChunkRenderType(blockState)), false, rand, blockState.getSeed(blockEntity.getBlockPos()), OverlayTexture.NO_OVERLAY);
		var ls = blockEntity.getMachine().getCurrentAnimated();
		if(ls != null) {
			ls.forEach(a -> {
				if(a.animation().tickLength() > 0) {
					matrices.pushPose();
					matrices.scale(0.999f, 0.999f, 0.999f);
					var from = blockEntity.getMachine().rotatedCoordinate(a.animation().from());
					var to = blockEntity.getMachine().rotatedCoordinate(a.animation().to());
					if(blockEntity.getMachine().isDeconstructing()) {
						var f1 = from;
						from = to;
						to = f1;
					}
					float progress = Math.min(1, Math.max(0, ((float) blockEntity.getMachine().getCurrentTick() + tickDelta) / (float) a.animation().tickLength()));
					double x = Mth.lerp(progress, (float) from.getX(), (float) to.getX());
					double y = Mth.lerp(progress, (float) from.getY(), (float) to.getY());
					double z = Mth.lerp(progress, (float) from.getZ(), (float) to.getZ());
					matrices.translate(x, y, z);
					this.blockRenderManager.getModelRenderer().tesselateBlock(world, this.blockRenderManager.getBlockModel(a.blockState()), a.blockState(), a.animation().to(), matrices, vertexConsumers.getBuffer(ItemBlockRenderTypes.getRenderType(a.blockState(), false)), false, rand, a.blockState().getSeed(blockEntity.getBlockPos()), OverlayTexture.NO_OVERLAY);
					matrices.popPose();
				}
			});
		}
		matrices.popPose();
	}
}