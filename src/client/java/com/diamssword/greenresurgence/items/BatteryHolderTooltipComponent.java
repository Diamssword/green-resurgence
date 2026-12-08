package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.items.helpers.BatteryStorageHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class BatteryHolderTooltipComponent extends BaseItemHolderTooltipComponent {
	public static final ResourceLocation TEXTURE = new ResourceLocation("green_resurgence", "textures/gui/slots/battery_bundle.png");
	private final Component text1;
	private final Component text2;

	public BatteryHolderTooltipComponent(BatteryStorageHelper.BatteryHolderTooltipData data) {
		super(data.stacks());
		var filled = 0;
		for(ItemStack stack : inventory) {
			if(!stack.isEmpty())
				filled++;
		}

		var tiers = data.min() == data.max() ? data.min().name() : data.min().name() + " - " + data.max().name();
		text1 = Component.translatable("green_resurgence.gui.battery_holder.content", filled + "/" + inventory.size());
		text2 = Component.translatable("green_resurgence.gui.battery_holder.required", tiers);
	}


	@Override
	public int getWidth(Font textRenderer) {
		var m = Math.max(textRenderer.width(text1), textRenderer.width(text2));
		return this.getColumns() * 18 + 4 + m;
	}


	@Override
	public void drawExtra(Font textRenderer, int x, int y, GuiGraphics context) {
		int i = this.getColumns();
		int j = this.getRows();
		int yc = (20 * j) / 2;
		context.drawString(textRenderer, text1, x + (i * 18) + 5, y + yc - 9, ChatFormatting.GRAY.getColor(), false);
		context.drawString(textRenderer, text2, x + (i * 18) + 5, y + yc + 3, ChatFormatting.GRAY.getColor(), false);
	}
}
