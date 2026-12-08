package com.diamssword.greenresurgence.particles;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.ParticleGroup;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;

@Environment(EnvType.CLIENT)
public class SporeParticle extends TextureSheetParticle {
	private static final RandomSource RANDOM = RandomSource.create();
	private static Vec3 windVelocity = Vec3.ZERO;
	private static int windTicks = 0;


	SporeParticle(ClientLevel world, SpriteSet spriteProvider, double x, double y, double z) {
		super(world, x, y - 0.125, z);
		this.setSize(0.01F, 0.01F);
		this.pickSprite(spriteProvider);
		this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.2F);
		this.lifetime = (int) (16.0 / (Math.random() * 0.8 + 0.2));
		this.hasPhysics = true;
		this.friction = 1.0F;
		this.gravity = 0.0F;

	}

	SporeParticle(ClientLevel world, SpriteSet spriteProvider, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
		super(world, x, y - 0.125, z, velocityX, velocityY, velocityZ);
		this.setSize(0.01F, 0.01F);
		this.pickSprite(spriteProvider);
		this.quadSize = this.quadSize * (this.random.nextFloat() * 0.6F + 0.6F);
		this.lifetime = (int) (16.0 / (Math.random() * 0.8 + 0.2));
		this.hasPhysics = true;
		this.friction = 1.0F;
		this.gravity = 0.0F;
	}

	private static void startWindBurst() {
		windTicks = 100 + RANDOM.nextInt(100);

		// Random direction
		Vec3 dir = new Vec3(
				RANDOM.nextDouble() - 0.5,
				(RANDOM.nextDouble() - 0.5) * 0.2, // weaker vertical
				RANDOM.nextDouble() - 0.5
		).normalize();

		double strength = 0.03 + RANDOM.nextDouble() * 0.2;
		windVelocity = new Vec3(dir.x * strength, dir.y * strength, dir.z * strength);
	}

	public static void globalWindTick() {
		if(windTicks <= 0 && RANDOM.nextInt(500) == 0) {

			startWindBurst();
		} else if(windTicks > 0) {
			windTicks--;
			if(windTicks == 0)
				windVelocity = Vec3.ZERO;
			else if(windTicks < 80) {
				windVelocity = windVelocity.scale((windTicks / 80d));
			}

		}
	}

	@Override
	public void tick() {
		super.tick();

		// Update global wind timer
		if(windTicks > 0) {
			this.onGround = false;
			move(windVelocity.x, windVelocity.y, windVelocity.z);
		}
		
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
	}

	@Environment(EnvType.CLIENT)
	public static class CrimsonSporeFactory implements ParticleProvider<SporeParticleEffect> {
		private final SpriteSet spriteProvider;

		public CrimsonSporeFactory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SporeParticleEffect defaultParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i) {
			RandomSource random = clientWorld.random;
			double j = random.nextGaussian() * 1.0E-6F;
			double k = random.nextGaussian() * 1.0E-4F;
			double l = random.nextGaussian() * 1.0E-6F;
			SporeParticle sporeParticle = new SporeParticle(clientWorld, this.spriteProvider, d, e, f, j, k, l);
			sporeParticle.setColor(0.9F, 0.4F, 0.5F);
			return sporeParticle;
		}
	}

	@Environment(EnvType.CLIENT)
	public static class SporeBlossomAirFactory implements ParticleProvider<SporeParticleEffect> {
		private final SpriteSet spriteProvider;

		public SporeBlossomAirFactory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SporeParticleEffect defaultParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i) {
			SporeParticle sporeParticle = new SporeParticle(clientWorld, this.spriteProvider, d, e, f, 0.0, -0.8F, 0.0) {
				@Override
				public Optional<ParticleGroup> getParticleGroup() {
					return Optional.of(ParticleGroup.SPORE_BLOSSOM);
				}
			};
			sporeParticle.lifetime = Mth.randomBetweenInclusive(clientWorld.random, 500, 800);
			sporeParticle.gravity = 0.0001F;
			sporeParticle.setColor(defaultParticleType.color.x, defaultParticleType.color.y, defaultParticleType.color.z);
			sporeParticle.alpha = defaultParticleType.color.w;
			sporeParticle.quadSize = defaultParticleType.scale;
			return sporeParticle;
		}
	}

	@Environment(EnvType.CLIENT)
	public static class UnderwaterFactory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public UnderwaterFactory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType defaultParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i) {
			SporeParticle sporeParticle = new SporeParticle(clientWorld, this.spriteProvider, d, e, f);
			sporeParticle.setColor(0.4F, 0.4F, 0.7F);
			return sporeParticle;
		}
	}

	@Environment(EnvType.CLIENT)
	public static class WarpedSporeFactory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public WarpedSporeFactory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		public Particle createParticle(SimpleParticleType defaultParticleType, ClientLevel clientWorld, double d, double e, double f, double g, double h, double i) {
			double j = clientWorld.random.nextFloat() * -1.9 * clientWorld.random.nextFloat() * 0.1;
			SporeParticle sporeParticle = new SporeParticle(clientWorld, this.spriteProvider, d, e, f, 0.0, j, 0.0);
			sporeParticle.setColor(0.1F, 0.1F, 0.3F);
			sporeParticle.setSize(0.001F, 0.001F);
			return sporeParticle;
		}
	}
}
