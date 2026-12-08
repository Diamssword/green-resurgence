package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.render.CustomFont;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.font.FontManager;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class ClientMixin {

	@Shadow
	public LocalPlayer player;

	@Redirect(at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;isHotbarSlot(I)Z"), method = "pickBlock")
	private boolean doItemPick(int slot) {
		return slot >= 0 && slot < CustomPlayerInventory.getHotbarSlotCount(player);
	}

	@Inject(at = @At("TAIL"), method = "handleKeybinds")
	private void onInputHandle(CallbackInfo ci) {
		var inv = player.getInventory();
		var max = CustomPlayerInventory.getHotbarSlotCount(player);
		if (inv.selected >= max)
			inv.selected = max - 1;
	}

	@Final
	@Shadow
	private FontManager fontManager;

	public FontManager getFontManager() {
		return fontManager;
	}

	@Inject(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;selectMainFont(Z)V", shift = At.Shift.AFTER))
	private void createTTFRenderer(GameConfig args, CallbackInfo ci) {
		CustomFont.initTextRenderer();
	}
}
