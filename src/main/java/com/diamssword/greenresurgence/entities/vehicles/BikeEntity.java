package com.diamssword.greenresurgence.entities.vehicles;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.MSounds;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.entities.ILightAndSoundMount;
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
import net.minecraft.sounds.SoundEvent;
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
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.constant.DefaultAnimations;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.util.GeckoLibUtil;

public class BikeEntity extends MultiPassengerVehicle implements GeoEntity, ContainerListener, ILightAndSoundMount {
	private static final EntityDataAccessor<Boolean> CHEST = SynchedEntityData.defineId(BikeEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Boolean> LIGHT = SynchedEntityData.defineId(BikeEntity.class, EntityDataSerializers.BOOLEAN);
	private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(BikeEntity.class, EntityDataSerializers.INT);
	private final AnimatableInstanceCache geoCache = GeckoLibUtil.createInstanceCache(this);
	private NonNullList<ItemStack> inventory = NonNullList.withSize(4 * 3, ItemStack.EMPTY);
	private int timeUntilMyRegen;
	private int lastSoundTick;

	public BikeEntity(EntityType<? extends BikeEntity> type, Level level) {
		super(type, level);
		//this.ignoreCameraFrustum = true;
	}

	public BikeEntity(EntityType<? extends BikeEntity> type, Level level, double x, double y, double z) {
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
		this.entityData.define(LIGHT, false);
		this.entityData.define(COLOR, 0);

	}

	public boolean hasChest() {
		return this.entityData.get(CHEST);
	}

	@Override
	public IGridContainer getInventoryGrid(String name) {
		return new GridContainer(name, this, 4, 3);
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
	public int getColor() {
		return this.entityData.get(COLOR);
	}

	@Override
	public void setColor(int color) {
		this.entityData.set(COLOR, Math.max(0, Math.min(15, color)));
	}


	@Override
	protected void customServerAiStep() {
		super.customServerAiStep();
		if(!this.level().isClientSide) {
			if(this.hasControllingPassenger()) {
				var ent = this.getControllingPassenger();
				if(ent instanceof Player pl) {
					var comp = pl.getComponent(Components.PLAYER_DATA);
					comp.addCustomPose(PosesManager.RIDING_BIKE);
				}
			}
		}
		this.timeUntilMyRegen--;
		if(this.timeUntilMyRegen <= 0) {
			this.timeUntilMyRegen = 200;
			this.heal(1);
		}
	}

	@Override
	public void handleDamageEvent(DamageSource damageSource) {
		super.handleDamageEvent(damageSource);
		this.timeUntilMyRegen = 200;
	}

	@Override
	protected void tickRidden(Player controllingPlayer, Vec3 movementInput) {
		super.tickRidden(controllingPlayer, movementInput);
		if(this.level().isClientSide) {
			float turnSpeed = 4f; // higher = faster turning
			float newYaw = Mth.rotLerp(0.1f * turnSpeed, this.getYRot(), controllingPlayer.getYRot());
			setYRot(newYaw);

			setRot(getYRot(), getXRot());

			this.yBodyRot = this.getYRot();
			this.yHeadRot = this.yBodyRot;

		}
	}

	public static AttributeSupplier.Builder createAttributes() {
		return Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 6.0)
				.add(Attributes.FLYING_SPEED, 0.1F)
				.add(Attributes.KNOCKBACK_RESISTANCE, 1F)
				.add(Attributes.MOVEMENT_SPEED, 0.1F)
				.add(Attributes.ATTACK_DAMAGE, 0)
				.add(Attributes.FOLLOW_RANGE, 0.0);
	}

	@Override
	public boolean canSpawnSprintParticle() {
		return this.getDeltaMovement().length() > 0.2f && !this.isInWater() && !this.isSpectator() && !this.isCrouching() && !this.isInLava() && this.isAlive();
	}

	@Override
	public double getPassengersRidingOffset() {
		return 0.75;
	}

	@Override
	protected void spawnSprintParticle() {
		BlockPos blockPos = this.getOnPosLegacy();
		BlockState blockState = this.level().getBlockState(blockPos);
		if(blockState.getRenderShape() != RenderShape.INVISIBLE) {
			Vec3 vec3d = this.getDeltaMovement();
			BlockPos blockPos2 = this.blockPosition();
			double d = this.getX() + (this.random.nextDouble() - 0.5) * 0.2;
			double e = this.getZ() + (this.random.nextDouble() - 0.5) * 0.2;
			if(blockPos2.getX() != blockPos.getX()) {
				d = Mth.clamp(d, (double) blockPos.getX(), blockPos.getX() + 1.0);
			}

			if(blockPos2.getZ() != blockPos.getZ()) {
				e = Mth.clamp(e, (double) blockPos.getZ(), blockPos.getZ() + 1.0);
			}

			this.level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, blockState), d, this.getY() + 0.1, e, vec3d.x * -4.0, 1.5, vec3d.z * -4.0);
		}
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
		if(this.lastSoundTick >= 5)
			this.playSound(MSounds.BIKE_DRIVING, 0.1f, 1);
		this.lastSoundTick++;
		if(this.lastSoundTick > 5)
			this.lastSoundTick = 0;
		SoundType blockSoundGroup = block.getSoundType();
		this.playSound(blockSoundGroup.getHitSound(), blockSoundGroup.getVolume() * 0.1F, blockSoundGroup.getPitch());
	}

	// Apply player-controlled movement
	@Override
	public void travel(Vec3 pos) {
		if(this.isAlive()) {
			if(this.isVehicle()) {
				LivingEntity passenger = getControllingPassenger();
				if(passenger != null) {
					float x = passenger.xxa * 0.25F;
					float z = passenger.zza;

					if(z <= 0)
						z *= 0.25f;
					this.setSpeed(0.3f);

					super.travel(new Vec3(x, pos.y, z));

				} else
					super.travel(pos);
			} else
				super.travel(pos);
		}
	}

	@Override
	protected void positionRider(Entity passenger, MoveFunction positionUpdater) {
		float deltaYaw = Mth.wrapDegrees(this.getYRot() - this.yRotO);
		super.positionRider(passenger, positionUpdater);
		if(passenger.level().isClientSide && getIndexOfPassenger(passenger).orElse(0) == 1 && passenger instanceof Player ps) {
			float vehicleYaw = getYRot();

			// Maximum amount the player can look away from the vehicle.
			float maxHeadOffset = 75.0f;

			float playerYaw = passenger.getYRot();

			float offset = Mth.wrapDegrees(
					playerYaw - vehicleYaw
			);

			if(offset > maxHeadOffset) {
				playerYaw = vehicleYaw + maxHeadOffset;
			} else if(offset < -maxHeadOffset) {
				playerYaw = vehicleYaw - maxHeadOffset;
			}
			ps.setYRot(playerYaw);
			// Body is always the vehicle.
			ps.yBodyRot = vehicleYaw;
			ps.yBodyRotO = vehicleYaw;
		}

	}

	@Override
	protected Vec3 getPassengerOffset(int passengerIndex) {

		return passengerIndex == 0 ? new Vec3(0, 0.75, 0) : new Vec3(-0.65, 0.75, 0);
	}

	@Override
	public int getPassengerIndexForInteraction(Player player, double zHitPos) {
		if(hasChest())
			return 0;
		if(hasControllingPassenger())
			return 1;
		return 0;
	}

	@Override
	public int getMaxPassengers() {
		return hasChest() ? 1 : 2;
	}

	@Override
	public boolean isControlledByLocalInstance() {
		return super.isControlledByLocalInstance();
	}

	public float bikeRodDir() {
		if(!this.hasControllingPassenger()) return 0;
		if(this.yRotO == this.getYRot())
			return 0;
		return this.yRotO - this.getYRot();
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
		}));
	}

	public Item asItem() {
		return MItems.BIKE;
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.geoCache;
	}


	@Override
	public void writeStackData(CompoundTag nbt) {
		super.writeStackData(nbt);
		nbt.putBoolean("Light", this.isLightOn(this, null));

	}

	@Override
	public void readStackData(CompoundTag nbt) {
		super.readStackData(nbt);
		this.setHasLight(nbt.getBoolean("Light"));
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
		return true;
	}

	@Override
	public boolean canHaveChest() {
		return true;
	}


	@Override
	public boolean isLightOn(@org.jetbrains.annotations.Nullable Entity owner, @org.jetbrains.annotations.Nullable ItemStack stack) {
		return this.entityData.get(LIGHT);
	}

	public void setHasLight(boolean light) {
		this.entityData.set(LIGHT, light);
	}

	@Override
	public SoundEvent getKlaxonSound() {
		return MSounds.BIKE_BELL;
	}

	@Override
	public Vec2 lightOffset() {
		return new Vec2(1, 0.4f);
	}
}
