package com.diamssword.greenresurgence.items.equipment;

import com.diamssword.greenresurgence.entities.FlamePuddleEntity;
import com.diamssword.greenresurgence.systems.equipement.EffectLevel;
import com.diamssword.greenresurgence.systems.equipement.EquipmentEffects;
import java.util.Map;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EquipmentFlameThrower extends EquipmentGasZoneDamage {
	public EquipmentFlameThrower(String category, String subCategory, Map<String, EffectLevel> baseEffects, boolean emissive) {
		super(category, subCategory, baseEffects, emissive);
	}

	@Override
	public float getBoxDistance(LivingEntity user, ItemStack stack) {

		var mod = user.getTicksUsingItem() % 5;
		return super.getBoxDistance(user, stack) + mod;
	}

	@Override
	public void attackEntityClient(LivingEntity user, ItemStack stack, Entity target) {
		//	super.attackEntityClient(user, stack, target);
	}

	@Override
	public boolean attackEntity(LivingEntity user, ItemStack stack, Entity target) {
		var val = getEquipmentStack(stack).getEffects().getOrDefault(EquipmentEffects.ATTACK_DAMAGE, new EffectLevel(0f)).getLevel();
		target.setRemainingFireTicks((int) (val * 20));
		return !target.fireImmune();
	}

	@Override
	public void playUsingSound(LivingEntity user, ItemStack stack, boolean firstTick) {
		super.playUsingSound(user, stack, firstTick);
	}

	@Override
	public void performActionOnArea(ItemStack stack, LivingEntity user, AABB b) {
		if(user.level().isClientSide) {
			var vec = user.getViewVector(1.0F);
			for(int i = 0; i < 10; i++) {
				var x = b.minX + (user.getRandom().nextDouble() * b.getXsize());
				var y = b.minY + (user.getRandom().nextDouble() * b.getYsize());
				var z = b.minZ + (user.getRandom().nextDouble() * b.getZsize());
				if(i % 2 == 0)
					user.level().addParticle(ParticleTypes.FLAME, x, y, z, vec.x, vec.y, vec.z);
				else
					user.level().addParticle(ParticleTypes.SMALL_FLAME, x, y, z, -0.1f + (user.getRandom().nextDouble() * 0.2f), (user.getRandom().nextDouble() * 0.1f), -0.1f + (user.getRandom().nextDouble() * 0.2f));
			}
		} else if(user.tickCount % 20 == 0 && user.getTicksUsingItem() % 5 > 1) {
			var arr = new FlamePuddleEntity(user.level(), b.getCenter().x, b.getCenter().y, b.getCenter().z);
			user.level().addFreshEntity(arr);
		}
	}

	@Override
	public AABB createSelectionBox(Vec3 center, LivingEntity user, ItemStack stack) {
		double halfSize = 0.8;

		return new AABB(
				center.x - halfSize,
				center.y - halfSize,
				center.z - halfSize,
				center.x + halfSize,
				center.y + halfSize,
				center.z + halfSize
		);
	}
}
