package com.diamssword.greenresurgence.entities.deployable;

import com.diamssword.greenresurgence.MEntities;
import com.diamssword.greenresurgence.systems.deployable.DeployableSubpart;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class DeployableSubEntity extends Entity {
	@Nullable
	public final DeployableSubpart part;

	public DeployableSubEntity(EntityType<?> type, Level world) {
		super(type, world);
		this.part = null;
	}

	public DeployableSubEntity(DeployableSubpart part) {
		super(MEntities.DEPLOYABLE_SUB_BOX, part.controller.getWorld());
		this.part = part;
		var p = part.getWorldPos();
		this.setPosRaw(p.x, p.y, p.z);
		this.setBoundingBox(part.getOrientedBox());
	}

	@Override
	protected void defineSynchedData() {

	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {

	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {

	}
}
