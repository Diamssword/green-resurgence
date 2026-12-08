package com.diamssword.greenresurgence.entities.vehicles;

import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.OptionalInt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public abstract class MultiPassengerVehicle extends VehicleWithInventory {
	private static final EntityDataAccessor<CompoundTag> CONTROLLER_POS = SynchedEntityData.defineId(MultiPassengerVehicle.class, EntityDataSerializers.COMPOUND_TAG);
	protected final Map<Integer, LivingEntity> passengers = new HashMap<>();

	protected MultiPassengerVehicle(EntityType<? extends Animal> entityType, Level world) {
		super(entityType, world);
	}

	@Override
	protected void defineSynchedData() {
		super.defineSynchedData();
		this.entityData.define(CONTROLLER_POS, new CompoundTag());
	}

	public void syncPassengers() {
		var t1 = new CompoundTag();
		passengers.forEach((k, v) -> {
			t1.putUUID(k + "", v.getUUID());
		});
		this.entityData.set(CONTROLLER_POS, t1);
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		if(CONTROLLER_POS.equals(data)) {
			var tag = this.entityData.get(CONTROLLER_POS);
			passengers.clear();
			for(String key : tag.getAllKeys()) {
				try {
					var p = Integer.parseInt(key);
					for(Entity entity : getPassengers()) {
						if(entity instanceof LivingEntity lv && entity.getUUID().equals(tag.getUUID(key))) {
							passengers.put(p, lv);
							break;
						}
					}
				} catch(Exception e) {}
			}

		}
	}

	/**
	 * determine offset from the center of the vehicle for the passenger at i position,+X is front of the vehicle.
	 *
	 * @param passengerIndex
	 * @return
	 */
	protected abstract Vec3 getPassengerOffset(int passengerIndex);

	@Override
	public double getPassengersRidingOffset() {
		return getPassengerOffset(0).y;
	}

	public OptionalInt getIndexOfPassenger(Entity entity) {
		for(Integer i : passengers.keySet()) {
			if(passengers.get(i) == entity)
				return OptionalInt.of(i);
		}
		return OptionalInt.empty();
	}


	@Override
	public void stopRiding() {
		super.stopRiding();
	}

	@Override
	protected void removePassenger(Entity passenger) {
		super.removePassenger(passenger);
		var p = getIndexOfPassenger(passenger);
		p.ifPresent(passengers::remove);
		if(!passenger.level().isClientSide)
			syncPassengers();
	}

	@Override
	public @Nullable LivingEntity getControllingPassenger() {
		return passengers.get(0);
	}

	@Override
	protected void addPassenger(Entity passenger) {
		super.addPassenger(passenger);
		if(passenger instanceof LivingEntity p) {
			passengers.putIfAbsent(0, p);
			if(!passenger.level().isClientSide)
				syncPassengers();
		}

	}

	public boolean hasPassenger(int index) {
		var p = passengers.get(index);
		return p != null;
	}

	/**
	 * will eject current passenger at the same index
	 */
	protected void setPassengerIndex(LivingEntity passenger, int index) {
		//	super.addPassenger(passenger);
		getIndexOfPassenger(passenger).ifPresent(passengers::remove);
		var old = passengers.get(index);

		if(old != null && old != passenger)
			old.removeVehicle();
		passengers.put(index, passenger);
		if(!passenger.level().isClientSide)
			syncPassengers();


	}

	/**
	 * @param player  the player interacting with the vehicle
	 * @param zHitPos the hit position already rotated to match vehicle front or back,negative if behind center
	 * @return the seat index to put the player on based on interaction hit.
	 */
	public abstract int getPassengerIndexForInteraction(Player player, double zHitPos);

	abstract public int getMaxPassengers();

	@Override
	protected boolean canAddPassenger(Entity passenger) {
		return this.getPassengers().size() < this.getMaxPassengers();
	}

	@Override
	protected void positionRider(Entity passenger, Entity.MoveFunction positionUpdater) {
		if(this.hasPassenger(passenger)) {
			int i = this.getIndexOfPassenger(passenger).orElse(-1);
			Vec3 vec3d = this.getPassengerOffset(i).yRot(-this.getYRot() * (float) (Math.PI / 180.0) - (float) (Math.PI / 2));
			positionUpdater.accept(passenger, this.getX() + vec3d.x, this.getY() + vec3d.y + passenger.getMyRidingOffset(), this.getZ() + vec3d.z);
			//passenger.setYaw(passenger.getYaw() + this.yawVelocity);
			//passenger.setHeadYaw(passenger.getHeadYaw() + this.yawVelocity);
			//	this.copyEntityData(passenger);

		}
	}


	@Override
	public InteractionResult interactAt(Player player, Vec3 hitPos, InteractionHand hand) {
		var res = interactWithItem(player, player.getItemInHand(hand), hand);
		if(res != InteractionResult.PASS)
			return res;
		if(!this.level().isClientSide) {
			float entityYaw = (float) Math.toRadians(-this.getYRot());

			double localZ = hitPos.x * Math.sin(entityYaw) + hitPos.z * Math.cos(entityYaw);
			int index = getPassengerIndexForInteraction(player, localZ);
			if(player.isSecondaryUseActive() && hasChest()) {
				player.openMenu(this);
				this.gameEvent(GameEvent.CONTAINER_OPEN, player);
				player.swing(hand);
				return !player.level().isClientSide ? InteractionResult.CONSUME : InteractionResult.SUCCESS;
			} else if(!hasPassenger(index)) {
				if(player.startRiding(this)) {
					setPassengerIndex(player, index);
				}
			}
			return InteractionResult.PASS;
		} else {
			return InteractionResult.SUCCESS;
		}

	}

}
