package com.diamssword.greenresurgence.render.customPose;

import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.character.customPoses.IPlayerCustomPose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class CarryingPoseRenderer implements ICustomPoseRenderer {
	@Override
	public void transforms(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, PlayerModel model, IPlayerCustomPose pose) {
		var et = abstractClientPlayerEntity.getComponent(Components.PLAYER_DATA).getCarriedEntity();
		if(et.isPresent()) {
			renderEntity(et.get(), matrixStack, abstractClientPlayerEntity.getBbHeight(), 180);
		}

	}

	private void renderEntity(Entity et, PoseStack matrixStack, float yoffset, float yangle) {
		var mc = Minecraft.getInstance();
		var render = mc.getEntityRenderDispatcher().getRenderer(et);
		if(render != null) {
			matrixStack.pushPose();
			var vertex = mc.renderBuffers().bufferSource();

			matrixStack.mulPose(Axis.YN.rotationDegrees(yangle));
			matrixStack.translate(0, yoffset, 0);
			var l = mc.getEntityRenderDispatcher().getPackedLightCoords(et, mc.getFrameTime());
			render.render(et, 0, 0, matrixStack, vertex, l);
			matrixStack.popPose();
		}
	}

	@Override
	public void beforeRender(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {
		
	}

	@Override
	public void firstPersonRender(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, IPlayerCustomPose pose) {
		var et = abstractClientPlayerEntity.getComponent(Components.PLAYER_DATA).getCarriedEntity();
		if(et.isPresent()) {
			var mc = Minecraft.getInstance();
			renderEntity(et.get(), matrixStack, 0.5f, mc.player.yBobO);
		}
	}

	@Override
	public void angles(AbstractClientPlayer player, PlayerModel model, IPlayerCustomPose pose) {
		model.leftArm.xRot = (float) Math.toRadians(-180);
		model.rightArm.xRot = (float) Math.toRadians(-180);
		model.leftSleeve.xRot = model.leftArm.xRot;
		model.rightSleeve.xRot = model.rightArm.xRot;
	}

	@Override
	public Vec3 Offset(AbstractClientPlayer player, IPlayerCustomPose pose) {
		return Vec3.ZERO;
	}
}
