package com.diamssword.greenresurgence.render.environment;

import com.diamssword.greenresurgence.GreenResurgence;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector4f;

public abstract class FogModifier extends BaseEnvironmentArea {
	public boolean strongAtBottom;
	public FogModifier fadeInFrom;

	public FogModifier(AABB box, String type, boolean strongAtBottom) {
		super(box, type);
		this.strongAtBottom = strongAtBottom;
	}

	public void setSecondFog(FogModifier parentFog) {
		this.fadeInFrom = parentFog;
	}

	public abstract Vector3f getFogColor(float intensity);

	public abstract Vector4f getVignetteColor(float intensity);


	public Vec3 modifySky(Vec3 cameraPos, float tickDelta, Vec3 colorIn) {
		float intensity = getIntensity(cameraPos, getBox(), strongAtBottom);
		var col = getFogColor(intensity);
		float r = (float) Mth.lerp(1f - intensity, col.x, colorIn.x);
		float g = (float) Mth.lerp(1f - intensity, col.y, colorIn.y);
		float b = (float) Mth.lerp(1f - intensity, col.z, colorIn.z);
		return new Vec3(r, g, b);
	}

	public void vignetteRender(GuiGraphics context, Entity entity) {
		double intensity = getIntensity(entity.position(), getBox(), strongAtBottom);
		Minecraft client = Minecraft.getInstance();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderTexture(0, GreenResurgence.asRessource("textures/gui/fog_vignette.png"));
		var col = getVignetteColor((float) intensity);

		RenderSystem.setShaderColor(col.x, col.y, col.z, col.w);

		context.blit(
				GreenResurgence.asRessource("textures/gui/fog_vignette.png"),
				0, 0,
				0, 0,
				client.getWindow().getGuiScaledWidth(),
				client.getWindow().getGuiScaledHeight(),
				client.getWindow().getGuiScaledWidth(),
				client.getWindow().getGuiScaledHeight()
		);

		RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
		RenderSystem.disableBlend();
	}

	public void effectRender(Camera camera, float tickDelta, ClientLevel world, int viewDistance, float skyDarkness, float red, float green, float blue) {

	}

	public void fogRender(Camera camera, FogRenderer.FogMode fogType, float viewDistance, boolean thickFog, float tickDelta, float red, float green, float blue) {
		if(fogType == FogRenderer.FogMode.FOG_SKY)
			return;
		float base;
		float baseEnd;
		if(thickFog) {
			base = viewDistance * 0.05f;
			baseEnd = Math.min(viewDistance, 192.0F) * 0.5F;
		} else {
			float f = Mth.clamp(viewDistance / 10.0F, 4.0F, 64.0F);
			base = viewDistance - f;
			baseEnd = viewDistance;
		}
		float intensity = getIntensity(camera.getPosition(), getBox(), strongAtBottom);
		RenderSystem.setShaderFogShape(FogShape.CYLINDER);  // starts close
		RenderSystem.setShaderFogStart(Mth.lerp(intensity, base, -8f));  // starts close
		RenderSystem.setShaderFogEnd(Mth.lerp(intensity, baseEnd, 96f));  // starts close
		//RenderSystem.setShaderFogEnd(100.0f);    // fades out far
		var col = getFogColor(intensity);
		float r = Mth.lerp(1f - intensity, col.x, red);
		float g = Mth.lerp(1f - intensity, col.y, green);
		float b = Mth.lerp(1f - intensity, col.z, blue);
		float brightness = (red + green + blue) / 3.0f;
		r = r * brightness;
		g = g * brightness;
		b = b * brightness;
		RenderSystem.setShaderFogColor(r, g, b);
	}

	public static float getIntensity(Vec3 pos, AABB box, boolean strongerAtBottom) {
		double dx = Math.min(pos.x - box.minX, box.maxX - pos.x);
		double dz = Math.min(pos.z - box.minZ, box.maxZ - pos.z);
		double distToEdge = Math.min(dx, dz);

		double maxDistance = Math.min(20.0, box.getSize() / 4);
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
}
