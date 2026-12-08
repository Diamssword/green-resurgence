package com.diamssword.greenresurgence.systems.equipement.utils;

import com.diamssword.greenresurgence.systems.equipement.IUpgradableEquipment;
import java.util.function.Function;
import net.minecraft.world.item.ItemStack;

public interface StackEquipmentHolder {
	public IUpgradableEquipment green_resurgence$getEquipment(Function<ItemStack, IUpgradableEquipment> factory);

	public void green_resurgence$invalidateEquipment();
}
