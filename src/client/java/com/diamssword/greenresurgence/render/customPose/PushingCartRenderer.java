package com.diamssword.greenresurgence.render.customPose;

import com.diamssword.greenresurgence.systems.character.customPoses.IPlayerCustomPose;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class PushingCartRenderer implements ICustomPoseRenderer {
	@Override
	public void transforms(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, PlayerModel model, IPlayerCustomPose pose) {model.riding = false;}

	@Override
	public void beforeRender(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {

	}

	@Override
	public void firstPersonRender(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, IPlayerCustomPose pose) {

	}

	@Override
	public void angles(AbstractClientPlayer player, PlayerModel model, IPlayerCustomPose pose) {
		Vec3 movement = Vec3.ZERO;
		if(player.isPassenger()) {
			var v = player.getVehicle();
			movement = v.position().subtract(v.xo, v.yo, v.zo);
		}
		double horizontalSpeed = Math.sqrt(movement.x * movement.x + movement.z * movement.z);
		float intensity = Mth.clamp((float) (horizontalSpeed / 1.5), 0.0F, 1.0F);
		float phase = (player.tickCount + Minecraft.getInstance().getFrameTime()) * 1.2F;

		model.rightLeg.xRot =
				Mth.cos(phase * 0.6662F) * 1.4F * intensity;

		model.leftLeg.xRot =
				Mth.cos(phase * 0.6662F + (float) Math.PI) * 1.4F * intensity;

		model.rightArm.xRot = (float) Math.toRadians(-90);
		model.leftArm.xRot = (float) Math.toRadians(-90);

		model.leftPants.copyFrom(model.leftLeg);
		model.rightPants.copyFrom(model.rightLeg);
		model.leftSleeve.copyFrom(model.leftArm);
		model.rightSleeve.copyFrom(model.rightArm);
	}

	@Override
	public Vec3 Offset(AbstractClientPlayer player, IPlayerCustomPose pose) {
		return Vec3.ZERO;
	}
}
