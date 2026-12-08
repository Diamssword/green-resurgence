package com.diamssword.greenresurgence.systems.equipement.effects;

import com.diamssword.greenresurgence.systems.equipement.*;
import com.google.common.collect.Multimap;
import com.jamieswhiteshirt.reachentityattributes.ReachEntityAttributes;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class AttackRangeEffectUpgrade implements IEquipmentEffect {

	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {
		if(ctx.isMainSlot() || slot == AdvEquipmentSlot.DISPLAY) {
			var eff = ctx.getLevel(EquipmentEffects.ATTACK_RANGE);
			if(eff.getLevel() != 0) {

				map.put(ReachEntityAttributes.ATTACK_RANGE, new AttributeModifier(EquipmentValues.ATTACK_RANGE_MODIFIER_ID, "Weapon modifier", eff.getLevel(), AttributeModifier.Operation.ADDITION));
				//attack range higher than block reach is ignored, so we add reach only if needed
				if(eff.getLevel() > 1.5)
					map.put(ReachEntityAttributes.REACH, new AttributeModifier(EquipmentValues.REACH_RANGE_MODIFIER_ID, "Weapon modifier", eff.getLevel(), AttributeModifier.Operation.ADDITION));
			}
		}
	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {

	}

}
