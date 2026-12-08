package com.diamssword.greenresurgence.particles;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class BloodParticle extends TextureSheetParticle {
	private static final RandomSource RANDOM = RandomSource.create();
	private boolean landed = false;


	BloodParticle(ClientLevel world, SpriteSet spriteProvider, double x, double y, double z) {
		super(world, x, y - 0.125, z);
		this.setSize(0.01F, 0.01F);
		this.pickSprite(spriteProvider);
		this.quadSize = this.quadSize * (this.random.nextFloat() * 1.2f);
		this.lifetime = 200 + RANDOM.nextInt(100);
		this.hasPhysics = true;
		this.friction = 0.97F;
		this.gravity = 0.18F;
		float r = 0.45F + random.nextFloat() * 0.15F;
		setColor(r, 0.02F, 0.02F);
	}

	BloodParticle(ClientLevel world, SpriteSet spriteProvider, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
		super(world, x, y - 0.125, z, velocityX, velocityY, velocityZ);
		this.setSize(0.01F, 0.01F);
		this.pickSprite(spriteProvider);
		this.quadSize = this.quadSize * (this.random.nextFloat() * 1.2f);
		//this.scale = this.scale * (this.random.nextFloat() * 0.6F + 0.2F);
		this.lifetime = 200 + RANDOM.nextInt(100);
		this.hasPhysics = true;
		this.friction = 0.97F;
		this.gravity = 0.18F;
		float r = 0.45F + random.nextFloat() * 0.15F;
		setColor(r, 0.02F, 0.02F);
	}

	@Override
	public void render(VertexConsumer vertexConsumer, Camera camera, float tickDelta) {
		//	if(!onGround)
		super.render(vertexConsumer, camera, tickDelta);
		//	else
		//		buildFlatGeometry(vertexConsumer, camera, tickDelta);
	}

	public void buildFlatGeometry(VertexConsumer vertexConsumer, Camera camera, float tickDelta) {
		Vec3 cameraPos = camera.getPosition();

		float x = (float) (Mth.lerp(tickDelta, this.xo, this.x) - cameraPos.x);
		float y = (float) (Mth.lerp(tickDelta, this.yo, this.y) - cameraPos.y);
		float z = (float) (Mth.lerp(tickDelta, this.zo, this.z) - cameraPos.z);

		float s = this.getQuadSize(tickDelta);

		float minU = this.getU0();
		float maxU = this.getU1();
		float minV = this.getV0();
		float maxV = this.getV1();

		int light = this.getLightColor(tickDelta);

		// Quad parallel to the ground (XZ plane)
		vertexConsumer.vertex(x - s, y, z - s)
				.uv(minU, maxV)
				.color(rCol, gCol, bCol, alpha)
				.uv2(light);

		vertexConsumer.vertex(x - s, y, z + s)
				.uv(minU, minV)
				.color(rCol, gCol, bCol, alpha)
				.uv2(light);

		vertexConsumer.vertex(x + s, y, z + s)
				.uv(maxU, minV)
				.color(rCol, gCol, bCol, alpha)
				.uv2(light);

		vertexConsumer.vertex(x + s, y, z - s)
				.uv(maxU, maxV)
				.color(rCol, gCol, bCol, alpha)
				.uv2(light);
	}

	@Override
	public void tick() {
		super.tick();
		if(!onGround) {
			move(xd, yd, zd);
		} else if(!landed) {
			landed = true;
			// stop immediately
			xd = 0;
			yd = 0;
			zd = 0;
			y += 0.01f;
			//gravityStrength = 0;
			// optional slight shrink
			//scale *= 0.995F;
			//	angle = random.nextFloat() * 360F;
			quadSize *= 1.5F;
		}
		if(age > lifetime - 30) {
			alpha = (lifetime - age) / 30F;
		}
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
	}

	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet spriteProvider;

		public Factory(SpriteSet spriteProvider) {
			this.spriteProvider = spriteProvider;
		}

		@Override
		public @Nullable Particle createParticle(SimpleParticleType parameters, ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ) {
			var bl = new BloodParticle(world, spriteProvider, x, y, z);
			bl.setParticleSpeed(velocityX, velocityY, velocityZ);
			return bl;
		}
	}
}
