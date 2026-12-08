package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.items.helpers.ISecondaryDurabilityBar;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public abstract class DrawContextMixin {
	@Inject(at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphics;fill(Lnet/minecraft/client/renderer/RenderType;IIIII)V",
			ordinal = 1,
			shift = At.Shift.AFTER
	), method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V")
	public void updatePassengerPos(Font textRenderer, ItemStack stack, int x, int y, String countOverride, CallbackInfo ci) {
		if(stack.getItem() instanceof ISecondaryDurabilityBar sb) {
			if(sb.isSecondItemBarVisible(stack)) {
				int i = sb.getSecondItemBarStep(stack);
				int j = sb.getSecondItemBarColor(stack);
				int k = x + 2;
				int l = y + 11;
				((GuiGraphics) (Object) this).fill(RenderType.guiOverlay(), k, l, k + 13, l + 2, -16777216);
				((GuiGraphics) (Object) this).fill(RenderType.guiOverlay(), k, l, k + i, l + 1, j | 0xFF000000);
			}
		}

	}
}