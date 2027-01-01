package com.diamssword.greenresurgence.systems.environment;

import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.utils.Utils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

import java.util.List;

public class InsideFogArea implements EffectArea {
	public AABB box;
	public Vector3f fogColor;
	public Vector3f vignetteColor;
	public float contamination;

	public boolean bottomHeavy;

	public InsideFogArea() {
		this.box = new AABB(0, 0, 0, 0, 0, 0);
	}

	public InsideFogArea(Vector3f fogColor, Vector3f vignetteColor, boolean bottomHeavy, AABB box) {
		this.box = box;
		this.fogColor = fogColor;
		this.vignetteColor = vignetteColor;
		this.bottomHeavy = bottomHeavy;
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
		return "inside";
	}

	@Override
	public void tick(List<Player> playerInside, Level world) {
		playerInside.forEach(pl -> {
			if(pl instanceof ServerPlayer pl1 && pl1.gameMode.getGameModeForPlayer().isSurvival()) {
				var cont = contaminationPerTick(pl.position(), world);
				if(cont != 0) {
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
		tag.put("fog", Utils.vecToNBT(fogColor));
		tag.put("vignette", Utils.vecToNBT(vignetteColor));
		tag.putBoolean("bottom", bottomHeavy);

		return tag;
	}

	@Override
	public EffectArea fromNBT(CompoundTag nbt) {
		fogColor = Utils.vecFromNBT(nbt.getCompound("fog"));
		vignetteColor = Utils.vecFromNBT(nbt.getCompound("vignette"));
		bottomHeavy = nbt.getBoolean("bottom");
		contamination = nbt.getFloat("contamination");
		return this;
	}

	@Override
	public float contaminationPerTick(Vec3 pos, Level world) {
		return contamination / 20f;
	}
}
