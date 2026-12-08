package com.diamssword.greenresurgence.items.helpers;

import com.diamssword.greenresurgence.items.materials.BatteryTiers;
import net.minecraft.world.item.ItemStack;
import team.reborn.energy.api.base.SimpleEnergyItem;

public interface ISimpleEnergyItemTiered extends SimpleEnergyItem {
	BatteryTiers getBatteryTier(ItemStack stack);

}
