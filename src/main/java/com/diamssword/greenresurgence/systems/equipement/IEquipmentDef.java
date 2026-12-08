package com.diamssword.greenresurgence.systems.equipement;

import net.minecraft.world.item.Item;

public interface IEquipmentDef {
	String getEquipmentType();

	String getEquipmentSubtype();

	Item getBlueprintItem();

	Item getEquipmentItem();

	String[] getSlots();

	String[] getRequiredSlots();

	float getDamageChance(String part);

	AdvEquipmentSlot getMainSlot();
}
