package com.diamssword.greenresurgence.render.environment.vignettes;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

public interface ItemVignetteRenderer {

	public default Vector3f getColor(Minecraft client, int layer) {
		return new Vector3f(1, 1, 1);
	}

	public default ItemStack getHeadStack() {
		return Minecraft.getInstance().player.getInventory().getArmor(3);
	}

	public default float getAlpha(Minecraft client, int layer) {
		return 1f;
	}

	public ResourceLocation[] getTextures();

	public default void render(GuiGraphics context, Entity entity) {

		Minecraft client = Minecraft.getInstance();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		var textures = getTextures();
		if(textures != null) {
			for(int i = 0; i < textures.length; i++) {
				var text = textures[i];
				RenderSystem.setShaderTexture(0, text);
				var col = getColor(client, i);
				RenderSystem.setShaderColor(col.x, col.y, col.z, getAlpha(client, i));

				context.blit(
						text,
						0, 0,
						0, 0,
						client.getWindow().getGuiScaledWidth(),
						client.getWindow().getGuiScaledHeight(),
						client.getWindow().getGuiScaledWidth(),
						client.getWindow().getGuiScaledHeight()
				);
			}
		}

		RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
		RenderSystem.disableBlend();
	}

	void tick(Minecraft client);
}
