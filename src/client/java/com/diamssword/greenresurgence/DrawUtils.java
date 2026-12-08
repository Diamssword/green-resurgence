package com.diamssword.greenresurgence;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public class DrawUtils {
	public static void drawTexture(GuiGraphics ctx,
								   ResourceLocation texture, float x, float y, float width, float height, float u, float v, float regionWidth, float regionHeight, int textureWidth, int textureHeight
	) {
		drawTexturedQuad(ctx, texture, x, x + width, y, y + height, 0, (u + 0.0F) / (float) textureWidth,
				(u + regionWidth) / (float) textureWidth,
				(v + 0.0F) / (float) textureHeight,
				(v + regionHeight) / (float) textureHeight);
	}

	static void drawTexturedQuad(GuiGraphics ctx, ResourceLocation texture, float x1, float x2, float y1, float y2, int z, float u1, float u2, float v1, float v2) {
		RenderSystem.setShaderTexture(0, texture);
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		Matrix4f matrix4f = ctx.pose().last().pose();
		BufferBuilder bufferBuilder = Tesselator.getInstance().getBuilder();
		bufferBuilder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		bufferBuilder.vertex(matrix4f, x1, y1, (float) z).uv(u1, v1).endVertex();
		bufferBuilder.vertex(matrix4f, x1, y2, (float) z).uv(u1, v2).endVertex();
		bufferBuilder.vertex(matrix4f, x2, y2, (float) z).uv(u2, v2).endVertex();
		bufferBuilder.vertex(matrix4f, x2, y1, (float) z).uv(u2, v1).endVertex();
		BufferUploader.drawWithShader(bufferBuilder.end());
	}

	public static void drawTexturedQuadWithColor(
			GuiGraphics context,
			ResourceLocation texture,
			float x, float y, float width, float height,
			float u, float v, float regionWidth, float regionHeight,
			float textureWidth, float textureHeight,
			int r,
			int g,
			int b,
			int a
	) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
		RenderSystem.setShaderTexture(0, texture);

		var matrices = context.pose();
		var matrix = matrices.last().pose();

		var buffer = Tesselator.getInstance().getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);


		buffer.vertex(matrix, x, y + height, 0)
				.uv((float) u / textureWidth, (float) (v + regionHeight) / textureHeight)
				.color(r, g, b, a).endVertex();

		buffer.vertex(matrix, x + width, y + height, 0)
				.uv((float) (u + regionWidth) / textureWidth, (float) (v + regionHeight) / textureHeight)
				.color(r, g, b, a).endVertex();

		buffer.vertex(matrix, x + width, y, 0)
				.uv((float) (u + regionWidth) / textureWidth, (float) v / textureHeight)
				.color(r, g, b, a).endVertex();

		buffer.vertex(matrix, x, y, 0)
				.uv((float) u / textureWidth, (float) v / textureHeight)
				.color(r, g, b, a).endVertex();

		Tesselator.getInstance().end();
	}

	public static void drawTexturedQuadWithAlpha(
			GuiGraphics context,
			ResourceLocation texture,
			float x, float y, float width, float height,
			float u, float v, float regionWidth, float regionHeight,
			float textureWidth, float textureHeight,
			float alpha
	) {
		drawTexturedQuadWithColor(context, texture, x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight, 255, 255, 255, Math.round(Math.max(0f, Math.min(1f, alpha)) * 255f));
	}

	public static void renderHotbarItem(Minecraft client, OwoUIDrawContext context, int x, int y, float delta, Player player, ItemStack stack, int seed) {
		if(!stack.isEmpty()) {
			float g = (float) stack.getPopTime() - delta;
			if(g > 0.0F) {
				float h = 1.0F + g / 5.0F;
				context.pose().pushPose();
				context.pose().translate((float) (x + 8), (float) (y + 12), 0.0F);
				context.pose().scale(1.0F / h, (h + 1.0F) / 2.0F, 1.0F);
				context.pose().translate((float) (-(x + 8)), (float) (-(y + 12)), 0.0F);
			}

			context.renderItem(player, stack, x, y, seed);
			if(g > 0.0F) {
				context.pose().popPose();
			}

			context.renderItemDecorations(client.font, stack, x, y);
		}
	}

	public static int colorDarken(int color, float factor) {
		factor = Math.max(0f, Math.min(1f, 1 - factor)); // 0 = black, 1 = unchanged

		int a = (color >>> 24) & 0xFF;
		int r = (int) (((color >>> 16) & 0xFF) * factor);
		int g = (int) (((color >>> 8) & 0xFF) * factor);
		int b = (int) ((color & 0xFF) * factor);

		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	public static int colorLighten(int color, float factor) {
		factor = Math.max(0f, Math.min(1f, factor)); // 0 = unchanged, 1 = white

		int a = (color >>> 24) & 0xFF;
		int r = (color >>> 16) & 0xFF;
		int g = (color >>> 8) & 0xFF;
		int b = color & 0xFF;

		r += (int) ((255 - r) * factor);
		g += (int) ((255 - g) * factor);
		b += (int) ((255 - b) * factor);

		return (a << 24) | (r << 16) | (g << 8) | b;
	}

	public static int GREEN = 0x3F5427;
	public static int GRAY_GREEN = 0x384239;
	public static int ORANGE = 0xbb7d25;
	public static int WHITE = 0xe5e5e5;

	public static int whithAlpha(int rgb, int alpha) {
		return (alpha << 24) | rgb;
	}

}
