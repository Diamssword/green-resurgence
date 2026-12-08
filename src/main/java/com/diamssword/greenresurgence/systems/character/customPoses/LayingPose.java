package com.diamssword.greenresurgence.systems.character.customPoses;

import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.PosesPackets;
import com.diamssword.greenresurgence.systems.character.PosesManager;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class LayingPose implements IPlayerCustomPose {
	public final Player player;

	public LayingPose(Player player) {
		this.player = player;
	}

	@Override
	public void tick() {
		if(player.level().isClientSide) {
			if(shouldExitPose()) {
				Channels.MAIN.clientHandle().send(new PosesPackets.EmoteRequest(PosesManager.LAY_EMOTE, true));
			}
		}
	}

	@Override
	public EntityDimensions changeHitBox(EntityDimensions baseDimension) {
		return EntityDimensions.fixed(baseDimension.width, baseDimension.height / 4f);
	}

	@Override
	public boolean shouldExitPose() {
		Vec3 velocity = player.getDeltaMovement();
		double horizontalSpeed = Math.sqrt(
				velocity.x * velocity.x +
						velocity.z * velocity.z
		);
		return horizontalSpeed > 0.2f * 0.2f;

	}

	@Override
	public PoseType getPoseType() {
		return PoseType.BODY;
	}
}
