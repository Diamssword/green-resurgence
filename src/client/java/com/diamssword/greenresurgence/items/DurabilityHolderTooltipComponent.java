package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.items.helpers.DurabilityStorageHelper;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class DurabilityHolderTooltipComponent extends BaseItemHolderTooltipComponent {
	private final Component text1;
	private final Component text2;

	public DurabilityHolderTooltipComponent(DurabilityStorageHelper.DurabilityHolderTooltipData data) {
		super(data.stacks());
		var filled = 0;
		for(ItemStack stack : inventory) {
			if(!stack.isEmpty())
				filled++;
		}
		text1 = Component.translatable("green_resurgence.gui.durability_holder.percent", (int) (data.percent() * 100) + "%");
		//text1 = Component.translatable("green_resurgence.gui.gas_holder.content", data.capacity() + "/" + data.max());
		if(data.allowedItems().length > 0) {
			MutableComponent literal = Component.literal("");
			literal.append(Component.translatable("green_resurgence.gui.gas_holder.allowed"));
			for(int i = 0; i < data.allowedItems().length; i++) {
				literal.append(data.allowedItems()[i].getName(new ItemStack(data.allowedItems()[i])));
				if(i < data.allowedItems().length - 1)
					literal.append(",");
			}
			text2 = literal;
		} else
			text2 = null;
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
