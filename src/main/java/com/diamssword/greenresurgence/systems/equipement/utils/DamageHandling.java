package com.diamssword.greenresurgence.systems.equipement.utils;

import com.diamssword.greenresurgence.MEntities;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.character.PlayerData;
import com.diamssword.greenresurgence.systems.equipement.AdvEquipmentSlot;
import com.diamssword.greenresurgence.systems.equipement.IEquipementItem;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentUpgrade;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;

public class DamageHandling {
	public static void attackWithTool(Player source, Entity target, InteractionHand usedHand, ItemStack usedStack, IEquipementItem equipment) {
		if(target.isAttackable()) {
			if(!target.skipAttackInteraction(source)) {
				if(usedHand == InteractionHand.OFF_HAND) {
					if(!source.getMainHandItem().isEmpty()) {
						source.getAttributes().removeAttributeModifiers(source.getMainHandItem().getAttributeModifiers(EquipmentSlot.MAINHAND));
					}
					source.getAttributes().addTransientAttributeModifiers(usedStack.getAttributeModifiers(EquipmentSlot.MAINHAND));
				}
				var eq = equipment.getEquipment(usedStack);
				float f = (float) source.getAttributeValue(Attributes.ATTACK_DAMAGE);

				float h = source.getAttackStrengthScale(0.5F);
				var comp = source.getComponent(Components.PLAYER_DATA);
				comp.lastCooldownProgress = h;
				f *= 0.2F + h * h * 0.8F;
				source.resetAttackStrengthTicker();
				if(f < 0)
					f = 0;
				float j = 0.0F;
				if(target instanceof LivingEntity) {
					j = ((LivingEntity) target).getHealth();

				}

				Vec3 vec3d = target.getDeltaMovement();
				var modifiedDmg = eq.onInteraction(source, AdvEquipmentSlot.MAINHAND, IEquipmentUpgrade.InteractType.PRE_ATTACK, new ExtraEntityHitResult(target, usedStack, f));
				boolean bl6 = target.hurt(source.damageSources().playerAttack(source), modifiedDmg);
				if(bl6) {

					if(target instanceof ServerPlayer && target.hurtMarked) {
						((ServerPlayer) target).connection.send(new ClientboundSetEntityMotionPacket(target));
						target.hurtMarked = false;
						target.setDeltaMovement(vec3d);
					}


					source.setLastHurtMob(target);
					if(target instanceof LivingEntity) {
						EnchantmentHelper.doPostHurtEffects((LivingEntity) target, source);
					}

					EnchantmentHelper.doPostDamageEffects(source, target);
					Entity entity = target;
					if(target instanceof EnderDragonPart) {
						entity = ((EnderDragonPart) target).parentMob;
					}

					if(!source.level().isClientSide && !usedStack.isEmpty() && entity instanceof LivingEntity) {
						usedStack.hurtEnemy((LivingEntity) entity, source);
						if(usedStack.isEmpty()) {
							source.setItemInHand(usedHand, ItemStack.EMPTY);
						}
					}

					if(target instanceof LivingEntity) {
						float m = j - ((LivingEntity) target).getHealth();
						source.awardStat(Stats.DAMAGE_DEALT, Math.round(m * 10.0F));
						if(source.level() instanceof ServerLevel && m > 2.0F) {
							int n = (int) (m * 0.5);
							((ServerLevel) source.level())
									.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5), target.getZ(), n, 0.1, 0.0, 0.1, 0.2);
						}
					}

					source.causeFoodExhaustion(0.1F);
				} else {
					source.level().playSound(null, source.getX(), source.getY(), source.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, source.getSoundSource(), 1.0F, 1.0F);

				}
				if(usedHand == InteractionHand.OFF_HAND) {
					source.getAttributes().removeAttributeModifiers(usedStack.getAttributeModifiers(EquipmentSlot.MAINHAND));
					if(!source.getMainHandItem().isEmpty()) {
						source.getAttributes().addTransientAttributeModifiers(source.getMainHandItem().getAttributeModifiers(EquipmentSlot.MAINHAND));
					}
					comp.nextHandSwing = InteractionHand.MAIN_HAND;
				} else
					comp.nextHandSwing = InteractionHand.OFF_HAND;
				if(!source.level().isClientSide)
					PlayerData.syncApparence(source);
			}
		}
	}

	public static void distantAttackWithTool(Entity source, LivingEntity attacker, Entity target, ItemStack usedStack, IEquipementItem equipment, Runnable onItemBreak) {
		var eq = equipment.getEquipment(usedStack);
		var attributs = equipment.getEquipment(usedStack).getAttributeModifiers(AdvEquipmentSlot.MAINHAND, attacker);
		AttributeInstance inst = new AttributeInstance(Attributes.ATTACK_DAMAGE, (e) -> {});

		var ls = attributs.get(Attributes.ATTACK_DAMAGE);
		ls.forEach(inst::addTransientModifier);
		float f = (float) inst.getValue();

		if(f < 0)
			f = 0;
		float j = 0.0F;
		if(target instanceof LivingEntity) {
			j = ((LivingEntity) target).getHealth();

		}

		Vec3 vec3d = target.getDeltaMovement();
		var modifiedDmg = eq.onInteraction(attacker, AdvEquipmentSlot.MAINHAND, IEquipmentUpgrade.InteractType.PRE_ATTACK, new ExtraEntityHitResult(target, usedStack, f));
		boolean bl6 = target.hurt(source.damageSources().source(MEntities.THROWN_WEAPON_DAMAGE, source, attacker), modifiedDmg);
		if(bl6) {

			if(target instanceof ServerPlayer && target.hurtMarked) {
				((ServerPlayer) target).connection.send(new ClientboundSetEntityMotionPacket(target));
				target.hurtMarked = false;
				target.setDeltaMovement(vec3d);
			}

			if(target instanceof LivingEntity) {
				EnchantmentHelper.doPostHurtEffects((LivingEntity) target, attacker);
			}

			EnchantmentHelper.doPostDamageEffects(attacker, target);
			Entity entity = target;
			if(target instanceof EnderDragonPart) {
				entity = ((EnderDragonPart) target).parentMob;
			}

			if(!attacker.level().isClientSide && !usedStack.isEmpty() && entity instanceof LivingEntity && attacker instanceof Player pl) {
				usedStack.hurtEnemy((LivingEntity) entity, pl);
				if(usedStack.isEmpty()) {
					onItemBreak.run();
				}
			}

			if(target instanceof LivingEntity && attacker instanceof Player pl) {
				float m = j - ((LivingEntity) target).getHealth();
				pl.awardStat(Stats.DAMAGE_DEALT, Math.round(m * 10.0F));
				if(attacker.level() instanceof ServerLevel && m > 2.0F) {
					int n = (int) (m * 0.5);
					((ServerLevel) attacker.level())
							.sendParticles(ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY(0.5), target.getZ(), n, 0.1, 0.0, 0.1, 0.2);
				}
			}
		} else {
			source.level().playSound(null, source.getX(), source.getY(), source.getZ(), SoundEvents.PLAYER_ATTACK_NODAMAGE, source.getSoundSource(), 1.0F, 1.0F);

		}
	}
}
