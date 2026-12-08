package com.diamssword.greenresurgence.items.equipment;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MParticles;
import com.diamssword.greenresurgence.MSounds;
import com.diamssword.greenresurgence.systems.equipement.EffectLevel;
import com.diamssword.greenresurgence.systems.equipement.EquipmentEffects;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;

import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EquipmentGasZoneDamage extends EquipmentToolGas {
	public static final ResourceKey<DamageType> CUTTING_WEAPON_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, GreenResurgence.asRessource("cutting"));

	public EquipmentGasZoneDamage(String category, String subCategory, Map<String, EffectLevel> baseEffects, boolean emissive) {

		super(category, subCategory, baseEffects, emissive);
		SingletonGeoAnimatable.registerSyncedAnimatable(this);
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		return UseAnim.NONE;
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return 72000;
	}

	@Override
	public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
		if(remainingUseTicks > 71995) {
			var comp = stack.getOrCreateTag();
			if(user instanceof Player pl)
				pl.getCooldowns().addCooldown(this, getWarmUpSpeed(user, stack));
			world.playSound(null, user.getX(), user.getY(), user.getZ(), MSounds.BUTTON_CLICK, SoundSource.PLAYERS, 1, 0.5f + world.random.nextFloat());
			comp.putBoolean("activated", !comp.getBoolean("activated"));
		}
		if(world.isClientSide) {
			stack.getTag().remove("isUsed");
			stack.getTag().remove("isStarting");
		}
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level world, LivingEntity user) {
		if(world.isClientSide) {
			stack.getTag().remove("isUsed");
			stack.getTag().remove("isStarting");
		}
		return super.finishUsingItem(stack, world, user);
	}

	public float getBoxDistance(LivingEntity user, ItemStack stack) {
		return getEquipmentStack(stack).getEffects().getOrDefault(EquipmentEffects.ATTACK_RANGE, new EffectLevel(0f)).getLevel();
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(ItemStack stack, EquipmentSlot slot) {
		return ArrayListMultimap.create();
	}

	public AABB createSelectionBox(Vec3 center, LivingEntity user, ItemStack stack) {
		double halfSize = 0.5;
		return new AABB(
				center.x - halfSize,
				center.y - 0.2 - halfSize,
				center.z - halfSize,
				center.x + halfSize,
				center.y - 0.2 + halfSize,
				center.z + halfSize
		);
	}

	public void attackEntityClient(LivingEntity user, ItemStack stack, Entity target) {
		var random = target.level().random;
		for(int i = 0; i < 12; i++) {
			Vec3 dir = new Vec3(
					random.nextGaussian() * 0.03,
					random.nextDouble() * 0.03,
					random.nextGaussian() * 0.03
			);

			target.level().addParticle(
					MParticles.BLOOD,
					target.getX(),
					target.getY(0.6),
					target.getZ(),
					dir.x,
					dir.y,
					dir.z
			);
		}
	}

	public boolean attackEntity(LivingEntity user, ItemStack stack, Entity target) {
		var val = getEquipmentStack(stack).getEffects().getOrDefault(EquipmentEffects.ATTACK_DAMAGE, new EffectLevel(0f)).getLevel();
		return target.hurt(user.damageSources().source(CUTTING_WEAPON_DAMAGE, user), val + 1);

	}

	public float getGasUseOnTarget(LivingEntity user, ItemStack stack, Entity target) {

		var val = getEquipmentStack(stack).getEffects().getOrDefault(EquipmentEffects.ELECTRIC_EFFICIENCY, new EffectLevel(100f)).getLevel();

		return 100 / (val / 100f);
	}

	public int getWarmUpSpeed(LivingEntity user, ItemStack stack) {
		var val = getEquipmentStack(stack).getEffects().getOrDefault(EquipmentEffects.ELECTRIC_WARMUP_SPEED, new EffectLevel(100f)).getLevel();
		return (int) (50 / (val / 100f));
	}

	public void performActionOnArea(ItemStack stack, LivingEntity user, AABB selectionBox) {

	}

	public float makeHurtBox(ItemStack stack, LivingEntity user) {
		float used = 0;
		Vec3 eyePos = user.getEyePosition();
		Vec3 center = eyePos.add(user.getViewVector(1.0F).scale(getBoxDistance(user, stack)));

		var hit = user.level().clip(new ClipContext(eyePos, center, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, user));
		var canSee = false;
		if(hit.getType() == HitResult.Type.BLOCK) {
			var st = user.level().getBlockState(hit.getBlockPos());
			canSee = st.getCollisionShape(user.level(), hit.getBlockPos()).isEmpty();
		} else
			canSee = true;
		if(canSee) {
			var box = createSelectionBox(center, user, stack);
			performActionOnArea(stack, user, box);
			List<Entity> entities = user.level().getEntities(user, box, Entity::isAlive);

			for(Entity entity : entities) {
				if(!user.level().isClientSide) {
					if(attackEntity(user, stack, entity)) {
						used += getGasUseOnTarget(user, stack, entity);
					}
				} else
					attackEntityClient(user, stack, entity);
				//	System.out.println("Found: " + entity.getName().getString());
			}
		}
		return used;
	}

	public void playUsingSound(LivingEntity user, ItemStack stack, boolean firstTick) {

	}

	@Override
	public void onUseTick(Level world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
		super.onUseTick(world, user, stack, remainingUseTicks);
		if(world.isClientSide)
			stack.getTag().putBoolean("isStarting", true);
		var l = 72000 - (getWarmUpSpeed(user, stack) * 0.2);
		if(remainingUseTicks <= l) {
			if(!world.isClientSide) {
				playUsingSound(user, stack, remainingUseTicks == (int) l);
			}
			var used = makeHurtBox(stack, user);
			if(world.isClientSide) {
				stack.getTag().putBoolean("isStarting", false);
				stack.getTag().putBoolean("isUsed", true);
			}
			if(user.tickCount % 15 == 0)
				user.swing(user.getUsedItemHand());
			if(!user.level().isClientSide && used > 0) {
				if(!this.tryUseGas(stack, (long) used)) {
					stack.getTag().putBoolean("activated", false);
					stack.getTag().remove("isStarting");
					stack.getTag().remove("isUsed");
				}
			}
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {

		var st = user.getItemInHand(hand);
		var comp = st.getOrCreateTag();
		if(!comp.getBoolean("activated") && this.getStoredGas(st) > 0) {
			world.playSound(null, user.getX(), user.getY(), user.getZ(), MSounds.BUTTON_CLICK, SoundSource.PLAYERS, 1, 0.5f + world.random.nextFloat());
			comp.putBoolean("activated", !comp.getBoolean("activated"));
			st.setTag(comp);
			user.getCooldowns().addCooldown(this, getWarmUpSpeed(user, st));
			return InteractionResultHolder.consume(st);
		} else if(this.getStoredGas(st) > 0) {
			user.startUsingItem(hand);
			return InteractionResultHolder.consume(st);
		} else
			return InteractionResultHolder.fail(st);
	}
}
