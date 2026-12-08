package com.diamssword.greenresurgence.gui.character_sheet;

import com.diamssword.greenresurgence.utils.ColorUtils;
import io.wispforest.owo.mixin.ui.access.ClickableWidgetAccessor;
import io.wispforest.owo.ui.component.ButtonComponent;
import io.wispforest.owo.ui.core.OwoUIDrawContext;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class SkinButton extends ButtonComponent {
	private ResourceLocation icon;
	private boolean isSelected;

	protected SkinButton(Component message, Consumer<ButtonComponent> onPress) {
		super(message, onPress);
	}

	public ResourceLocation icon() {
		return icon;
	}

	public SkinButton icon(ResourceLocation icon) {
		this.icon = icon;
		return this;
	}

	public SkinButton selected(boolean isSelected) {
		this.isSelected = isSelected;
		return this;
	}

	public boolean selected() {
		return this.isSelected;
	}

	@Override
	public void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
		var bl = false;
		if(this.isSelected && !this.isHovered) {
			this.isHovered = true;
			bl = true;
		}
		this.renderer.draw((OwoUIDrawContext) context, this, delta);
		context.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		var border = 6;
		var m = Math.min(this.width, this.height);
		var x1 = (this.getX() + (this.width / 2)) - ((m - border) / 2);
		var y1 = (this.getY() + (this.height / 2)) - ((m - border) / 2);
		context.blit(this.icon, x1, y1, m - border, m - border, 0, 0, m, m, m, m);
		var textRenderer = Minecraft.getInstance().font;
		context.scale(0.5f, 0.5f, 0.5f);
		context.drawString(textRenderer, this.getMessage(), (int) (this.getX() + this.width / 2f - textRenderer.width(this.getMessage()) / 4f) * 2, (this.getY() + this.height - 5) * 2, ColorUtils.ORANGE, false);
		context.scale(2, 2, 2);
		var tooltip = ((ClickableWidgetAccessor) this).owo$getTooltip();
		if(this.isHovered && tooltip != null)
			context.renderTooltip(textRenderer, tooltip.toCharSequence(Minecraft.getInstance()), DefaultTooltipPositioner.INSTANCE, mouseX, mouseY);
		if(bl)
			this.isHovered = false;
	}
}
