package com.diamssword.greenresurgence.render.customPose;

import com.diamssword.greenresurgence.systems.character.customPoses.IPlayerCustomPose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;

public class LayingRenderer implements ICustomPoseRenderer {
	@Override
	public void transforms(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {
		matrixStack.mulPose(Axis.XN.rotationDegrees(-90));
		matrixStack.translate(0, -1, -0.08);
		if(model.crouching)
			matrixStack.translate(0, 0, -0.2);
		model.crouching = false;
	}

	@Override
	public void beforeRender(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {

	}

	@Override
	public void firstPersonRender(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, IPlayerCustomPose pose) {

	}

	@Override
	public void angles(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {

		model.rightLeg.zRot = (float) Math.toRadians(12);
		model.leftLeg.zRot = (float) Math.toRadians(-5);
		model.rightPants.zRot = model.rightLeg.zRot;
		model.leftPants.zRot = model.leftLeg.zRot;
		model.leftArm.zRot = (float) Math.toRadians(-20);
		model.rightArm.zRot = (float) Math.toRadians(15);
		model.rightSleeve.zRot = model.rightArm.zRot;
		model.leftSleeve.zRot = model.leftArm.zRot;
	}
}
