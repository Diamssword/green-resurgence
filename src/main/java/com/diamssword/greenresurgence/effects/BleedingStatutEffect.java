package com.diamssword.greenresurgence.effects;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MParticles;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class BleedingStatutEffect extends MobEffect {
	public static final ResourceKey<DamageType> BLEEDING_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, GreenResurgence.asRessource("bleeding"));

	protected BleedingStatutEffect(MobEffectCategory category, int color) {
		super(category, color);
	}

	@Override
	public void applyEffectTick(LivingEntity entity, int amplifier) {
		var rand = entity.getRandom();
		if(rand.nextFloat() > 0.7) {
			entity.hurt(entity.damageSources().source(BLEEDING_DAMAGE), rand.nextFloat() + (amplifier * 0.1f));
			if(entity.level() instanceof ServerLevel sw) {
				sw.sendParticles(MParticles.BLOOD, entity.getX(), entity.getY(0.5f), entity.getZ(), 10 + rand.nextInt(10), 0, 0.0, 0, 0.01);
			}
		}

	}

	@Override
	public boolean isDurationEffectTick(int duration, int amplifier) {
		return duration % 20 == 0;
	}
}
