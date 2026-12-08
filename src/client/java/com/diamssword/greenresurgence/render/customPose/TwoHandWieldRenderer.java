package com.diamssword.greenresurgence.render.customPose;

import com.diamssword.greenresurgence.items.equipment.ICustomPoseWeapon;
import com.diamssword.greenresurgence.systems.character.customPoses.IPlayerCustomPose;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;

public class TwoHandWieldRenderer implements ICustomPoseRenderer {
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
		var alt = false;
		var chain = false;
		if(player.getMainHandItem().getItem() instanceof ICustomPoseWeapon wi) {
			var pose1 = wi.customPoseMode(player.getMainHandItem());
			alt = pose1 == 1;
			chain = pose1 == 2;
		}
		if(!chain) {
			if(player.getMainArm() == HumanoidArm.RIGHT) {
				model.rightArm.zRot = (float) Math.toRadians(-20);
				model.rightArm.xRot = model.rightArm.xRot + (float) Math.toRadians(-50);
				model.leftArm.xRot = (model.rightArm.xRot * 0.5f) + (float) Math.toRadians(alt ? -10 : -30);
				model.leftArm.yRot = -(float) Math.toRadians(-30);
				model.rightArm.yRot = -model.leftArm.yRot;
			} else {
				model.leftArm.zRot = (float) Math.toRadians(20);
				model.leftArm.xRot = model.leftArm.xRot + (float) Math.toRadians(-50);
				model.rightArm.xRot = (model.leftArm.xRot * 0.5f) + (float) Math.toRadians(-10);
				model.rightArm.yRot = (float) Math.toRadians(-30);
				model.leftArm.yRot = -model.rightArm.yRot;
			}
		} else {
			if(player.getMainArm() == HumanoidArm.RIGHT) {
				model.rightArm.zRot = (float) Math.toRadians(20);
				model.leftArm.xRot = (model.rightArm.xRot * 0.5f) + (float) Math.toRadians(-80);
				model.leftArm.yRot = -(float) Math.toRadians(-30);
				model.rightArm.yRot = -model.leftArm.yRot;
			} else {
				model.leftArm.zRot = (float) Math.toRadians(20);
				model.rightArm.xRot = (model.leftArm.xRot * 0.5f) + (float) Math.toRadians(-80);
				model.rightArm.yRot = -(float) Math.toRadians(30);
				model.leftArm.yRot = -model.rightArm.yRot;
			}
		}
		model.leftSleeve.copyFrom(model.leftArm);
		model.rightSleeve.copyFrom(model.rightArm);
	}

	@Override
	public Vec3 Offset(AbstractClientPlayer player, IPlayerCustomPose pose) {
		return Vec3.ZERO;
	}
}
