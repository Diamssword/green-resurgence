package com.diamssword.greenresurgence.systems.character.customPoses;

import com.diamssword.greenresurgence.systems.Components;
import net.minecraft.world.entity.player.Player;

public class CarryingPose implements IPlayerCustomPose {


	private final Player player;

	public CarryingPose(Player player) {
		this.player = player;
	}

	@Override
	public boolean shouldExitPose() {

		return !player.getComponent(Components.PLAYER_DATA).isCarryingEntity();
	}

	@Override
	public int priority() {
		return 1000;
	}

	@Override
	public PoseType getPoseType() {
		return PoseType.ARMS;
	}
}
