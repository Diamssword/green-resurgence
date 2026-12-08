package com.diamssword.greenresurgence.systems.equipement.utils;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

public class ExtraEntityHitResult extends EntityHitResult {
	public final ItemStack weapon;
	public final float damage;

	public ExtraEntityHitResult(Entity entity, ItemStack weapon, float damage) {
		super(entity);
		this.weapon = weapon;
		this.damage = damage;
	}
}
