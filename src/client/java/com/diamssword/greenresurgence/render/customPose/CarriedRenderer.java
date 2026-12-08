package com.diamssword.greenresurgence.render.customPose;

import com.diamssword.greenresurgence.systems.character.customPoses.IPlayerCustomPose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

public class CarriedRenderer implements ICustomPoseRenderer {
	@Override
	public void transforms(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, PlayerModel model, IPlayerCustomPose pose) {
		matrixStack.translate(0, 0.5f, 1.2f);
		matrixStack.mulPose(Axis.XN.rotationDegrees(90));

	}

	@Override
	public void beforeRender(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {
		
	}

	@Override
	public void firstPersonRender(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, IPlayerCustomPose pose) {

	}

	@Override
	public void angles(AbstractClientPlayer player, PlayerModel model, IPlayerCustomPose pose) {
		model.leftArm.xRot = (float) Math.toRadians(-85);
		model.rightArm.xRot = (float) Math.toRadians(-85);
		model.leftSleeve.xRot = model.leftArm.xRot;
		model.rightSleeve.xRot = model.rightArm.xRot;
	}

	@Override
	public Vec3 Offset(AbstractClientPlayer player, IPlayerCustomPose pose) {
		return Vec3.ZERO;
	}

}
