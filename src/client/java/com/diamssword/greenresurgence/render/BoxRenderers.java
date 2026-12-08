package com.diamssword.greenresurgence.render;

import com.diamssword.greenresurgence.gui.faction.ClaimAntennaGui;
import com.diamssword.greenresurgence.items.helpers.IStructureProvider;
import com.diamssword.greenresurgence.network.CurrentZonePacket;
import com.diamssword.greenresurgence.render.environment.EnvironementAreas;
import com.diamssword.greenresurgence.structure.StructureInfos;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.debug.DebugRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class BoxRenderers {
	public static void drawAdventureOutline(BlockPos pos, net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext ctx) {
		drawAdventureOutline(pos, ctx, 1, 1, 1);
	}

	public static void drawAdventureOutline(BlockPos pos, net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext ctx, float r, float g, float b) {

		BlockState st = ctx.world().getBlockState(pos);
		PoseStack matrix = ctx.matrixStack();
		matrix.pushPose();
		VoxelShape shape = st.getShape(ctx.world(), pos, CollisionContext.of(ctx.gameRenderer().getMinecraft().player));
		Vec3 camPos = ctx.camera().getPosition();
		matrix.translate(-camPos.x, -camPos.y, -camPos.z);
		if(shape != null && !shape.isEmpty()) {
			shape = shape.move(pos.getX(), pos.getY(), pos.getZ());
			AABB box = shape.bounds().inflate(0.005);
			long ticks = Minecraft.getInstance().level.getGameTime();
			float tot = (float) (Math.sin(2 * Math.PI * ticks / 40) * (0.7f - -0f) / 2 + (0.7f + -0f) / 2); // Math.min(0.5f,(ticks % 20) / 20f);
			LevelRenderer.renderLineBox(matrix, ctx.consumers().getBuffer(RenderType.LINES), box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ, r, g, b, 0.3f + tot);

		}
		matrix.popPose();
	}

	public static void drawStructureBox(WorldRenderContext ctx, MultiBufferSource.BufferSource consumers, Vec3 pos, Vec3 size, float r, float g, float b, float a) {

		var matrix = ctx.matrixStack();
		matrix.pushPose();
		var cam = ctx.camera().getPosition();
		matrix.translate(pos.x - cam.x, pos.y - cam.y, pos.z - cam.z);

		LevelRenderer.renderLineBox(matrix, consumers.getBuffer(RenderType.LINES), 0, 0, 0, size.x, size.y, size.z, r, g, b, a);
		matrix.popPose();
	}

	public static void drawStructureItemOverlay(WorldRenderContext ctx, MultiBufferSource.BufferSource consumers) {
		Minecraft mc = Minecraft.getInstance();
		ItemStack st = mc.player.getMainHandItem();
		if(st != null && st.getItem() instanceof IStructureProvider provider) {
			drawStructureOverlay(ctx, consumers, provider, st);
		}
		ItemStack st1 = mc.player.getItemInHand(InteractionHand.OFF_HAND);
		if(st1 != null && st1.getItem() instanceof IStructureProvider provider) {
			drawStructureOverlay(ctx, consumers, provider, st1);
		}
	}

	public static void drawStructureOverlay(WorldRenderContext ctx, MultiBufferSource.BufferSource consumers, IStructureProvider provider, ItemStack st) {
		Minecraft mc = Minecraft.getInstance();
		Direction d = provider.getDirection(st, mc.level);
		ResourceLocation name = provider.getStructureName(st, mc.level);
		BlockPos pos = provider.getPosition(st, mc.level);
		IStructureProvider.StructureType jigsaw = provider.strutctureType(st, mc.level);
		if(pos != null && name != null && d != null) {

			StructureInfos.StructureInfo inf = StructureInfos.getInfos(name, d, jigsaw);
			BlockPos pos1 = pos;
			int i, j, k;
			if(!inf.blocks().isEmpty())
				BlueprintRenderer.renderBlocks(ctx, pos, inf.blocks());
			if(jigsaw == IStructureProvider.StructureType.jigsaw) {
				i = j = k = 1;
				switch(d) {
					case NORTH -> {
						pos1 = pos.offset(-inf.offset().getX() - (inf.size().getX()), -inf.offset().getY(), -inf.offset().getZ() - (inf.size().getZ()));
					}
					case SOUTH -> {
						pos1 = pos.offset(-inf.offset().getX(), -inf.offset().getY(), -inf.offset().getZ());
					}
					case WEST -> {
						pos1 = pos.offset(-inf.offset().getX() - inf.size().getX(), -inf.offset().getY(), -inf.offset().getZ());
					}
					case EAST -> {
						pos1 = pos.offset(-inf.offset().getX(), -inf.offset().getY(), -inf.offset().getZ() - inf.size().getZ());
					}
				}
			} else {
				i = j = k = 0;
				switch(d) {
					case NORTH -> {
						pos1 = pos.offset(-inf.offset().getX(), inf.offset().getY(), -inf.offset().getZ());
					}
					case SOUTH -> {
						pos1 = pos.offset(inf.offset().getX(), inf.offset().getY(), inf.offset().getZ());
					}
					case WEST -> {
						pos1 = pos.offset(-inf.offset().getX(), inf.offset().getY(), inf.offset().getZ());
					}
					case EAST -> {
						pos1 = pos.offset(inf.offset().getX(), inf.offset().getY(), -inf.offset().getZ());
					}
				}
			}

			drawStructureBox(ctx, consumers, new Vec3(pos.getX(), pos.getY(), pos.getZ()), new Vec3(1, 1, 1), 0.5f, 1f, 1, 1);
			drawStructureBox(ctx, consumers, new Vec3(pos1.getX(), pos1.getY(), pos1.getZ()), new Vec3(inf.size().getX() + i, inf.size().getY() + j, inf.size().getZ() + k), 1, 0.5f, 1, 1);
		}
	}

	public static void drawBaseOverlays(WorldRenderContext ctx, MultiBufferSource.BufferSource consumers) {
		Minecraft mc = Minecraft.getInstance();

		if(mc.level != null) {
			if(mc.getEntityRenderDispatcher().shouldRenderHitBoxes()) {
				CurrentZonePacket.DebugViews.forEach(b -> {
					MultiBufferSource.BufferSource store = Minecraft.getInstance().renderBuffers().bufferSource();
					MultiBufferSource.BufferSource store1 = Minecraft.getInstance().renderBuffers().crumblingBufferSource();

					int hash = b.getLeft().hashCode();
					int c1 = (hash) & 0xFF;
					int c2 = (hash >> 8) & 0xFF;
					int c3 = (hash >> 16) & 0xFF;
					float red = Math.min(Math.max(c1 % 255f, 0f), 255f);
					float green = Math.min(Math.max(c2 % 255f, 0f), 255f);
					float blue = Math.min(Math.max(c3 % 255f, 0f), 255f);
					DebugRenderer.renderFilledBox(ctx.matrixStack(), store, new BlockPos(b.getRight().minX(), b.getRight().minY(), b.getRight().minZ()), new BlockPos(b.getRight().maxX() + 1, b.getRight().maxY() + 1, b.getRight().maxZ() + 1), red, green, blue, 0.2f);
					BlockPos p1 = b.getRight().getCenter();
					DebugRenderer.renderFloatingText(ctx.matrixStack(), store1, "Camp: " + b.getLeft(), p1.getX(), p1.getY(), p1.getZ(), 0xffffff, 0.1f, true, 0, true);
					DebugRenderer.renderFloatingText(ctx.matrixStack(), store1, b.getMiddle().toString(), p1.getX(), p1.getY() - 1, p1.getZ(), 0xffffff, 0.1f, true, 0, true);
					drawStructureBox(ctx, consumers, new Vec3(b.getRight().minX(), b.getRight().minY(), b.getRight().minZ()), Vec3.atLowerCornerOf(b.getRight().getLength().offset(1, 1, 1)), red, green, blue, 1);
				});
			} else if(ClaimAntennaGui.viewBounds && mc.player != null && CurrentZonePacket.currentZone != null) {
				CurrentZonePacket.currentZone.zones.forEach(z -> {
					var b = z.getBounds();
					if(b.getCenter().closerToCenterThan(mc.cameraEntity.position(), 128)) {
						drawStructureBox(ctx, consumers, new Vec3(b.minX(), Math.min(b.maxY(), Math.max(b.minY(), Math.ceil(mc.player.getY()))), b.minZ()), new Vec3(b.getLength().getX() + 1, 0, b.getLength().getY() + 1), 1f, 0.8f, 0.8f, 0.8f);
						drawStructureBox(ctx, consumers, new Vec3(b.minX(), b.minY(), b.minZ()), Vec3.atLowerCornerOf(b.getLength().offset(1, 1, 1)), 1f, 1f, 1f, 1);
					}
				});
			}
		}
	}

	public static void drawEnvironmentOverlays(WorldRenderContext ctx, MultiBufferSource.BufferSource consumers) {
		Minecraft mc = Minecraft.getInstance();

		if(mc.level != null && mc.getEntityRenderDispatcher().shouldRenderHitBoxes()) {
			EnvironementAreas.fogAreas.forEach(b -> {
				MultiBufferSource.BufferSource store = Minecraft.getInstance().renderBuffers().bufferSource();
				MultiBufferSource.BufferSource store1 = Minecraft.getInstance().renderBuffers().crumblingBufferSource();

				int hash = b.hashCode();
				int c1 = (hash) & 0xFF;
				int c2 = (hash >> 8) & 0xFF;
				int c3 = (hash >> 16) & 0xFF;
				float red = Math.min(Math.max(c1 % 255f, 0f), 255f);
				float green = Math.min(Math.max(c2 % 255f, 0f), 255f);
				float blue = Math.min(Math.max(c3 % 255f, 0f), 255f);
				Vec3 p1 = b.getBox().getCenter();
				DebugRenderer.renderFloatingText(ctx.matrixStack(), store1, "EnvArea:  " + b.getType(), p1.x(), p1.y(), p1.z(), 0xffffff, 0.1f, true, 0, true);
				drawStructureBox(ctx, consumers, new Vec3(b.getBox().minX, b.getBox().minY, b.getBox().minZ), new Vec3(b.getBox().getXsize(), b.getBox().getYsize(), b.getBox().getZsize()).add(1, 1, 1), red, green, blue, 1);
			});
		}


	}
}
