package com.diamssword.greenresurgence.render;

import net.minecraft.world.level.block.state.BlockState;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.ConnectorBlockEntity;
import com.diamssword.greenresurgence.blocks.IDisplayOffset;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Math;
import org.joml.Matrix4f;

public class WireRenderer {
	private static final Vec3 UP = new Vec3(0, 1, 0);
	private static final Vec3 RIGHT = new Vec3(1, 0, 0);

	private static final float CABLE_SIZE = 0.05f;
	private static final float SEGMENTS = 24;
	private static final float baseSag = 1.2f;
	private static final float distanceSag = 0.01f;

	public static void render(WorldRenderContext ctx, MultiBufferSource.BufferSource consumers) {
		Player p = ctx.gameRenderer().getMinecraft().player;
		ConnectorBlockEntity.clientCables.forEach((k) -> {
			if(k.getB().closerToCenterThan(p.position(), GreenResurgence.CONFIG.clientOptions.renders.wireAnchorMaxRenderDistance()) || k.getA().closerToCenterThan(p.position(), GreenResurgence.CONFIG.clientOptions.renders.wireAnchorMaxRenderDistance())) {
				Vec3 off1 = Vec3.ZERO;
				Vec3 off2 = Vec3.ZERO;
				float scale = 1f;
				BlockState st1 = ctx.world().getBlockState(k.getA());
				BlockState st2 = ctx.world().getBlockState(k.getB());
				//if(st1.getBlock() == Blocks.AIR && st2.getBlock() == Blocks.AIR)
				//toRemove.add(k);
				if(st1.getBlock() instanceof IDisplayOffset) {
					off1 = ((IDisplayOffset) st1.getBlock()).getOffset(st1, ctx.world());
					scale = ((IDisplayOffset) st1.getBlock()).getScale(st1, ctx.world());
				}
				if(st2.getBlock() instanceof IDisplayOffset) {
					off2 = ((IDisplayOffset) st2.getBlock()).getOffset(st2, ctx.world());
				}
				if(k.getA().getZ() == k.getB().getZ() && k.getA().getX() == k.getB().getX())
					off1 = off1.add(0.01, 0, 0);
				WireRenderer.renderWireInWorld(ctx.world(), ctx.camera().getPosition(), k.getA().getCenter().add(off1), k.getB().getCenter().add(off2), ctx.matrixStack(), consumers);
				//renderLeashFrom(ctx, k.getA().getCenter().add(off1), k.getB().getCenter().add(off2), scale);
			}
		});
	}

	public static void renderWire(Level level, MultiBufferSource source, PoseStack poseStack, Vec3 from, Vec3 to) {
		VertexConsumer consumer = source.getBuffer(RenderType.entitySolid(GreenResurgence.asRessource("textures/entity/wire.png")));

		Matrix4f matrix = poseStack.last().pose();

		float distance = (float) (to.subtract(from)).length();

		Vec3 middle = from.lerp(to, 0.5).subtract(0, baseSag + (distance * distanceSag), 0);

		Vec3 lastTopLeft = null;
		Vec3 lastBottomLeft = null;
		Vec3 lastTopRight = null;
		Vec3 lastBottomRight = null;
		int fromSkyLight = level.getBrightness(LightLayer.SKY, BlockPos.containing(from.x, from.y, from.z));
		int toSkyLight = level.getBrightness(LightLayer.SKY, BlockPos.containing(to.x, to.y, to.z));

		int fromBlockLight = level.getBrightness(LightLayer.BLOCK, BlockPos.containing(from.x, from.y, from.z));
		int toBlockLight = level.getBrightness(LightLayer.BLOCK, BlockPos.containing(to.x, to.y, to.z));

		float tile = 0f;//distance*(1f/24f)*CABLE_SIZE;
		float vOffset = ((distance / CABLE_SIZE) / SEGMENTS) * 0.065f;

		for(int i = 0; i <= SEGMENTS; i++) {
			float progress = i / SEGMENTS;

			float effector = 0;
		/*	if(wire != null && SimpleRadioLibrary.CLIENT_CONFIG.wire.effect) {
				double effectDuration = distance * SimpleRadioLibrary.CLIENT_CONFIG.wire.effectTime;
				for(Wire.Effect effect : wire.effectList) {
					float effectProgress = (float) ((effect.progress + (effect.direction * partialTick)) / effectDuration);

					float effectDistance = Math.abs(effectProgress - progress);
					if(effectDistance <= 0.1f) {
						effector += (0.1f - effectDistance) * 10f;
					}
				}
			}
*/
			Vec3 fromMiddle = from.lerp(middle, progress);
			Vec3 middleTo = middle.lerp(to, progress);

			Vec3 segmentPosition = fromMiddle.lerp(middleTo, progress);

			Vec3 direction = fromMiddle.lerp(middleTo, progress + 0.05f).subtract(segmentPosition).normalize();

			Vec3 side = direction.cross((direction.y == -1 || direction.y == 1) ? RIGHT : UP).normalize().scale(CABLE_SIZE / 2);
			Vec3 up = side.cross(direction).normalize().scale(CABLE_SIZE / 2);

			Vec3 otherSide = side.reverse();
			Vec3 down = up.reverse();

			Vec3 topLeft = segmentPosition.add(otherSide).add(up);
			Vec3 bottomLeft = segmentPosition.add(otherSide).add(down);
			Vec3 topRight = segmentPosition.add(side).add(up);
			Vec3 bottomRight = segmentPosition.add(side).add(down);

			if(lastTopLeft != null) {
				int skyLight = (int) Mth.lerp(progress, (float) fromSkyLight, (float) toSkyLight);
				int blockLight = (int) Mth.lerp(
						Math.clamp(0, 1, effector),
						Mth.lerp(progress, (float) fromBlockLight, (float) toBlockLight),
						15f
				);

				float newTile = vOffset + ((vOffset * SEGMENTS) * progress);

				int overlay = Math.clamp(0, 10, Math.round(effector * 5));
				int packedLight = LightTexture.pack(blockLight, skyLight);

				buildQuad(consumer, matrix, overlay, packedLight, up.normalize(), 0.0625f, vOffset, newTile, lastTopRight, topRight, topLeft, lastTopLeft);
				buildQuad(consumer, matrix, overlay, packedLight, side.normalize(), 2f, vOffset, newTile, lastBottomRight, bottomRight, topRight, lastTopRight);
				buildQuad(consumer, matrix, overlay, packedLight, down.normalize(), 1.1875f, vOffset, newTile, lastBottomLeft, bottomLeft, bottomRight, lastBottomRight);
				buildQuad(consumer, matrix, overlay, packedLight, otherSide.normalize(), 3.25f, vOffset, newTile, lastTopLeft, topLeft, bottomLeft, lastBottomLeft);
			}

			lastTopLeft = topLeft;
			lastBottomLeft = bottomLeft;
			lastTopRight = topRight;
			lastBottomRight = bottomRight;
		}
	}

	public static void renderWireInWorld(Level level, Vec3 offset, Vec3 from, Vec3 to, PoseStack poseStack, MultiBufferSource source) {
		//Vec3 offset = wire.getPosition(partialTick);

		poseStack.pushPose();
		poseStack.translate(-offset.x, -offset.y, -offset.z);

		renderWire(level, source, poseStack, from, to);

		poseStack.popPose();
	}

	/*
		public static void renderPlayer(AbstractClientPlayer player, MultiBufferSource source, PoseStack poseStack, float partialTick, @Nullable Camera camera) {
			ItemStack wire = RadioManager.getInstance().isEntityHolding(player, stack -> stack.is(SimpleRadioItems.COPPER_WIRE));
			if(wire != null) {
				CompoundTag tag = wire.getOrCreateTag();
				if(tag.contains("connectTo")) {
					Router router = ClientRadioManager.getInstance().getRouter(tag.getUUID("connectTo"));
					if(router == null) return;

					ClientLevel level = player.clientLevel;

					Vec3 holdPosition = player.getRopeHoldPosition(partialTick);
					Vec3 connectionPosition = router.getConnectionPosition();

					Vec3 offset = player.getPosition(partialTick);

					poseStack.pushPose();
					if(camera != null) {
						Vec3 cameraPos = camera.getPosition();
						poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);

						renderWire(level, source, poseStack, holdPosition, connectionPosition, null, partialTick);
					} else {
						poseStack.translate(-offset.x, -offset.y, -offset.z);

						renderWire(level, source, poseStack, holdPosition, connectionPosition, null, partialTick);
					}
					poseStack.popPose();
				}
			}
		}
	*/
	public static void buildQuad(VertexConsumer consumer, Matrix4f matrix, int overlay, int packedLight, Vec3 normal, float index, float offset, float tile, Vec3 one, Vec3 two, Vec3 three, Vec3 four) {
		consumer.vertex(matrix, (float) one.x, (float) one.y, (float) one.z).color(1f, 1f, 1f, 1f).uv(index, tile)
				.overlayCoords(OverlayTexture.pack(overlay, 15)).uv2(packedLight).normal((float) normal.x, (float) normal.y, (float) normal.z).endVertex();
		consumer.vertex(matrix, (float) two.x, (float) two.y, (float) two.z).color(1f, 1f, 1f, 1f).uv(index, offset + tile)
				.overlayCoords(OverlayTexture.pack(overlay, 15)).uv2(packedLight).normal((float) normal.x, (float) normal.y, (float) normal.z).endVertex();
		consumer.vertex(matrix, (float) three.x, (float) three.y, (float) three.z).color(1f, 1f, 1f, 1f).uv(index, offset + tile)
				.overlayCoords(OverlayTexture.pack(overlay, 15)).uv2(packedLight).normal((float) normal.x, (float) normal.y, (float) normal.z).endVertex();
		consumer.vertex(matrix, (float) four.x, (float) four.y, (float) four.z).color(1f, 1f, 1f, 1f).uv(index, tile)
				.overlayCoords(OverlayTexture.pack(overlay, 15)).uv2(packedLight).normal((float) normal.x, (float) normal.y, (float) normal.z).endVertex();
	}
}