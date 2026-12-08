package com.diamssword.greenresurgence.systems.equipement.utils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;
import org.jetbrains.annotations.Nullable;

public interface IFlashLightProvider {
	public boolean isLightOn(@Nullable Entity owner, @Nullable ItemStack stack);

	public Vec2 lightOffset();
}
