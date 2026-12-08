package com.diamssword.greenresurgence.systems.equipement;

import com.google.common.collect.Multimap;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.HitResult;

public interface IUpgradableEquipment {
	String getEquipmentType();

	String getEquipmentSubtype();

	String getSkin();

	Multimap<Attribute, AttributeModifier> getAttributeModifiers(AdvEquipmentSlot slot, @Nullable LivingEntity player);

	float onInteraction(LivingEntity wearer, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction, HitResult context);

	void onTick(Entity parent, AdvEquipmentSlot slot);

	default IEquipmentDef getEquipment() {
		return Equipments.getEquipment(getEquipmentType(), getEquipmentSubtype()).get();
	}

	List<TagKey<Item>> getTags();
}
