package com.diamssword.greenresurgence.systems.equipement.effects;

import com.diamssword.greenresurgence.effects.ResurgenceEffects;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.google.common.collect.Multimap;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

public class DamageModifierEffectUpgrade implements IEquipmentEffect {
	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {

	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {
		if(interaction == IEquipmentUpgrade.InteractType.PRE_ATTACK && !ctx.isClient()) {
			var dmgs = ctx.getContextValue();
			if(ctx.getWeapon().getItem() instanceof IEquipementItem equi) {
				var equipment = equi.getEquipment(ctx.getWeapon());
				if(ctx.getTarget().hasEffect(ResurgenceEffects.HAMMER_OPENING) && !equipment.getEquipment().getEquipmentType().equals(Equipments.TYPE_HAMMER)) {
					ctx.getTarget().removeEffect(ResurgenceEffects.HAMMER_OPENING);
					ctx.setReturnValue(ctx.getReturnValue() + (dmgs * 0.2f));
					ctx.getSource().level().playSound(null, ctx.getSource().getX(), ctx.getSource().getY(), ctx.getSource().getZ(), SoundEvents.PLAYER_ATTACK_CRIT, ctx.getSource().getSoundSource(), 1.0F, 1.0F);
					this.addMagicCritParticles(ctx.getLivingSource(), ctx.getTarget());
				}
			}
		}
	}

	public void addMagicCritParticles(LivingEntity source, Entity target) {
		if(source instanceof Player pl) {
			pl.magicCrit(target);
		}
	}

	@Override
	public void addTooltips(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {

	}
}
