package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.gui.hud.LootPopupAnimation;
import com.diamssword.greenresurgence.systems.lootables.ClientLootedData;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public final class LootedPacketsClient {
	private LootedPacketsClient() {
	}

	public static void init() {
		Channels.MAIN.registerClientbound(LootedPackets.ChunkSync.class,
				(message, context) -> ClientLootedData.applyChunk(message));
		Channels.MAIN.registerClientbound(LootedPackets.Progress.class,
				(message, context) -> ClientLootedData.setProgress(message.pos(), message.durability()));
		Channels.MAIN.registerClientbound(LootedPackets.Remove.class,
				(message, context) -> ClientLootedData.remove(message.pos()));
		Channels.MAIN.registerClientbound(LootedPackets.LootPopup.class,
				(message, context) -> LootPopupAnimation.play(message.stacks()));

		ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) ->
				ClientLootedData.clearChunk(chunk.getPos().toLong()));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) ->
				ClientLootedData.clearAll());
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
				ClientLootedData.clearAll());
		ClientTickEvents.END_CLIENT_TICK.register(client ->
				ClientLootedData.checkLevel(client.level));
	}
}
