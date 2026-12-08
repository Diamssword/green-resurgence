package com.diamssword.greenresurgence.items.equipment;

import net.minecraft.world.item.ItemStack;

public interface ICustomPoseWeapon {

	boolean shouldRemoveOffHand();

	public String customPoseId(ItemStack stack);

	int customPoseMode(ItemStack stack);
}
