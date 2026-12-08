package com.diamssword.greenresurgence.gui;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class RessourceGuiHelper {
	public static final ResourceLocation ENERGY_TEXTURE = GreenResurgence.asRessource("textures/gui/energy.png");

	public static void drawTooltip(OwoUIDrawContext context, UniversalResource resource, int mouseX, int mouseY, float time) {

		if(resource != null) {
			var client = Minecraft.getInstance();

			if(resource.getType().isItem) {
				if(resource.getType() == UniversalResource.Type.itemtag) {
					var st = resource.getCurrentItem(time);
					var lines = Screen.getTooltipFromItem(client, st);
					lines.add(Component.translatable("gui.green_resurgence.tootltip.ingredient.accept_tag", "#" + resource.getID()).withStyle(ChatFormatting.GRAY));
					context.renderTooltip(client.font, lines, st.getTooltipImage(), mouseX, mouseY);
				} else
					context.renderTooltip(client.font, resource.getCurrentItem(time), mouseX, mouseY);

			} else {
				var ls = new ArrayList<>(List.of(ClientTooltipComponent.create(resource.getName(time).getVisualOrderText())));
				if(resource.getType() == UniversalResource.Type.fluidtag)
					ls.add(ClientTooltipComponent.create(Component.translatable("gui.green_resurgence.tootltip.ingredient.accept_tag", "#" + resource.getID()).withStyle(ChatFormatting.GRAY).getVisualOrderText()));
				context.drawTooltip(client.font, mouseX, mouseY, ls);
			}
		}
	}

	public static void drawRessource(OwoUIDrawContext context, UniversalResource resource, int x, int y, float time) {

		if(resource != null) {
			if(resource.getType().isItem) {
				context.renderItem(resource.getCurrentItem(time), x, y);
			} else if(resource.getType().isFluid) {
				resource.getCurrentFluid(time).ifPresent(f -> {
					var rend = FluidRenderHandlerRegistry.INSTANCE.get(f);
					if(rend != null) {
						var sprites = rend.getFluidSprites(null, null, f.defaultFluidState());
						var col = rend.getFluidColor(null, null, f.defaultFluidState());
						var col1 = Color.ofRgb(col);
						if(sprites.length > 0)
							context.blit(x, y, 1, 16, 16, sprites[0], col1.red(), col1.green(), col1.blue(), 1);
					}
				});
			} else {
				context.blit(ENERGY_TEXTURE, x, y, 0, 0, 16, 16, 16, 16);
			}
		}
	}

	public static void drawRessourceExtra(GuiGraphics ctx, UniversalResource resource, int x, int y, float time, int color) {
		if(resource != null) {
			if(resource.getType().isItem) {
				drawItemCountData(ctx, resource.getCurrentItem(time), x, y, color);
			}
			var textRenderer = Minecraft.getInstance().font;
			ctx.pose().pushPose();
			//ctx.getMatrices().translate(0.0F, 0.0F, 200.0F);
			var str = getCountDisplay(resource.getAmount(), resource.getType().isFluid);
			ctx.pose().translate((x + 19 - 2 - textRenderer.width(str)), y + 8, 180f);
			if(str.length() > 4) {
				ctx.pose().scale(0.5f, 0.5f, 1f);
				ctx.pose().translate(14 + (textRenderer.width(str) / 2f), 10, 100f);
			} else if(str.length() > 2) {
				ctx.pose().scale(0.5f, 0.5f, 1f);
				ctx.pose().translate(9 + (textRenderer.width(str) / 2f), 10, 80f);
			}
			ctx.drawString(textRenderer, str, 0, 0, color, true);
			ctx.pose().popPose();
		}
	}

	public static String getCountDisplay(int count, boolean fluid) {
		if(count < 1000 && !fluid)
			return count + "";
		else if(count < 1000)
			return count + "mB";
		String[] unites = {"", "K", "M", "G", "T"};
		String[] unitesB = {"mB", "B"};
		int i = 0;
		double d = count;
		while(d > 1000 && i < (fluid ? unitesB.length : unites.length) - 1) {
			d /= 1000;
			i++;
		}
		return String.format("%.1f%s", d, fluid ? unitesB[i] : unites[i]);
	}

	public static void drawItemCountData(GuiGraphics ctx, ItemStack stack, int x, int y, int color) {
		if(!stack.isEmpty()) {
			ctx.pose().pushPose();
			int k;
			int l;
			if(stack.isBarVisible()) {
				int i = stack.getBarWidth();
				int j = stack.getBarColor();
				k = x + 2;
				l = y + 13;
				ctx.fill(RenderType.guiOverlay(), k, l, k + 13, l + 2, -16777216);
				ctx.fill(RenderType.guiOverlay(), k, l, k + i, l + 1, j | -16777216);
			}

			LocalPlayer clientPlayerEntity = Minecraft.getInstance().player;
			float f = clientPlayerEntity == null ? 0.0F : clientPlayerEntity.getCooldowns().getCooldownPercent(stack.getItem(), Minecraft.getInstance().getFrameTime());
			if(f > 0.0F) {
				k = y + Mth.floor(16.0F * (1.0F - f));
				l = k + Mth.ceil(16.0F * f);
				ctx.fill(RenderType.guiOverlay(), x, k, x + 16, l, Integer.MAX_VALUE);
			}

			ctx.pose().popPose();
		}
	}
}
