package com.diamssword.greenresurgence.render.customPose.animated;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.character.customPoses.AnimatedPose;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animation.AnimationProcessor;
import software.bernie.geckolib.core.molang.MolangParser;
import software.bernie.geckolib.core.molang.MolangQueries;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.util.RenderUtils;

public class AnimatedPosGeoModel extends GeoModel<AnimatedPose> {
	private final ResourceLocation animationsPath;

	public AnimatedPosGeoModel() {
		this.animationsPath = buildFormattedAnimationPath();

	}

	@Override
	public void applyMolangQueries(AnimatedPose animatable, double animTime) {
		var entity = animatable.player;
		MolangParser parser = MolangParser.INSTANCE;
		Minecraft mc = Minecraft.getInstance();

		parser.setMemoizedValue(MolangQueries.LIFE_TIME, () -> animTime / 20d);
		parser.setMemoizedValue(MolangQueries.ACTOR_COUNT, mc.level::getEntityCount);
		parser.setMemoizedValue(MolangQueries.TIME_OF_DAY, () -> mc.level.getDayTime() / 24000f);
		parser.setMemoizedValue(MolangQueries.MOON_PHASE, mc.level::getMoonPhase);

		parser.setMemoizedValue(MolangQueries.DISTANCE_FROM_CAMERA, () -> mc.gameRenderer.getMainCamera().getPosition().distanceTo(entity.position()));
		parser.setMemoizedValue(MolangQueries.IS_ON_GROUND, () -> RenderUtils.booleanToFloat(entity.onGround()));
		parser.setMemoizedValue(MolangQueries.IS_IN_WATER, () -> RenderUtils.booleanToFloat(entity.isInWater()));
		parser.setMemoizedValue(MolangQueries.IS_IN_WATER_OR_RAIN, () -> RenderUtils.booleanToFloat(entity.isInWaterRainOrBubble()));
		parser.setMemoizedValue(MolangQueries.IS_ON_FIRE, () -> RenderUtils.booleanToFloat(entity.isOnFire()));

		parser.setMemoizedValue(MolangQueries.HEALTH, entity::getHealth);
		parser.setMemoizedValue(MolangQueries.MAX_HEALTH, entity::getMaxHealth);
		parser.setMemoizedValue("query.is_still", () -> {
			Vec3 velocity = entity.getDeltaMovement();
			double horizontalSpeed = Math.sqrt(
					velocity.x * velocity.x +
							velocity.z * velocity.z
			);
			return horizontalSpeed > 0.2f * 0.2f ? 0f : 1f;
		});
		parser.setMemoizedValue(MolangQueries.GROUND_SPEED, () -> {
			Vec3 velocity = entity.getDeltaMovement();
			return Mth.sqrt((float) ((velocity.x * velocity.x) + (velocity.z * velocity.z)));
		});
		parser.setMemoizedValue(MolangQueries.YAW_SPEED, () -> entity.getYRot() - entity.yRotO);

	}

	@Override
	public AnimationProcessor<AnimatedPose> getAnimationProcessor() {
		return super.getAnimationProcessor();
	}

	public ResourceLocation buildFormattedAnimationPath() {
		return GreenResurgence.asRessource("animations/player_emotes.animation.json");
	}

	@Override
	public ResourceLocation getModelResource(AnimatedPose animatable) {
		return null;
	}

	@Override
	public ResourceLocation getTextureResource(AnimatedPose animatable) {
		return null;
	}

	@Override
	public ResourceLocation getAnimationResource(AnimatedPose animatable) {
		return animationsPath;
	}
}
