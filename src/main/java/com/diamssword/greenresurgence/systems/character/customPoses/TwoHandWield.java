package com.diamssword.greenresurgence.systems.character.customPoses;

import com.diamssword.greenresurgence.items.equipment.ICustomPoseWeapon;
import net.minecraft.world.entity.player.Player;

public class TwoHandWield implements IPlayerCustomPose {

	private final Player player;

	public TwoHandWield(Player player) {
		this.player = player;
	}

	@Override
	public int priority() {
		return -1;
	}

	@Override
	public boolean shouldExitPose() {
		return !(player.getMainHandItem().getItem() instanceof ICustomPoseWeapon);
	}

	@Override
	public PoseType getPoseType() {
		return PoseType.ARMS;
	}
}
