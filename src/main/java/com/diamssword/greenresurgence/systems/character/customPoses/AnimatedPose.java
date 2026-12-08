package com.diamssword.greenresurgence.systems.character.customPoses;

import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.PosesPackets;
import com.diamssword.greenresurgence.systems.character.PosesManager;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class AnimatedPose implements IPlayerCustomPose, GeoAnimatable {
	private final RawAnimation anim;
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private final PoseType type;
	public final String animation;
	private final int maxTick;
	public final Player player;
	private int tick;

	public AnimatedPose(Player player, PoseType type, String animation) {
		this(player, type, animation, 1000);
	}

	public AnimatedPose(Player player, PoseType type, String animation, int maxTickDuration) {
		this.type = type;
		this.animation = animation;
		this.maxTick = maxTickDuration;
		this.player = player;
		this.anim = RawAnimation.begin().thenPlay(animation);
	}

	@Override
	public boolean canBeStoppedByClient() {
		return true;
	}

	@Override
	public void tick() {
		if(maxTick > -1)
			this.tick++;
		if(player.level().isClientSide) {
			var cont = this.cache.getManagerForId(player.getId()).getAnimationControllers().get("base_controller");
			if(cont != null && cont.hasAnimationFinished()) {
				Channels.MAIN.clientHandle().send(new PosesPackets.EmoteRequest(animation, true));
			} else
				addExtraEffects();
		}
	}

	private void addExtraEffects() {
		if(this.animation.equals(PosesManager.CRY_EMOTE)) {
			if(tick > 10 && tick % 10 == 0) {
				Vec3 eyePos = player.getEyePosition();
				Vec3 center = eyePos.add(getRotationVector(player.getXRot(), player.yBodyRot).scale(0.25f));
				Vec3 right = new Vec3(
						Math.cos(Math.toRadians(player.yBodyRot)),
						0,
						Math.sin(Math.toRadians(player.yBodyRot))
				);

				double offset = 0.1;

				Vec3 leftTear = center.subtract(right.scale(offset));
				Vec3 rightTear = center.add(right.scale(offset));
				player.level().addParticle(ParticleTypes.FALLING_WATER, leftTear.x, leftTear.y, leftTear.z, 0, 0, 0);
				player.level().addParticle(ParticleTypes.FALLING_WATER, rightTear.x, rightTear.y, rightTear.z, 0, 0, 0);
			}


		}
	}

	protected final Vec3 getRotationVector(float pitch, float yaw) {
		float f = pitch * ((float) Math.PI / 180);
		float g = -yaw * ((float) Math.PI / 180);
		float h = Mth.cos(g);
		float i = Mth.sin(g);
		float j = Mth.cos(f);
		float k = Mth.sin(f);
		return new Vec3(i * j, -k, h * j);
	}

	public String getAnimation() {
		return animation;
	}

	@Override
	public boolean shouldExitPose() {
		return maxTick != -1 && tick > maxTick;
	}

	@Override
	public PoseType getPoseType() {
		return type;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		var cont = new AnimationController<>(this, 1, state -> state.setAndContinue(anim));
		controllers.add(cont);
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}

	@Override
	public double getTick(Object object) {
		return player.tickCount;
	}
}
