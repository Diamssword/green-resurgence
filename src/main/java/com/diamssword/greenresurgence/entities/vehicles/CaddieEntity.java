package com.diamssword.greenresurgence.entities.vehicles;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.character.PosesManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerListener;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.util.GeckoLibUtil;

public class CaddieEntity extends MultiPassengerVehicle implements GeoEntity, ContainerListener {
	private static final EntityDataAccessor<Boolean> CHEST = SynchedEntityData.defineId(CaddieEntity.class, EntityDataSerializers.BOOLEAN);
	private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
	private NonNullList<ItemStack> inventory = NonNullList.withSize(5 * 4, ItemStack.EMPTY);
	private int timeUntilMyRegen;
	private int ticksUnderwater;
	private double lastHeight;
	private double downhillSpeedBonus = 0.0;

	public CaddieEntity(EntityType<? extends CaddieEntity> type, Level level) {
		super(type, level);
		//this.ignoreCameraFrustum = true;
	}

	@Override
	public IGridContainer getInventoryGrid(String name) {
		return new GridContainer(name, this, 5, 4);
	}

	public CaddieEntity(EntityType<? extends CaddieEntity> type, Level level, double x, double y, double z) {
		this(type, level);
		this.setPos(x, y, z);
		this.xo = x;
		this.yo = y;
		this.zo = z;
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(CHEST, false);

	}

	@Override
	protected Vec3 getPassengerOffset(int passengerIndex) {
		return passengerIndex == 0 ? new Vec3(-1.1f, 0.4f, 0) : new Vec3(0, 0.4f, 0);
	}


	@Override
	public boolean isPushable() {
		return true;
	}

	public boolean hasChest() {
		return this.entityData.get(CHEST);
	}

	public void setHasChest(boolean hasChest) {
		this.entityData.set(CHEST, hasChest);
		if(hasChest) {
			var p = passengers.get(1);
			if(p != null)
				p.removeVehicle();
		}
	}

	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		if(!this.level().isClientSide) {
			if(this.hasControllingPassenger()) {
				var ent = this.getControllingPassenger();
				if(ent instanceof Player pl) {
					var comp = pl.getComponent(Components.PLAYER_DATA);
					comp.addCustomPose(PosesManager.PUSHINGCART);

				}
			}
			if(isUnderWater()) {
				this.ticksUnderwater++;
			} else
				this.ticksUnderwater = 0;
			if(this.ticksUnderwater > 60) {
				ejectPassengers();
			}
		}
		this.timeUntilMyRegen--;
		if(this.timeUntilMyRegen <= 0) {
			this.timeUntilMyRegen = 200;
			this.heal(1);
		}
		this.yBodyRot = this.getYRot();
		this.yHeadRot = this.yBodyRot;
	}

	@Override
	public void handleDamageEvent(DamageSource damageSource) {
		super.handleDamageEvent(damageSource);
		this.timeUntilMyRegen = 200;
	}


	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 8.0)
				.add(Attributes.FLYING_SPEED, 0.1F)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1F)
				.add(Attributes.MOVEMENT_SPEED, 0.1F)
				.add(Attributes.ATTACK_DAMAGE, 0)
				.add(Attributes.FOLLOW_RANGE, 0.0);
	}

	@Override
	public boolean canSpawnSprintParticle() {
		return this.getDeltaMovement().length() > 0.3f && !this.isInWater() && !this.isSpectator() && !this.isCrouching() && !this.isInLava() && this.isAlive();
	}


	@Override
	protected void spawnSprintParticle() {
		BlockPos blockPos = this.getOnPosLegacy();
		BlockState blockState = this.level().getBlockState(blockPos);

		if(blockState.getRenderShape() == RenderShape.INVISIBLE)
			return;

		Vec3 velocity = this.getDeltaMovement();
		float yaw = this.getYRot() * ((float) Math.PI / 180F);
		Vec3 forward = new Vec3(-Mth.sin(yaw), 0, Mth.cos(yaw));
		Vec3 right = new Vec3(forward.z, 0, -forward.x);
		double trailSpacing = 0.45;
		double trailBack = -0.3;

		Vec3 center = this.position()
				.add(forward.scale(trailBack))
				.add(0, 0.1, 0);
		Vec3 leftPos = center.add(right.scale(-trailSpacing));
		Vec3 rightPos = center.add(right.scale(trailSpacing));
		spawnTrailParticle(blockState, leftPos, velocity);
		spawnTrailParticle(blockState, rightPos, velocity);
	}

	private void spawnTrailParticle(BlockState blockState, Vec3 pos, Vec3 velocity) {
		this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), pos.x, pos.y, pos.z, velocity.x * -4.0, 1.5, velocity.z * -4.0);
	}

	@Override
	protected int calculateFallDamage(float fallDistance, float damageMultiplier) {
		if(this.getType().is(EntityTypeTags.FALL_DAMAGE_IMMUNE)) {
			return 0;
		} else {
			MobEffectInstance statusEffectInstance = this.getEffect(MobEffects.JUMP);
			float f = statusEffectInstance == null ? 0.0F : statusEffectInstance.getAmplifier() + 1;
			return Mth.ceil((fallDistance - 10.0F - f) * (damageMultiplier / 5f));
		}
	}

	@Override
	protected void playStepSound(BlockPos pos, BlockState block) {

		SoundType blockSoundGroup = block.getSoundType();
		this.playSound(blockSoundGroup.getHitSound(), blockSoundGroup.getVolume() * 0.1F, blockSoundGroup.getPitch());
	}

	@Override
	protected void tickRidden(Player controllingPlayer, Vec3 movementInput) {
		if(level().isClientSide) {

			float vehicleYaw = getYRot();

			// Maximum amount the player can look away from the vehicle.
			float maxHeadOffset = 75.0f;

			/*
			 * Player's actual yaw is what the camera uses.
			 * Keep it within the allowed range around the vehicle.
			 */
			float playerYaw = controllingPlayer.getYRot();

			float offset = Mth.wrapDegrees(
					playerYaw - vehicleYaw
			);

			if(offset > maxHeadOffset) {
				playerYaw = vehicleYaw + maxHeadOffset;
			} else if(offset < -maxHeadOffset) {
				playerYaw = vehicleYaw - maxHeadOffset;
			}

			controllingPlayer.setYRot(playerYaw);

			// Body is always the vehicle.
			controllingPlayer.yBodyRot = vehicleYaw;
			controllingPlayer.yBodyRotO = vehicleYaw;
			setRot(getYRot(), getXRot());
			this.yBodyRot = this.getYRot();
			this.yHeadRot = this.yBodyRot;
		}
		super.tickRidden(controllingPlayer, movementInput);
	}

	@Override
	public void travel(Vec3 movementInput) {
		if(!this.isAlive() || !this.isVehicle()) {
			super.travel(movementInput);
			return;
		}

		LivingEntity passenger = getControllingPassenger();

		if(passenger == null) {
			super.travel(movementInput);
			return;
		}

		// =========================================================
		// INPUT
		// =========================================================

		float forward = passenger.zza;
		float steering = passenger.xxa;

		Vec3 velocity = getDeltaMovement();

		// =========================================================
		// SPEED SETTINGS
		// =========================================================

		double maxSpeed = 3;
		double maxReverseSpeed = maxSpeed * 0.5;

		// Acceleration from a complete stop.
		// Lower = slower acceleration.
		double baseAcceleration = 0.012;

		// Drag while coasting.
		// Higher = more inertia.
		double coastDrag = 0.885;

		// Drag while actively accelerating.
		// Very small amount of drag prevents infinite acceleration.
		double accelerationDrag = 0.995;

		// =========================================================
		// SLOPE
		// =========================================================

		double height = getY();

		// Positive = going downhill
		// Negative = going uphill
		double slopeChange = lastHeight - height;

		lastHeight = height;

		// How much speed the downhill has built up.
		// Only accumulate when actually descending.
		if(slopeChange > 0.001) {

			downhillSpeedBonus += slopeChange * 0.5;

		} else if(slopeChange < -0.001) {

			// Going uphill gradually loses the downhill bonus.
			downhillSpeedBonus += slopeChange * 0.25;

		} else {

			// Flat ground slowly removes the bonus.
			downhillSpeedBonus *= 0.995;
		}

		// Never negative
		downhillSpeedBonus = Math.max(0.0, downhillSpeedBonus);

		// Maximum possible speed = 10x normal speed
		double downhillMaxSpeed = maxSpeed * 10.0;

		// Current effective maximum speed
		double effectiveMaxSpeed =
				Math.min(
						maxSpeed + downhillSpeedBonus,
						downhillMaxSpeed
				);

		// =========================================================
		// STEERING
		// =========================================================

		if(Math.abs(steering) > 0.01f) {

			double horizontalSpeed = Math.sqrt(
					velocity.x * velocity.x +
							velocity.z * velocity.z
			);

			float turnSpeed = Math.max(
					(float) Math.min(horizontalSpeed * 8.0, 4.0),
					2.0f
			);

			setYRot(getYRot() - steering * turnSpeed);
		}

		// =========================================================
		// FORWARD DIRECTION
		// =========================================================

		Vec3 forwardVector = Vec3.directionFromRotation(0, getYRot())
				.normalize();

		// Current speed in the direction the vehicle is facing.
		double forwardSpeed = velocity.dot(forwardVector);

		// =========================================================
		// FORWARD
		// =========================================================

		if(forward > 0) {

			double acceleration = baseAcceleration;

			// Going downhill gives additional acceleration.
			if(slopeChange > 0.001) {
				acceleration += baseAcceleration * slopeChange * 2.0;
			}

			// Going uphill reduces acceleration.
			if(slopeChange < -0.001) {
				acceleration += baseAcceleration * slopeChange * 2.0;
			}

			acceleration = Math.max(acceleration, 0.001);

			// Slow down acceleration as we approach the current speed limit.
			double speedRatio = Math.max(
					0.0,
					Math.min(forwardSpeed / effectiveMaxSpeed, 1.0)
			);

			double speedFactor = 1.0 - speedRatio;

			acceleration *= speedFactor;

			if(forwardSpeed < effectiveMaxSpeed) {
				velocity = velocity.add(
						forwardVector.scale(acceleration)
				);
			}
		}

		// =========================================================
		// REVERSE
		// =========================================================

		if(forward < 0) {

			Vec3 backwardVector = forwardVector.scale(-1);

			double reverseSpeed = -forwardSpeed;

			/*
			 * Reverse acceleration is half of forward acceleration.
			 */
			double reverseAcceleration = baseAcceleration * 0.5;

			double reverseSpeedRatio = Math.max(
					0.0,
					Math.min(reverseSpeed / maxReverseSpeed, 1.0)
			);

			double reverseSpeedFactor = 1.0 - reverseSpeedRatio;

			reverseAcceleration *= reverseSpeedFactor;

			if(reverseSpeed < maxReverseSpeed) {
				velocity = velocity.add(
						backwardVector.scale(reverseAcceleration)
				);
			}
		}

		// =========================================================
		// DRAG
		// =========================================================

		double drag;

		if(Math.abs(forward) < 0.01f) {
			// No throttle -> stronger deceleration.
			drag = coastDrag;
		} else {
			// Throttle -> weaker drag.
			drag = accelerationDrag;
		}

		velocity = new Vec3(
				velocity.x * drag,
				velocity.y,
				velocity.z * drag
		);

		// =========================================================
		// HARD SPEED LIMIT
		// =========================================================

		/*
		 * Only enforce the normal limit when going uphill/flat.
		 *
		 * Downhill:
		 * the vehicle is allowed to exceed maxSpeed.
		 */
		double horizontalSpeed = Math.sqrt(
				velocity.x * velocity.x +
						velocity.z * velocity.z
		);

		if(horizontalSpeed > effectiveMaxSpeed) {

			double scale = effectiveMaxSpeed / horizontalSpeed;

			velocity = new Vec3(
					velocity.x * scale,
					velocity.y,
					velocity.z * scale
			);
		}
		/*
		 * Reverse speed limit.
		 */
		if(forward < 0 && -forwardSpeed > maxReverseSpeed) {

			double scale = maxReverseSpeed / (-forwardSpeed);

			velocity = new Vec3(
					velocity.x * scale,
					velocity.y,
					velocity.z * scale
			);
		}

		// =========================================================
		// GRAVITY
		// =========================================================
		if(!isNoGravity() && !onGround()) {

			velocity = velocity.add(
					0.0,
					-0.1,
					0.0
			);
		}

		// Prevent tiny downward velocity from accumulating
		// while standing on the ground.
		if(onGround() && velocity.y < 0) {

			velocity = new Vec3(
					velocity.x,
					0,
					velocity.z
			);
		}

		// =========================================================
		// MOVE
		// =========================================================

		setDeltaMovement(velocity);

		move(MoverType.SELF, velocity);
	}

	@Override
	public int getPassengerIndexForInteraction(Player player, double zPos) {
		if(hasChest())
			return 0;
		var i = zPos < -0.3f ? 0 : 1;
		if(hasPassenger(i))
			return i == 0 ? 1 : 0;
		return i;
	}

	@Override
	protected void positionRider(Entity passenger, MoveFunction positionUpdater) {
		float deltaYaw = Mth.wrapDegrees(this.getYRot() - this.yRotO);
		super.positionRider(passenger, positionUpdater);
		if(getIndexOfPassenger(passenger).orElse(1) != 0) {
			passenger.setYRot(passenger.getYRot() + deltaYaw);
			passenger.setYHeadRot(passenger.getYHeadRot() + deltaYaw);
			passenger.setYBodyRot(this.getYRot());
		}

	}

	@Override
	public int getMaxPassengers() {
		return hasChest() ? 1 : 2;
	}

	@Override
	public boolean isControlledByLocalInstance() {
		return super.isControlledByLocalInstance();
	}

	public boolean isMoving() {
		if(!this.hasControllingPassenger()) return false;
		Vec3 delta = this.position().subtract(this.xo, this.yo, this.zo);
		return delta.horizontalDistance() > 0.05f;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, "controller", 2, state -> {
			if(this.isMoving()) {
				return state.setAndContinue(DefaultAnimations.DRIVE);
			} else {
				return state.setAndContinue(DefaultAnimations.IDLE);
			}
			// Handle the sound keyframe that is part of our animation json
		}));
	}

	public Item asItem() {
		return MItems.CADDIE;
	}


	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.geoCache;
	}


	@Override
	public void writeStackData(CompoundTag nbt) {
		super.writeStackData(nbt);

	}

	@Override
	public void readStackData(CompoundTag nbt) {
		super.readStackData(nbt);
	}

	@Override
	public void containerChanged(Container sender) {

	}


	@Override
	public void setChanged() {

	}

	@Override
	public NonNullList<ItemStack> getInventory() {
		return this.inventory;
	}

	@Override
	public void resetInventory() {
		this.inventory = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
	}

	@Override
	public boolean canBeDyed() {
		return false;
	}

	@Override
	public boolean canHaveChest() {
		return true;
	}

	@Override
	public int getColor() {
		return 0;
	}

	@Override
	public void setColor(int color) {

	}

}
