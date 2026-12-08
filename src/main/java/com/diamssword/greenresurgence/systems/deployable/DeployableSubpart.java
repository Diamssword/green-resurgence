package com.diamssword.greenresurgence.systems.deployable;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DeployableSubpart {
	private AABB box;
	private Vec3 pos;
	private String interactName;
	public final AbstractDeployableInstance controller;

	public DeployableSubpart(AbstractDeployableInstance controller, AABB box, Vec3 pos) {
		this.controller = controller;
		this.pos = pos;
		this.box = box;
	}

	public DeployableSubpart setInteractible(String interactName) {
		this.interactName = interactName;
		return this;
	}

	public Vec3 getWorldPos() {
		return controller.getPosition().add(pos.yRot((float) Math.toRadians(-controller.getRotation()))
		);
	}

	public boolean onPlayerInteract(Player user, InteractionHand hand) {
		if(interactName != null)
			return controller.onPlayerInteractSubpart(interactName, user, hand);
		return false;
	}

	public AABB getOrientedAndOffsetedBox() {
		return getOrientedBox().move(pos);
	}

	public AABB getOrientedBox() {
		return switch(controller.getDirection()) {
			case SOUTH -> box;

			case NORTH -> new AABB(
					-box.maxX, box.minY, -box.maxZ,
					-box.minX, box.maxY, -box.minZ
			);

			case EAST -> new AABB(
					-box.maxZ, box.minY, box.minX,
					-box.minZ, box.maxY, box.maxX
			);

			case WEST -> new AABB(
					box.minZ, box.minY, -box.maxX,
					box.maxZ, box.maxY, -box.minX
			);

			default -> throw new IllegalArgumentException(
					"Direction must be horizontal"
			);
		};
	}
}
