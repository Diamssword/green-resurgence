package com.diamssword.greenresurgence.render.customPose;

import com.diamssword.greenresurgence.systems.character.customPoses.IPlayerCustomPose;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

public class SittingRenderer implements ICustomPoseRenderer {
	@Override
	public void transforms(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, PlayerModel model, IPlayerCustomPose pose) {

	}

	@Override
	public void beforeRender(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {

	}

	@Override
	public void firstPersonRender(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, IPlayerCustomPose pose) {

	}

	@Override
	public void angles(AbstractClientPlayer player, PlayerModel model, IPlayerCustomPose pose) {
		model.leftLeg.xRot = (float) Math.toRadians(-80);
		model.rightLeg.xRot = (float) Math.toRadians(-80);
		model.rightLeg.yRot = (float) Math.toRadians(12);
		model.leftLeg.yRot = (float) Math.toRadians(-12);
		model.rightPants.xRot = model.rightLeg.xRot;
		model.leftPants.xRot = model.leftLeg.xRot;
		model.rightPants.yRot = model.rightLeg.yRot;
		model.leftPants.yRot = model.leftLeg.yRot;
	}

	@Override
	public Vec3 Offset(AbstractClientPlayer player, IPlayerCustomPose pose) {
		return new Vec3(0, -0.5, 0);
	}

}
