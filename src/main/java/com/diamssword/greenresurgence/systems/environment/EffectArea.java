package com.diamssword.greenresurgence.systems.environment;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public interface EffectArea {
	public AABB getArea();

	public void setArea(AABB box);

	public String key();

	public void tick(List<Player> playerInside, Level world);

	public CompoundTag toNBT();

	public EffectArea fromNBT(CompoundTag nbt);

	public float contaminationPerTick(Vec3 pos, Level world);
}
