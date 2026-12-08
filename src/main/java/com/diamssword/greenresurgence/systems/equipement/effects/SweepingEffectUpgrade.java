package com.diamssword.greenresurgence.systems.equipement.effects;

import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.diamssword.greenresurgence.systems.equipement.utils.TooltipHelper;
import com.google.common.collect.Multimap;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;

import static net.minecraft.world.item.ItemStack.ATTRIBUTE_MODIFIER_FORMAT;

public class SweepingEffectUpgrade implements IEquipmentEffect {


	public static final String DAMAGE_BONUS = "damage";
	public static final String RADIUS_BONUS = "radius";

	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {

	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {
		if(interaction == IEquipmentUpgrade.InteractType.PRE_ATTACK && ctx.getTarget() != null && !ctx.isClient()) {
			float cooldownProgress = 1f;
			if(ctx.getLivingSource() instanceof Player pl) {
				cooldownProgress = pl.getComponent(Components.PLAYER_DATA).lastCooldownProgress;
			}
			if(cooldownProgress > 0.6f) {
				var baseDmgs = ctx.getContextValue();
				var targets = ctx.getLevel(EquipmentEffects.SWEEPING).getLevel();
				var percent = ctx.getLevel(EquipmentEffects.SWEEPING).getLevel(DAMAGE_BONUS, 20f) / 100f;
				var radius = ctx.getLevel(EquipmentEffects.SWEEPING).getLevel(RADIUS_BONUS, 1f);
				if(targets > 0) {
					sweepAttack(ctx.getLivingSource(), ctx.getTarget(), (int) targets, baseDmgs * percent, radius);
				}
			}
		}
	}

	private static boolean isTeammate(LivingEntity attacker, LivingEntity target) {
		if(target instanceof Player)
			return true;
		return attacker.isAlliedTo(target);
	}

	public static void sweepAttack(LivingEntity attacker, LivingEntity target, int maxCount, float amount, float radius) {
		int i = 0;
		for(LivingEntity livingEntity : attacker.level().getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(1.0 * radius, 0.25 * radius, 1.0 * radius))) {
			if(i > maxCount)
				break;
			if(livingEntity != attacker && livingEntity != target && !isTeammate(attacker, target) && (!(livingEntity instanceof ArmorStand) || !((ArmorStand) livingEntity).isMarker())
					&& attacker.distanceToSqr(livingEntity) < 9 * radius) {
				livingEntity.knockback(
						0.2F * radius, (double) Mth.sin(attacker.getYRot() * (float) (Math.PI / 180.0)), (double) (-Mth.cos(attacker.getYRot() * (float) (Math.PI / 180.0)))
				);
				DamageSource dmg;
				if(attacker instanceof Player pl)
					dmg = attacker.damageSources().playerAttack(pl);
				else
					dmg = attacker.damageSources().mobAttack(attacker);
				livingEntity.hurt(dmg, amount);
				i++;
			}
		}

		attacker.level().playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, attacker.getSoundSource(), 1.0F, 1.0F);
		if(attacker instanceof Player pl)
			pl.sweepAttack();
	}

	@Override
	public void addTooltips(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {
		if(slot == AdvEquipmentSlot.MAINHAND || slot == AdvEquipmentSlot.DISPLAY) {
			var lev = ctx.getLevel(EquipmentEffects.SWEEPING);
			tooltip.add(TooltipHelper.plusIfUpgrade(TooltipHelper.tooltipEffectWithExtra("sweeping.targets", ctx.needShowExtra(), ATTRIBUTE_MODIFIER_FORMAT.format(lev.getLevel()), ATTRIBUTE_MODIFIER_FORMAT.format(lev.getLevel())), ctx.context).withStyle(ChatFormatting.BLUE));
			tooltip.add(TooltipHelper.plusIfUpgrade(TooltipHelper.tooltipEffectWithExtra("sweeping.range", ctx.needShowExtra(), ATTRIBUTE_MODIFIER_FORMAT.format(lev.getLevel(RADIUS_BONUS)), ATTRIBUTE_MODIFIER_FORMAT.format(lev.getLevel(RADIUS_BONUS))), ctx.context).withStyle(ChatFormatting.BLUE));
			tooltip.add(TooltipHelper.plusIfUpgrade(TooltipHelper.tooltipEffectWithExtra("sweeping.damage", ctx.needShowExtra(), ATTRIBUTE_MODIFIER_FORMAT.format(lev.getLevel(DAMAGE_BONUS)), ATTRIBUTE_MODIFIER_FORMAT.format(lev.getLevel(DAMAGE_BONUS))), ctx.context).withStyle(ChatFormatting.BLUE));
		}

	}
}
