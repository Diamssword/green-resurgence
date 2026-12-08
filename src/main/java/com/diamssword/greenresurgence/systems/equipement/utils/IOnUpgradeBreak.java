package com.diamssword.greenresurgence.systems.equipement.utils;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface IOnUpgradeBreak {
	public void onUpgradeBreak(LivingEntity player, ItemStack toolStack, ItemStack upgradeStack);
}
