package com.diamssword.greenresurgence.render;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Map;

public class BlueprintRenderer {


	public static void renderBlocks(WorldRenderContext context, BlockPos anchor, Map<BlockPos, BlockState> blocks) {
		Minecraft client = Minecraft.getInstance();
		Camera camera = context.camera();
		var prev = new PreviewBlockRenderView(context.world(), anchor, blocks);
		PoseStack matrices = context.matrixStack();
		matrices.pushPose();

		Vec3 camPos = camera.getPosition().reverse();
		matrices.translate(camPos.x(), camPos.y(), camPos.z());

		MultiBufferSource.BufferSource consumers = Minecraft.getInstance().renderBuffers().bufferSource();

		RandomSource random = client.level != null ? client.level.random : RandomSource.create();

		BlockRenderDispatcher blockRenderer = client.getBlockRenderer();

		ModelBlockRenderer modelRenderer = blockRenderer.getModelRenderer();
		VertexConsumer vb = new ColoringVertexConsumer(consumers.getBuffer(RenderType.translucent()), 1f, 1f, 1f, 0.6f);
		for(Map.Entry<BlockPos, BlockState> entry : blocks.entrySet()) {
			matrices.pushPose();

			BlockPos pos = entry.getKey().offset(anchor);
			matrices.translate(pos.getX(), pos.getY(), pos.getZ());
			matrices.scale(1.001f, 1.001f, 1.001f);
			BlockState state = entry.getValue();

			if(state.isAir())
				continue;

			BakedModel model = blockRenderer.getBlockModel(state);

			modelRenderer.tesselateBlock(
					prev,
					model,
					state,
					pos,
					matrices,
					vb,
					true,
					random,
					state.getSeed(pos),
					OverlayTexture.NO_OVERLAY
			);
			matrices.popPose();
		}

		consumers.endBatch();
		matrices.popPose();
	}

	public record ColoringVertexConsumer(VertexConsumer delegate, float red, float green, float blue, float alpha) implements VertexConsumer {
		@Override
		public VertexConsumer vertex(double x, double y, double z) {
			delegate.vertex(x, y, z);
			return this;
		}

		@Override
		public VertexConsumer color(int r, int g, int b, int a) {
			delegate.color((int) (r * red), (int) (g * green), (int) (b * blue), (int) (a * alpha));
			return this;
		}

		@Override
		public VertexConsumer uv(float u, float v) {
			delegate.uv(u, v);
			return this;
		}

		@Override
		public VertexConsumer overlayCoords(int u, int v) {
			delegate.overlayCoords(u, v);
			return this;
		}

		@Override
		public VertexConsumer uv2(int u, int v) {
			delegate.uv2(u, v);
			return this;
		}

		@Override
		public VertexConsumer normal(float x, float y, float z) {
			delegate.normal(x, y, z);
			return this;
		}

		@Override
		public void endVertex() {
			delegate.endVertex();
		}

		@Override
		public void defaultColor(int r, int g, int b, int a) {
			delegate.defaultColor((int) (r * red), (int) (g * green), (int) (b * blue), (int) (a * alpha));
		}

		@Override
		public void unsetDefaultColor() {
			delegate.unsetDefaultColor();
		}
	}

	public static class PreviewBlockRenderView implements BlockAndTintGetter {
		private final BlockAndTintGetter world;
		private final BlockPos anchor;
		private final Map<BlockPos, BlockState> preview;

		public PreviewBlockRenderView(BlockAndTintGetter world, BlockPos anchor, Map<BlockPos, BlockState> preview) {
			this.world = world;
			this.anchor = anchor;
			this.preview = preview;
		}

		@Override
		public float getShade(Direction direction, boolean shaded) {
			return world.getShade(direction, shaded);
		}

		@Override
		public LevelLightEngine getLightEngine() {
			return world.getLightEngine();
		}

		@Override
		public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
			return world.getBlockTint(pos, colorResolver);
		}

		@Override
		public @Nullable BlockEntity getBlockEntity(BlockPos pos) {
			return null;
		}

		@Override
		public BlockState getBlockState(BlockPos pos) {
			return preview.getOrDefault(pos.subtract(anchor), Blocks.AIR.defaultBlockState());
		}

		@Override
		public FluidState getFluidState(BlockPos pos) {
			return Fluids.EMPTY.defaultFluidState();
		}

		@Override
		public int getHeight() {
			return world.getHeight();
		}

		@Override
		public int getMinBuildHeight() {
			return world.getMinBuildHeight();
		}
	}
}
