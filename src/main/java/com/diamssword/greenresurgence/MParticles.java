package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.particles.SporeParticleEffect;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import java.util.function.Function;

public class MParticles {

	public static final ParticleType<SporeParticleEffect> AIR_SPORE = register("air_spore", false, SporeParticleEffect.PARAMETERS_FACTORY, f -> SporeParticleEffect.CODEC);
	public static final SimpleParticleType BLOOD = register("blood");

	private static SimpleParticleType register(String name) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, GreenResurgence.asRessource(name), FabricParticleTypes.simple());
	}

	private static <T extends net.minecraft.core.particles.ParticleOptions> ParticleType<T> register(String name, ParticleOptions.Deserializer<T> factory) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, GreenResurgence.asRessource(name), FabricParticleTypes.complex(factory));
	}

	private static <T extends ParticleOptions> ParticleType<T> register(String name, boolean alwaysShow, ParticleOptions.Deserializer<T> factory, Function<ParticleType<T>, Codec<T>> codecGetter) {
		return Registry.register(BuiltInRegistries.PARTICLE_TYPE, GreenResurgence.asRessource(name), new ParticleType<T>(alwaysShow, factory) {
			@Override
			public Codec<T> codec() {
				return codecGetter.apply(this);
			}
		});
	}

	public static void init() {

	}

}
