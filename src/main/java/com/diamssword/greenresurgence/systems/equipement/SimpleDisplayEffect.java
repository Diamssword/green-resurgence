package com.diamssword.greenresurgence.systems.equipement;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.equipement.utils.TooltipHelper;
import com.google.common.collect.Multimap;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import static net.minecraft.world.item.ItemStack.ATTRIBUTE_MODIFIER_FORMAT;

public class SimpleDisplayEffect implements IEquipmentEffect {
	public final String id;
	private final boolean addPlus;

	public SimpleDisplayEffect(String id) {
		this.id = id;
		this.addPlus = false;
	}

	public SimpleDisplayEffect(String id, boolean addPlus) {
		this.id = id;
		this.addPlus = addPlus;
	}

	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {

	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {

	}

	@Override
	public void addTooltips(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {
		var lvl = ctx.getLevel(id).getLevel();
		if(lvl > 0) {

			var txt = TooltipHelper.tooltipEffectWithExtra(id, ctx.needShowExtra(), ATTRIBUTE_MODIFIER_FORMAT.format(lvl), ATTRIBUTE_MODIFIER_FORMAT.format(lvl));
			;
			Component.translatable("attribute.modifier." + (ctx.context == UpgradeActionContext.ItemContext.UPGRADE ? "plus" : "equals") + ".0", ATTRIBUTE_MODIFIER_FORMAT.format(lvl), Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.tooltip." + id));
			if(addPlus)
				txt = TooltipHelper.plusIfUpgrade(txt, ctx.context);
			tooltip.add(txt.withStyle(ChatFormatting.BLUE));
		}
	}
}
