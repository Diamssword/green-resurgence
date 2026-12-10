package com.diamssword.greenresurgence.render;

import com.diamssword.greenresurgence.systems.lootables.ClientLootedData;
import com.diamssword.greenresurgence.systems.lootables.LootEntry;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.SheetedDecalTextureGenerator;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Draws the vanilla breaking decal for every looted block with active progress. The block itself
 * is rendered by the chunk mesher; only the crack overlay is drawn here.
 */
@Environment(EnvType.CLIENT)
public final class LootedBlockOverlayRenderer {
	private LootedBlockOverlayRenderer() {
	}

	public static void render(WorldRenderContext context) {
		Minecraft minecraft = Minecraft.getInstance();
		var level = context.world();
		if(level == null)
			return;

		List<ClientLootedData.Entry> entries = ClientLootedData.snapshot();
		if(entries.isEmpty())
			return;

		PoseStack matrices = context.matrixStack();
		Vec3 camera = context.camera().getPosition();
		MultiBufferSource consumers = context.consumers();
		BlockRenderDispatcher dispatcher = minecraft.getBlockRenderer();

		for(ClientLootedData.Entry entry : entries) {
			if(entry.durability <= 0 || entry.durability >= LootEntry.MAX)
				continue;

			BlockPos pos = entry.pos;
			BlockState state = level.getBlockState(pos);
			if(entry.original == null) {
				if(state.isAir())
					continue;
				entry.original = state;
			}
			if(state.isAir() || state != entry.original) {
				ClientLootedData.remove(pos);
				continue;
			}

			AABB box = new AABB(pos.getX(), pos.getY(), pos.getZ(),
					pos.getX() + 1.0, pos.getY() + 1.0, pos.getZ() + 1.0);
			if(!context.frustum().isVisible(box))
				continue;

			matrices.pushPose();
			matrices.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);

			int stage = Mth.clamp((LootEntry.MAX - entry.durability) * 9 / LootEntry.MAX, 0, 9);
			PoseStack.Pose pose = matrices.last();
			VertexConsumer consumer = new SheetedDecalTextureGenerator(
					consumers.getBuffer(ModelBakery.DESTROY_TYPES.get(stage)),
					pose.pose(), pose.normal(), 1.0f);
			dispatcher.renderBreakingTexture(state, pos, level, matrices, consumer);
			matrices.popPose();
		}

		if(consumers instanceof MultiBufferSource.BufferSource buffers)
			buffers.endBatch();
	}
}
