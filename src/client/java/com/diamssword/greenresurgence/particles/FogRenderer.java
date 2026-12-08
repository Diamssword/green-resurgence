package com.diamssword.greenresurgence.particles;

import com.diamssword.greenresurgence.GreenResurgence;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FogRenderer {
	private static final ResourceLocation FOG_TEXTURE = GreenResurgence.asRessource("textures/particle/fog.png");
	private static List<FogArea> areas = Collections.synchronizedList(new ArrayList<>());

	public static void addArea(FogArea area) {
		areas.add(area);
	}

	public static class FogLayer {
		Vector3d position;
		Vector3f velocity;
		Vector3f color;
		float alpha;
		float scale;
		float seed;
		int age;
		int maxAge;

		public FogLayer(Vector3f color, float alpha, Vector3d position, Vector3f velocity, float scale, float seed, int maxAge) {
			this.position = position;
			this.velocity = velocity;
			this.scale = scale;
			this.seed = seed;
			this.age = 0;
			this.maxAge = maxAge;
			this.color = color;
			this.alpha = alpha;
		}

		public FogLayer(Vector4f color, Vector3d position, Vector3f velocity, float scale, float seed, int maxAge) {
			this.position = position;
			this.velocity = velocity;
			this.scale = scale;
			this.seed = seed;
			this.age = 0;
			this.maxAge = maxAge;
			this.color = new Vector3f(color.x, color.y, color.z);
			this.alpha = color.w;
		}
	}

	public static void render(WorldRenderContext context) {
		if(Minecraft.getInstance().level != null) {
			render(context, Minecraft.getInstance().options.getEffectiveRenderDistance() * 16);
		}
	}

	public static void updateFog(ClientLevel clientWorld) {
		var ls = new ArrayList<FogArea>();
		for(FogArea area : areas) {
			if(area.isDead())
				ls.add(area);
			area.tick(clientWorld);
		}
		areas.removeAll(ls);
		SporeParticle.globalWindTick();

	}

	public static void render(WorldRenderContext ctx, double maxDist) {
		Camera camera = ctx.camera();
		PoseStack matrices = ctx.matrixStack();

		Vec3 camPos = camera.getPosition();

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.depthMask(false);
		RenderSystem.enableDepthTest();
		RenderSystem.depthFunc(GL11.GL_LEQUAL);
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, FOG_TEXTURE);


		BufferBuilder buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
		for(FogArea area : areas) {
			if(camPos.distanceTo(new Vec3(area.getArea().minX, area.getArea().minY, area.getArea().minZ)) < maxDist || camPos.distanceTo(new Vec3(area.getArea().maxX, area.getArea().maxY, area.getArea().maxZ)) < maxDist) {

				for(FogLayer layer : area.getLayers0()) {
					var dist = camPos.distanceTo(new Vec3(layer.position.x, layer.position.y, layer.position.z));
					matrices.pushPose();
					matrices.translate(
							layer.position.x - camPos.x,
							layer.position.y - camPos.y,
							layer.position.z - camPos.z
					);
					matrices.mulPose(camera.rotation());

					Matrix4f mat = matrices.last().pose();

					float size = layer.scale;
					float density = layer.alpha;
					if(layer.age < 40) {
						var f = layer.age / 40f;
						density = layer.alpha * f;
					} else if(layer.age > layer.maxAge - 40) {
						var f = (layer.maxAge - layer.age) / 40f;
						density = layer.alpha * f;
					}
					float fade = Mth.clamp((float) (dist / (layer.scale * 2)), 0f, 1f);
					density *= fade;
					drawSoftQuad(buffer, mat, size, density, layer.color, 0, 0);
					matrices.popPose();
				}
				for(FogLayer layer : area.getLayers1()) {
					matrices.pushPose();
					matrices.translate(
							layer.position.x - camPos.x,
							layer.position.y - camPos.y,
							layer.position.z - camPos.z
					);
					matrices.mulPose(camera.rotation());

					Matrix4f mat = matrices.last().pose();
					var dist = camPos.distanceTo(new Vec3(layer.position.x, layer.position.y, layer.position.z));
					float size = layer.scale;
					float density = layer.alpha;
					if(layer.age < 40) {
						var f = layer.age / 40f;
						density = layer.alpha * f;
					} else if(layer.age > layer.maxAge - 40) {
						var f = (layer.maxAge - layer.age) / 40f;
						density = layer.alpha * f;
					}
					float fade = Mth.clamp((float) (dist / (layer.scale * 2)), 0f, 1f);
					density *= fade;
					drawSoftQuad(buffer, mat, size, density, layer.color, 0, 0);
					matrices.popPose();
				}
			}
		}
		Tesselator.getInstance().end();
		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
	}

	private static void drawSoftQuad(BufferBuilder buffer, Matrix4f matrix, float size, float alpha, Vector3f color, float uOff, float vOff) {
		float r = color.x;
		float g = color.y;
		float b = color.z;
		buffer.vertex(matrix, -size, -size, 0).uv(0 + uOff, 0 + vOff).color(r, g, b, alpha).endVertex();
		buffer.vertex(matrix, -size, size, 0).uv(0 + uOff, 1 + vOff).color(r, g, b, alpha).endVertex();
		buffer.vertex(matrix, size, size, 0).uv(1 + uOff, 1 + vOff).color(r, g, b, alpha).endVertex();
		buffer.vertex(matrix, size, -size, 0).uv(1 + uOff, 0 + vOff).color(r, g, b, alpha).endVertex();
	}
}
