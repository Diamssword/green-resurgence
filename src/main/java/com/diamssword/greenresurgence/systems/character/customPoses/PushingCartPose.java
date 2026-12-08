package com.diamssword.greenresurgence.systems.character.customPoses;

import net.minecraft.world.entity.player.Player;

public class PushingCartPose implements IPlayerCustomPose {

	private Player player;

	public PushingCartPose(Player player) {
		this.player = player;
	}

	@Override
	public boolean shouldExitPose() {

		return player.getVehicle() == null;
	}

	@Override
	public int priority() {
		return 1001;
	}

	@Override
	public PoseType getPoseType() {
		return PoseType.BODY;
	}
}
