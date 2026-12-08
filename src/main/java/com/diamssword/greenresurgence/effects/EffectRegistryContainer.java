package com.diamssword.greenresurgence.effects;

import io.wispforest.owo.registration.reflect.AutoRegistryContainer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;

public interface EffectRegistryContainer extends AutoRegistryContainer<MobEffect> {
	@Override
	default Registry<MobEffect> getRegistry() {
		return BuiltInRegistries.MOB_EFFECT;
	}

	@Override
	default Class<MobEffect> getTargetFieldType() {
		return MobEffect.class;
	}
}
