package com.diamssword.greenresurgence.mixin.client;

import com.diamssword.greenresurgence.gui.hud.CustomHud;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public class TakeItemEntityMixin {
	@Inject(method = "handleTakeItemEntity", at = @At("HEAD"), order = 100000)
	private void gr$onTakeItem(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if(!mc.isSameThread())
			return;
		ClientLevel level = mc.level;
		if(level == null || mc.player == null)
			return;

		// The packet's player id may be null if the collector is the local player.
		Entity collector = level.getEntity(packet.getPlayerId());
		if(collector != null && collector != mc.player)
			return;

		if(!(level.getEntity(packet.getItemId()) instanceof ItemEntity itemEntity))
			return; // experience orbs, etc.

		ItemStack stack = itemEntity.getItem();
		//int amount = packet.getAmount();
		CustomHud.addItemToList(stack);
		// feed.addItem(stack, amount);
	}
}