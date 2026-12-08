package com.diamssword.greenresurgence.systems.equipement.effects;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.equipement.AdvEquipmentSlot;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentEffect;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentUpgrade;
import com.diamssword.greenresurgence.systems.equipement.UpgradeActionContext;
import com.diamssword.greenresurgence.systems.equipement.utils.TooltipHelper;
import com.google.common.collect.Multimap;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

import static net.minecraft.world.item.ItemStack.ATTRIBUTE_MODIFIER_FORMAT;

public record PotionApplierEffectUpgrade(String id, MobEffect effect) implements IEquipmentEffect {

	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {

	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {
		if(interaction == IEquipmentUpgrade.InteractType.POST_ATTACK && slot == AdvEquipmentSlot.MAINHAND) {
			float cooldownProgress = 1f;
			if(ctx.getLivingSource() instanceof Player pl) {
				cooldownProgress = pl.getComponent(Components.PLAYER_DATA).lastCooldownProgress;
			}
			var lvl = ctx.getLevel(id);

			if(cooldownProgress > 0.9f) {
				var lvlD = lvl.getLevel();
				if(lvlD > 0f) {
					ctx.getTarget().addEffect(new MobEffectInstance(effect, (int) (lvlD * 20), 0, false, false));
				}
			}

		}
	}

	@Override
	public void addTooltips(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {
		if(slot == AdvEquipmentSlot.MAINHAND || slot == AdvEquipmentSlot.DISPLAY) {
			if(ctx.getLevel(id).getLevel() > 0f) {

				tooltip.add(TooltipHelper.tooltipEffectWithExtra(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.effect", effect.getDisplayName(), Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.time", ATTRIBUTE_MODIFIER_FORMAT.format(ctx.getLevel(id).getLevel()))).withStyle(ChatFormatting.LIGHT_PURPLE),
						Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.tooltip.extra.potionApplier." + id, effect.getDisplayName()), ctx.needShowExtra()));
			}
		}

	}
}
