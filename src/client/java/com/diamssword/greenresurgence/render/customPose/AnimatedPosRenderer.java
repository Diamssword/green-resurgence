package com.diamssword.greenresurgence.render.customPose;

import com.diamssword.greenresurgence.render.customPose.animated.AnimatedPosGeoModel;
import com.diamssword.greenresurgence.render.customPose.animated.PlayerModelBakedGeoModel;
import com.diamssword.greenresurgence.systems.character.customPoses.AnimatedPose;
import com.diamssword.greenresurgence.systems.character.customPoses.IPlayerCustomPose;
import com.mojang.blaze3d.vertex.PoseStack;
import software.bernie.geckolib.core.animation.AnimationState;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;

public class AnimatedPosRenderer implements ICustomPoseRenderer {

	private static final AnimatedPosGeoModel animationModel = new AnimatedPosGeoModel();
	private static final Map<PlayerModel<AbstractClientPlayer>, PlayerModelBakedGeoModel> models = new HashMap<>();

	@Override
	public void transforms(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {

	}

	@Override
	public void angles(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {
		AnimatedPose anim = (AnimatedPose) pose;
		animationModel.getAnimationProcessor().setActiveModel(models.computeIfAbsent(model, a -> new PlayerModelBakedGeoModel(model)));
		var partialTick = Minecraft.getInstance().getFrameTime();
		float limbSwingAmount = 0;
		float limbSwing = 0;

		boolean shouldSit = player.isPassenger() && (player.getVehicle() != null);
		if(!shouldSit && player.isAlive()) {
			limbSwingAmount = player.walkAnimation.speed(partialTick);
			limbSwing = player.walkAnimation.position(partialTick);

			if(limbSwingAmount > 1f)
				limbSwingAmount = 1f;
		}
		float motionThreshold = 0.015f;
		Vec3 velocity = player.getDeltaMovement();
		float avgVelocity = (float) ((Math.abs(velocity.x) + Math.abs(velocity.z)) / 2f);
		AnimationState<AnimatedPose> animationState = new AnimationState<>(anim, limbSwing, limbSwingAmount, partialTick, avgVelocity >= motionThreshold && limbSwingAmount != 0);
		animationModel.handleAnimations(anim, player.getId(), animationState);
		model.leftSleeve.copyFrom(model.leftArm);
		model.rightSleeve.copyFrom(model.rightArm);
		model.leftPants.copyFrom(model.leftLeg);
		model.rightPants.copyFrom(model.rightLeg);
		model.hat.copyFrom(model.head);
		model.jacket.copyFrom(model.body);
	}


	@Override
	public void beforeRender(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model, IPlayerCustomPose pose) {

	}

	@Override
	public void firstPersonRender(AbstractClientPlayer abstractClientPlayerEntity, PoseStack matrixStack, IPlayerCustomPose pose) {

	}

}
