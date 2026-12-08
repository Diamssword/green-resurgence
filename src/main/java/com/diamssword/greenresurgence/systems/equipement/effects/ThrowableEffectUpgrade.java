package com.diamssword.greenresurgence.systems.equipement.effects;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.diamssword.greenresurgence.systems.equipement.utils.TooltipHelper;
import com.google.common.collect.Multimap;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class ThrowableEffectUpgrade implements IEquipmentEffect {

	public static final String MAGNETISM = "throwable_magnetic";

	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {

	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {

	}

	@Override
	public void addTooltips(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {
		if(slot == AdvEquipmentSlot.MAINHAND || slot == AdvEquipmentSlot.DISPLAY) {

			var l = ctx.getLevel(EquipmentEffects.THROWABLE);

			if(l.getLevel() > 0)
				tooltip.add(TooltipHelper.tooltipEffectWithExtra("throwable", ctx.needShowExtra(), null).withStyle(ChatFormatting.LIGHT_PURPLE));
			if(l.getLevel(MAGNETISM, 0) > 0) {
				tooltip.add(TooltipHelper.tooltipEffectWithExtra("magnetism", ctx.needShowExtra(), TooltipHelper.formatlevel(l.getLevel(MAGNETISM))).withStyle(ChatFormatting.LIGHT_PURPLE));
				if(l.getLevel() <= 0)
					tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.tooltip.throwable.needed").withStyle(ChatFormatting.DARK_RED));
			}

		}

	}
}
