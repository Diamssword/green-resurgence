package com.diamssword.greenresurgence.systems.equipement.effects;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.google.common.collect.Multimap;
import java.util.List;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;

import static net.minecraft.world.item.ItemStack.ATTRIBUTE_MODIFIER_FORMAT;

public class CriticalHitEffectUpgrade implements IEquipmentEffect {
	private final Random random = new Random();

	public static final String DAMAGE_BONUS = "damage";

	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {

	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {
		if(interaction == IEquipmentUpgrade.InteractType.PRE_ATTACK && slot == AdvEquipmentSlot.MAINHAND && !ctx.isClient()) {
			float cooldownProgress = 1f;
			if(ctx.getLivingSource() instanceof Player pl) {
				cooldownProgress = pl.getComponent(Components.PLAYER_DATA).lastCooldownProgress;
			}
			if(cooldownProgress > 0.9f) { //only crit if weapon is 90% loaded
				var percent = ctx.getLevel(EquipmentEffects.CRITICAL_HIT).getLevel();
				var damagePercent = ctx.getLevel(EquipmentEffects.CRITICAL_HIT).getLevel(DAMAGE_BONUS, 20);
				if(percent > 0) {
					if(random.nextInt(0, 100) < percent) {
						var baseDamage = ctx.getContextValue();
						ctx.setReturnValue(ctx.getReturnValue() + (baseDamage * (damagePercent / 100f)));
						ctx.getSource().level().playSound(null, ctx.getSource().getX(), ctx.getSource().getY(), ctx.getSource().getZ(), SoundEvents.PLAYER_ATTACK_CRIT, ctx.getSource().getSoundSource(), 1.0F, 1.0F);
						this.addCritParticles(ctx.getLivingSource(), ctx.getTarget());
					}
				}
			}
		}
	}

	public void addCritParticles(LivingEntity source, Entity target) {
		if(source instanceof Player pl) {
			pl.crit(target);
		}
	}

	public static float getDealtDamage(LivingEntity attacker) {
		float f = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);

		float h = 1f;
		if(attacker instanceof Player pl)
			h = pl.getAttackStrengthScale(0.5F);
		f *= 0.2F + h * h * 0.8F;

		return f;
	}

	@Override
	public void addTooltips(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {
		if(slot == AdvEquipmentSlot.DISPLAY) {
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.percent", ATTRIBUTE_MODIFIER_FORMAT.format(ctx.getLevel(EquipmentEffects.CRITICAL_HIT).getLevel()), Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.critical.chance")).withStyle(ChatFormatting.BLUE));
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.percent.plus", ATTRIBUTE_MODIFIER_FORMAT.format(ctx.getLevel(EquipmentEffects.CRITICAL_HIT).getLevel(DAMAGE_BONUS, 20)), Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.critical.damage")).withStyle(ChatFormatting.BLUE));
		}

	}
}
