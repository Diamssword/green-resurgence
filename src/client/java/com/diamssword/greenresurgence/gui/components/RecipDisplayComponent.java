package com.diamssword.greenresurgence.gui.components;

import com.diamssword.greenresurgence.gui.RessourceGuiHelper;
import com.diamssword.greenresurgence.systems.crafting.CraftingResult;
import com.diamssword.greenresurgence.systems.crafting.SimpleRecipe;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.mojang.blaze3d.systems.RenderSystem;
import io.wispforest.owo.ui.base.BaseComponent;
import io.wispforest.owo.ui.core.Color;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import io.wispforest.owo.ui.core.Sizing;
import io.wispforest.owo.ui.parsing.UIModel;
import org.jetbrains.annotations.Nullable;
import org.w3c.dom.Element;

import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

public class RecipDisplayComponent extends BaseComponent {
	private final int slotSize = 18;

	private SimpleRecipe recipe;
	private UniversalResource hovered;
	private CraftingResult result;
	private float time = 0;

	public void setCraftingStatus(CraftingResult status) {
		if(recipe != null)
			result = status;

	}

	public CraftingResult getStatus() {
		return this.result;
	}

	public SimpleRecipe getRecipe() {
		return recipe;
	}

	protected RecipDisplayComponent(Sizing size) {
		this.sizing(size);
	}

	public void setRecipe(SimpleRecipe recipe) {
		this.recipe = recipe;
	}


	@Override
	public boolean canFocus(FocusSource source) {
		return source == FocusSource.MOUSE_CLICK;
	}


	@Override
	public void applySizing() {
		super.applySizing();


	}

	@Override
	public boolean onMouseDown(double mouseX, double mouseY, int button) {
		return super.onMouseDown(mouseX, mouseY, button);
	}

	@Override
	public void draw(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
		if(!Screen.hasControlDown()) {
			this.time += delta;
		}
		var mc = Minecraft.getInstance();
		RenderSystem.enableDepthTest();

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		var matrices = context.pose();
		matrices.pushPose();
		matrices.translate(x, y, 0);
		if(recipe != null) {

			hovered = null;
			drawResource(recipe.result(mc.player), context, 6 + (this.width / 2), 3, true);
			if(mouseX - x >= 4 + (this.width / 2) - (slotSize) && mouseX - x < 4 + (this.width / 2) + (slotSize / 2) && mouseY - y >= 3 && mouseY - y <= 3 + slotSize * 2)
				hovered = recipe.result(mc.player);
			var ingrs = recipe.ingredients(mc.player);
			var mod = (this.width - 6) / slotSize;
			int h = (int) (slotSize * 2) - 6;
			for(int i = 0; i < ingrs.size(); i++) {
				var c = i % mod;
				var c1 = i / mod;
				drawResource(ingrs.get(i), context, 3 + (c * slotSize), h + 3 + c1 * slotSize, false);
				if(mouseX - x >= 3 + (c * slotSize) && mouseX - x < (3 + (c * slotSize)) + slotSize && mouseY - y >= h + 3 + c1 * slotSize && mouseY - y <= (h + 3 + c1 * slotSize) + slotSize)
					hovered = ingrs.get(i);
			}
		}
		RenderSystem.disableBlend();
		matrices.popPose();
	}

	protected void drawResource(UniversalResource resource, OwoUIDrawContext context, int x, int y, boolean big) {
		context.pose().pushPose();
		if(big) {
			context.pose().scale(2f, 2f, 2f);
			context.pose().translate(0, 0, 1);
			x = x / 4;
			y = y / 4;
		}
		var color = 16777215;
		if(result != null) {
			var b = result.stacks.get(resource);
			if(b != null)
				color = b ? Color.GREEN.argb() : Color.RED.argb();
		}
		RessourceGuiHelper.drawRessource(context, resource, x, y, time);
		RessourceGuiHelper.drawRessourceExtra(context, resource, x, y, time, color);
		context.pose().popPose();
	}

	public void drawTooltip(OwoUIDrawContext context, int mouseX, int mouseY, float partialTicks, float delta) {
		super.drawTooltip(context, mouseX, mouseY, partialTicks, delta);
		RessourceGuiHelper.drawTooltip(context, hovered, mouseX, mouseY, time);
	}

	public void drawItemInSlot(OwoUIDrawContext ctx, ItemStack stack, int x, int y, int color, @Nullable String countOverride) {
		var textRenderer = Minecraft.getInstance().font;
		if(!stack.isEmpty()) {
			ctx.pose().pushPose();
			if(stack.getCount() != 0 || countOverride != null) {
				String string = countOverride == null ? String.valueOf(stack.getCount()) : countOverride;
				ctx.pose().translate(0.0F, 0.0F, 200.0F);
				ctx.drawString(textRenderer, string, x + 19 - 2 - textRenderer.width(string), y + 6 + 3, color, true);
			}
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

	private boolean isOnTextField(double mouseX, double mouseY) {
		return mouseY < 10 && mouseX < this.width - 10;
	}

	@Override
	public boolean onMouseScroll(double mouseX, double mouseY, double amount) {
		return super.onMouseScroll(mouseX, mouseY, amount);
	}

	@Override
	public void parseProperties(UIModel model, Element element, Map<String, Element> children) {
		super.parseProperties(model, element, children);
	}
}
