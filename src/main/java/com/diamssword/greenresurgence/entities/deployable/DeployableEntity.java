package com.diamssword.greenresurgence.entities.deployable;

import com.diamssword.greenresurgence.MEntities;
import com.diamssword.greenresurgence.systems.deployable.AbstractDeployableInstance;
import com.diamssword.greenresurgence.systems.deployable.DeployableRegistry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class DeployableEntity extends Entity {
	@Nullable
	private AbstractDeployableInstance deployable;
	private static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(DeployableEntity.class, EntityDataSerializers.ITEM_STACK);
	private static final EntityDataAccessor<String> DEPLOYABLE = SynchedEntityData.defineId(DeployableEntity.class, EntityDataSerializers.STRING);

	public DeployableEntity(EntityType<?> type, Level world) {
		super(type, world);
	}

	public DeployableEntity(String deployableID, ItemStack placer, Level world, Vec3 pos) {
		super(MEntities.DEPLOYABLE, world);
		this.setStack(placer);
		this.setDeployable(deployableID);
		this.setPos(pos);
	}

	@Override
	public boolean isPickable() {
		return true;
	}

	@Override
	protected AABB makeBoundingBox() {
		if(deployable != null) {
			var box = deployable.getMainBox();

			return box.move(this.position());

		}
		return super.makeBoundingBox();
	}

	public EntityDimensions getDimensions(Pose pose) {
		if(deployable != null) {
			var box = deployable.getMainBox();
			return EntityDimensions.fixed((float) box.getXsize(), (float) box.getYsize());

		}
		return super.getDimensions(pose);
	}

	@Override
	protected void defineSynchedData() {
		this.getEntityData().define(STACK, ItemStack.EMPTY);
		this.getEntityData().define(DEPLOYABLE, "");
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
		CompoundTag nbtCompound = nbt.getCompound("Item");
		this.setStack(ItemStack.of(nbtCompound));
		this.setDeployable(nbt.getString("Deployable"));
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
		if(!this.getStack().isEmpty())
			nbt.put("Item", this.getStack().save(new CompoundTag()));
		if(this.getDeployableId() != null) {
			nbt.putString("Deployable", this.getDeployableId());
		}
	}

	@Override
	public void setYRot(float yaw) {
		super.setYRot(yaw);
		this.setBoundingBox(makeBoundingBox());
	}

	@Override
	public boolean canBeCollidedWith() {
		if(deployable != null)
			return deployable.isCollidable();
		return super.canBeCollidedWith();
	}


	public ItemStack getStack() {
		return this.getEntityData().get(STACK);
	}

	/**
	 * Sets the item stack contained in this item entity to {@code stack}.
	 */
	public void setStack(ItemStack stack) {
		this.getEntityData().set(STACK, stack);
	}

	public String getDeployableId() {
		return this.getEntityData().get(DEPLOYABLE);
	}

	/**
	 * Sets the item stack contained in this item entity to {@code stack}.
	 */
	public void setDeployable(String id) {
		this.getEntityData().set(DEPLOYABLE, id);
		this.deployable = DeployableRegistry.instantiate(getDeployableId(), getStack()).orElse(null);
		if(deployable != null)
			deployable.setEntity(this);
	}

	public @Nullable AbstractDeployableInstance getDeployable() {
		return deployable;
	}

	@Override
	public void tick() {
		if(!level().isClientSide) {
			if(deployable == null)
				this.discard();
		}
	}

	@Override
	public boolean skipAttackInteraction(Entity attacker) {
		if(attacker instanceof Player pl) {
			if(pl.isShiftKeyDown())
				this.discard();
		}

		return false;
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		this.deployable = DeployableRegistry.instantiate(getDeployableId(), getStack()).orElse(null);
		if(deployable != null)
			deployable.setEntity(this);
		refreshDimensions();
		this.setBoundingBox(makeBoundingBox());
	}
}
