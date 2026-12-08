package com.diamssword.greenresurgence.systems.deployable;

import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class AbstractDeployableInstance {
	private Entity entity;
	public final String id;

	public AbstractDeployableInstance(String id) {
		this.id = id;
	}

	public void setEntity(Entity entity) {
		this.entity = entity;
	}

	public boolean isReady() {
		return entity != null && entity.isAlive();
	}

	public Vec3 getPosition() {
		return getEntity().position();
	}

	public float getRotation() {
		return getEntity().getYRot();
	}

	public Entity getEntity() {
		return entity;
	}

	public Level getWorld() {
		return getEntity().level();
	}

	public boolean onPlayerInteractSubpart(String partName, Player user, InteractionHand hand) {
		return false;
	}

	public Direction getDirection() {
		return Direction.fromYRot(getRotation());
	}

	public abstract AABB getMainBox();

	public abstract boolean isSinglePart();

	public abstract boolean isCollidable();
}
