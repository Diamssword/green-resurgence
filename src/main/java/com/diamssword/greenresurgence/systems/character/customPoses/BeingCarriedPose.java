package com.diamssword.greenresurgence.systems.character.customPoses;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;

public class BeingCarriedPose implements IPlayerCustomPose {

	private final Player player;

	public BeingCarriedPose(Player player) {
		this.player = player;
	}

	@Override
	public void tick() {

		var vh = player.getVehicle();
		if(vh instanceof Player pl1) {

			player.yBodyRot = pl1.yHeadRot;
			player.yRotO = pl1.yRotO;
			player.setYRot(pl1.getYRot());
			player.yBodyRotO = pl1.yHeadRotO;

		}
	}

	@Override
	public EntityDimensions changeHitBox(EntityDimensions baseDimension) {

		return EntityDimensions.fixed(0.1f, 0.1f);
	}


	@Override
	public boolean shouldExitPose() {

		return player.getVehicle() == null;
	}

	@Override
	public int priority() {
		return 10000;
	}

	@Override
	public PoseType getPoseType() {
		return PoseType.BODY;
	}
}
