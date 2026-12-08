package com.diamssword.greenresurgence.mixin;

import com.diamssword.greenresurgence.items.equipment.IOffHandAttack;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.PosesPackets;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.attributs.Attributes;
import com.diamssword.greenresurgence.systems.character.HealthManager;
import com.diamssword.greenresurgence.systems.equipement.IEquipementItem;
import com.diamssword.greenresurgence.systems.equipement.utils.DamageHandling;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.Map;

@Mixin(Player.class)
public abstract class PlayerEntityMixin extends LivingEntity {

	protected PlayerEntityMixin(EntityType<? extends LivingEntity> entityType, Level world) {
		super(entityType, world);
	}

	@Shadow
	public abstract Component getDisplayName();

	@Shadow
	@Final
	private static Map<Pose, EntityDimensions> POSES;


	@Shadow
	public abstract void playSound(SoundEvent sound, float volume, float pitch);

	@Inject(at = @At("HEAD"), method = "attack", cancellable = true)
	private void cleanedOnAttack(Entity target, CallbackInfo ci) {
		var main = this.getMainHandItem();
		var off = this.getOffhandItem();
		var inverted = this.getComponent(Components.PLAYER_DATA).nextHandSwing == InteractionHand.OFF_HAND;
		if(inverted && off.getItem() instanceof IOffHandAttack && off.getItem() instanceof IEquipementItem eq) {
			DamageHandling.attackWithTool((Player) (Object) this, target, InteractionHand.OFF_HAND, off, eq);
			ci.cancel();
		} else if(main.getItem() instanceof IEquipementItem eq) {
			DamageHandling.attackWithTool((Player) (Object) this, target, InteractionHand.MAIN_HAND, main, eq);
			ci.cancel();
		} else if(off.getItem() instanceof IOffHandAttack)
			this.getComponent(Components.PLAYER_DATA).nextHandSwing = inverted ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;

	}


	@Inject(at = @At("TAIL"), method = "isHurt", cancellable = true)
	private void canFoodHeal(CallbackInfoReturnable<Boolean> cir) {
		cir.setReturnValue(false);
	}

	@Inject(at = @At("HEAD"), method = "updatePlayerPose", cancellable = true)
	protected void updatePose(CallbackInfo ci) {
		var comp = Components.PLAYER_DATA.get(this);
		if(comp.isForcedPose()) {
			this.setPose(comp.getPose());
			ci.cancel();
		}
	}

	@Shadow
	public abstract void awardStat(ResourceLocation stat, int amount);

	@Shadow
	public abstract Inventory getInventory();

	@Shadow
	public abstract float getAttackStrengthScale(float baseTime);

	@Inject(at = @At("HEAD"), method = "removeVehicle")
	public void dismountVehicle(CallbackInfo ci) {
		if(this.getVehicle() instanceof Player && !this.getCommandSenderWorld().isClientSide) {
			Channels.MAIN.serverHandle((Player) this.getVehicle()).send(new PosesPackets.DismountedPlayerNotify(this.getUUID()));
		}
	}

	@Inject(at = @At("HEAD"), method = "actuallyHurt", cancellable = true)
	protected void applyDamage(DamageSource source, float amount, CallbackInfo ci) {
		if(!this.isInvulnerableTo(source)) {
			var man = this.getComponent(Components.PLAYER_DATA).healthManager;
			if(!HealthManager.damageByPassShield(source) && man.getShieldAmount() > 0) {
				amount = this.getDamageAfterArmorAbsorb(source, amount);
				amount = this.getDamageAfterMagicAbsorb(source, amount);
				float var7 = Math.max(amount - this.getAbsorptionAmount(), 0.0F);
				this.setAbsorptionAmount(this.getAbsorptionAmount() - (amount - var7));
				float g = amount - var7;
				if(g > 0.0F && g < 3.4028235E37F) {
					this.awardStat(Stats.DAMAGE_ABSORBED, Math.round(g * 10.0F));
				}

				if(var7 != 0.0F) {
					// this.addExhaustion(source.getExhaustion());
					this.getCombatTracker().recordDamage(source, var7);
					var r = man.attackShield(var7, ((Player) (Object) this));
					// this.setHealth(this.getHealth() - var7);
					if(var7 < 3.4028235E37F) {
						this.awardStat(Stats.DAMAGE_TAKEN, Math.round(var7 * 10.0F));
					}

					this.gameEvent(GameEvent.ENTITY_DAMAGE);
					if(r < 0)
						this.setHealth((float) (this.getHealth() + r));
				}
				ci.cancel();
			}
		}
	}


	@Inject(at = @At("HEAD"), method = "hurtCurrentlyUsedShield", cancellable = true)
	protected void damageShield(float amount, CallbackInfo ci) {
		var pl = (Player) (Object) this;
		if(pl.getUseItem().getItem() instanceof ShieldItem) {
			if(!this.level().isClientSide) {
				pl.awardStat(Stats.ITEM_USED.get(pl.getUseItem().getItem()));
			}

			if(amount >= 3.0F) {
				int i = 1 + Mth.floor(amount);
				InteractionHand hand = pl.getUsedItemHand();
				pl.getUseItem().hurtAndBreak(i, pl, player -> player.broadcastBreakEvent(hand));
				if(pl.getUseItem().isEmpty()) {
					if(hand == InteractionHand.MAIN_HAND) {
						this.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
					} else {
						this.setItemSlot(EquipmentSlot.OFFHAND, ItemStack.EMPTY);
					}
					pl.stopUsingItem();
					this.playSound(SoundEvents.SHIELD_BREAK, 0.8F, 0.8F + this.level().random.nextFloat() * 0.4F);
				}
			}
			ci.cancel();
		}
	}

	@Inject(at = @At("HEAD"), method = "disableShield", cancellable = true)
	public void disableShield(boolean sprinting, CallbackInfo ci) {
		var pl = (Player) (Object) this;

		float f = 0.25F + (float) EnchantmentHelper.getBlockEfficiency(pl) * 0.05F;
		if(sprinting) {
			f += 0.75F;
		}

		if(this.random.nextFloat() < f) {
			pl.getCooldowns().addCooldown(pl.getUseItem().getItem(), 100);
			pl.stopUsingItem();
			this.level().broadcastEntityEvent(this, EntityEvent.SHIELD_DISABLED);
		}
		ci.cancel();

	}

	@Inject(at = @At("HEAD"), method = "getDimensions", cancellable = true)
	public void getDimensions(Pose pose, CallbackInfoReturnable<EntityDimensions> cir) {

		var comp = this.getComponent(Components.PLAYER_DATA);
		var poses = new ArrayList<>(comp.getCustomPoses());
		var p = POSES.get(pose);
		for(int i = poses.size() - 1; i >= 0; i--) {
			var p1 = poses.get(i).changeHitBox(p);
			if(p1 != p) {
				cir.setReturnValue(p1);
				break;
			}
		}
	}

	@Inject(at = @At("HEAD"), method = "getStandingEyeHeight", cancellable = true)
	public void getActiveEyeHeight(Pose pose, EntityDimensions dimensions, CallbackInfoReturnable<Float> cir) {
		if(pose == Pose.STANDING)
			cir.setReturnValue(dimensions.height * 0.9f);
		else if(pose == Pose.CROUCHING)
			cir.setReturnValue(dimensions.height * 0.85f);

	}

	@Inject(at = @At("TAIL"), method = "createAttributes")
	private static void createLivingAttributes(CallbackInfoReturnable<AttributeSupplier.Builder> cir) {
		Attributes.plAttributes.values().forEach(v -> cir.getReturnValue().add(v, v.getDefaultValue()));

	}


}