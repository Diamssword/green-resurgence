package com.diamssword.greenresurgence.entities;

import com.diamssword.greenresurgence.MEntities;
import com.diamssword.greenresurgence.systems.equipement.IEquipementItem;
import com.diamssword.greenresurgence.systems.equipement.utils.DamageHandling;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class ThrownWeaponEntity extends AbstractArrow {
	private static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(ThrownWeaponEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<Byte> LOYALTY = SynchedEntityData.defineId(ThrownWeaponEntity.class, EntityDataSerializers.BYTE);
	private boolean dealtDamage;

	public ThrownWeaponEntity(EntityType<? extends ThrownWeaponEntity> entityType, Level world) {
		super(entityType, world);
	}

	public ThrownWeaponEntity(Level world, LivingEntity owner, ItemStack stack, int loyalty) {
		super(MEntities.THROWN_WEAPON, owner, world);
		this.entityData.set(STACK, stack.copy());
		this.entityData.set(LOYALTY, (byte) Math.max(0, Math.min(loyalty, 10)));
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(LOYALTY, (byte) 0);
		this.entityData.define(STACK, new ItemStack(Items.STONE));
	}

	@Override
	public void tick() {
		if(this.inGroundTime > 4) {
			this.dealtDamage = true;
		}

		Entity entity = this.getOwner();
		int i = this.entityData.get(LOYALTY);
		if(i > 0 && (this.dealtDamage || this.isNoPhysics()) && entity != null) {
			if(!this.isOwnerAlive()) {
				if(!this.level().isClientSide && this.pickup == AbstractArrow.Pickup.ALLOWED) {
					this.spawnAtLocation(this.getPickupItem(), 0.1F);
				}

				this.discard();
			} else {
				this.setNoPhysics(true);
				Vec3 vec3d = entity.getEyePosition().subtract(this.position());
				this.setPosRaw(this.getX(), this.getY() + vec3d.y * 0.015 * i, this.getZ());
				if(this.level().isClientSide) {
					this.yOld = this.getY();
				}

				double d = 0.05 * i;
				this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(vec3d.normalize().scale(d)));

			}
		}

		super.tick();
	}

	private boolean isOwnerAlive() {
		Entity entity = this.getOwner();
		return entity == null || !entity.isAlive() ? false : !(entity instanceof ServerPlayer) || !entity.isSpectator();
	}

	@Override
	public ItemStack getPickupItem() {
		return this.entityData.get(STACK).copy();
	}


	@Nullable
	@Override
	protected EntityHitResult findHitEntity(Vec3 currentPosition, Vec3 nextPosition) {
		return this.dealtDamage ? null : super.findHitEntity(currentPosition, nextPosition);
	}

	@Override
	protected void onHitEntity(EntityHitResult entityHitResult) {
		Entity entity = entityHitResult.getEntity();
		var stack = getPickupItem();
		Entity entity2 = this.getOwner();
		if(stack.getItem() instanceof IEquipementItem eq && entity2 instanceof LivingEntity le) {
			DamageHandling.distantAttackWithTool(this, le, entity, this.getPickupItem(), eq, this::discard);
			this.entityData.set(STACK, stack);
			this.dealtDamage = true;
		} else {


			float f = 8.0F;
			if(entity instanceof LivingEntity livingEntity) {
				f += EnchantmentHelper.getDamageBonus(this.getPickupItem(), livingEntity.getMobType());
			}

			DamageSource damageSource = this.damageSources().trident(this, (Entity) (entity2 == null ? this : entity2));
			this.dealtDamage = true;
			if(entity.hurt(damageSource, f)) {
				if(entity.getType() == EntityType.ENDERMAN) {
					return;
				}

				if(entity instanceof LivingEntity livingEntity2) {
					if(entity2 instanceof LivingEntity) {
						EnchantmentHelper.doPostHurtEffects(livingEntity2, entity2);
						EnchantmentHelper.doPostDamageEffects((LivingEntity) entity2, livingEntity2);
					}
					this.doPostHurtEffects(livingEntity2);
				}
			}
		}
		SoundEvent soundEvent = SoundEvents.TRIDENT_HIT;
		this.setDeltaMovement(this.getDeltaMovement().multiply(-0.01, -0.1, -0.01));
		this.playSound(soundEvent, 1.0f, 1.0F);
	}

	@Override
	protected boolean tryPickup(Player player) {
		return super.tryPickup(player) || this.isNoPhysics() && this.ownedBy(player) && player.getInventory().add(this.getPickupItem());
	}

	@Override
	protected SoundEvent getDefaultHitGroundSoundEvent() {
		return SoundEvents.TRIDENT_HIT_GROUND;
	}

	@Override
	public void playerTouch(Player player) {
		if(this.ownedBy(player) || this.getOwner() == null) {
			super.playerTouch(player);
		}
	}

	@Override
	public void readAdditionalSaveData(CompoundTag nbt) {
		super.readAdditionalSaveData(nbt);
		if(nbt.contains("Weapon", Tag.TAG_COMPOUND)) {
			this.entityData.set(STACK, ItemStack.of(nbt.getCompound("Weapon")));
			;
		}

		this.dealtDamage = nbt.getBoolean("DealtDamage");
		this.entityData.set(LOYALTY, nbt.getByte("loyalty"));
	}

	@Override
	public void addAdditionalSaveData(CompoundTag nbt) {
		super.addAdditionalSaveData(nbt);
		nbt.put("Weapon", entityData.get(STACK).save(new CompoundTag()));
		nbt.putBoolean("DealtDamage", this.dealtDamage);
		nbt.putByte("loyalty", entityData.get(LOYALTY));
	}

	@Override
	public void tickDespawn() {
		int i = this.entityData.get(LOYALTY);
		if(this.pickup != AbstractArrow.Pickup.ALLOWED || i <= 0) {
			super.tickDespawn();
		}
	}

	@Override
	protected float getWaterInertia() {
		return 0.99F;
	}

	@Override
	public boolean shouldRender(double cameraX, double cameraY, double cameraZ) {
		return true;
	}
}
