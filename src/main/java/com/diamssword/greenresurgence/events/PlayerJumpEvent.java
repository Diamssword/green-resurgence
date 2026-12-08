package com.diamssword.greenresurgence.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.server.level.ServerPlayer;

public interface PlayerJumpEvent {
	Event<PlayerJumpEvent> onJump = EventFactory.createArrayBacked(PlayerJumpEvent.class,
			(listeners) -> (player) -> {
				for(PlayerJumpEvent listener : listeners) {
					listener.onJump(player);
				}
			});

	void onJump(ServerPlayer player);
}
