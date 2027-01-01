package com.diamssword.greenresurgence.render.environment;

import com.diamssword.greenresurgence.particles.SporeParticleEffect;
import com.diamssword.greenresurgence.utils.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class InsideFogModifier extends FogModifier {
	public final Vector3f fog;
	public final Vector3f vignette;

	public InsideFogModifier(String type, CompoundTag tag) {
		super(Utils.boxFromNBT(tag.getCompound("box")), type, tag.getBoolean("bottom"));
		this.fog = Utils.vecFromNBT(tag.getCompound("fog"));
		this.vignette = Utils.vecFromNBT(tag.getCompound("vignette"));
	}

	public InsideFogModifier(Vector3f fog, Vector3f vignette, AABB box, String type, boolean strongAtBottom) {
		super(box, type, strongAtBottom);
		this.fog = fog;
		this.vignette = vignette;
	}


	@Override
	public Vector3f getFogColor(float intensity) {
		if(fadeInFrom != null) {
			var int1 = getIntensity(Minecraft.getInstance().player.position(), fadeInFrom.getBox(), fadeInFrom.strongAtBottom);
			var c1 = fadeInFrom.getFogColor(int1);
			float r = Mth.lerp(1f - intensity, fog.x, c1.x);
			float g = Mth.lerp(1f - intensity, fog.y, c1.y);
			float b = Mth.lerp(1f - intensity, fog.z, c1.z);
			return new Vector3f(r, g, b);
		}
		return fog;
	}

	@Override
	public Vector4f getVignetteColor(float intensity) {
		if(fadeInFrom != null) {
			var int1 = getIntensity(Minecraft.getInstance().player.position(), fadeInFrom.getBox(), fadeInFrom.strongAtBottom);
			var c1 = fadeInFrom.getVignetteColor(int1);
			float r = Mth.lerp(1f - intensity, vignette.x, c1.x);
			float g = Mth.lerp(1f - intensity, vignette.y, c1.y);
			float b = Mth.lerp(1f - intensity, vignette.z, c1.z);
			return new Vector4f(r, g, b, Math.min(1, int1 + intensity));
		}

		return new Vector4f(vignette.x, vignette.y, vignette.z, intensity);
	}

	@Override
	public void onDestroy() {


	}


	public float getIntensity(Vec3 pos, AABB box, boolean strongerAtBottom) {
		double dx = Math.min(pos.x - box.minX, box.maxX - pos.x);
		double dz = Math.min(pos.z - box.minZ, box.maxZ - pos.z);
		double distToEdge = Math.min(dx, dz);

		double maxDistance = Math.min(1.0, box.getSize() / 4);
		double intensity = distToEdge / maxDistance;
		intensity = Mth.clamp(intensity, 0.0, 1.0);
		intensity = intensity * intensity;
		if(strongerAtBottom) {
			double height = (pos.y - box.minY) / (box.maxY - box.minY);
			height = Mth.clamp(height, 0.0, 1.0);
			double yFactor = 1.0 - height;
			intensity *= yFactor;
		}
		return (float) intensity;
	}

	@Override
	public void insideZoneUpdate(long time, boolean isActiveZone) {
		var cl = Minecraft.getInstance();
		float intensity = getIntensity(cl.player.position(), getBox(), strongAtBottom);
		if(isActiveZone)
			spawnSporeParticles(cl, intensity);
	}

	public void outsideZoneUpdate(long time) {

	}

	private void spawnSporeParticles(Minecraft client, float intensity) {
		Vec3 pos = client.player.position();


		// scale spawn rate with intensity
		int count = 1 + (int) (intensity * 2); // tweak


		for(int i = 0; i < count; i++) {
			spawnSingleParticle(client, pos, intensity);
		}
	}

	private void spawnSingleParticle(Minecraft client, Vec3 center, float intensity) {
		double radius = 16.0; // spawn area

		double x = center.x + (client.level.random.nextDouble() - 0.5) * radius;
		double y = center.y + client.level.random.nextDouble() * 8.0; // slightly above ground
		double z = center.z + (client.level.random.nextDouble() - 0.5) * radius;
		// slow drifting motion
		double vx = (client.level.random.nextDouble() - 0.5) * 0.01;
		double vy = (client.level.random.nextDouble() - 0.5) * 0.01;
		double vz = (client.level.random.nextDouble() - 0.5) * 0.01;

		client.level.addParticle(
				new SporeParticleEffect(new Vector4f(getFogColor(intensity), 1f), 0.1f), // temporary, replace later
				x, y, z,
				vx, vy, vz
		);
	}
}
