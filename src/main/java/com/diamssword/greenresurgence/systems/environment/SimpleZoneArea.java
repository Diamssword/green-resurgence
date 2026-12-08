package com.diamssword.greenresurgence.systems.environment;

import com.diamssword.greenresurgence.systems.Components;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SimpleZoneArea implements EffectArea {
	public AABB box;
	public float contamination;

	public SimpleZoneArea() {
		this.box = new AABB(0, 0, 0, 0, 0, 0);
	}

	public SimpleZoneArea(AABB box) {
		this.box = box;
	}

	@Override
	public AABB getArea() {
		return box;
	}

	@Override
	public void setArea(AABB box) {
		this.box = box;
	}

	@Override
	public String key() {
		return "zone";
	}

	@Override
	public void tick(List<Player> playerInside, Level world) {
		playerInside.forEach(pl -> {
			var cont = contaminationPerTick(pl.position(), world);
			if(cont != 0) {
				if(pl instanceof ServerPlayer pl1 && pl1.gameMode.getGameModeForPlayer().isSurvival()) {
					var dt = pl.getComponent(Components.PLAYER_DATA);
					dt.healthManager.addContaminationMitigated(cont);
				}
			}

		});
	}

	@Override
	public CompoundTag toNBT() {
		var tag = new CompoundTag();
		tag.putFloat("contamination", contamination);
		return tag;
	}

	@Override
	public EffectArea fromNBT(CompoundTag nbt) {
		contamination = nbt.getFloat("contamination");
		return this;
	}

	@Override
	public float contaminationPerTick(Vec3 pos, Level world) {
		return contamination / 20f;
	}
}
