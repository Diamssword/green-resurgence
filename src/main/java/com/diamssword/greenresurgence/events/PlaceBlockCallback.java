package com.diamssword.greenresurgence.events;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

public interface PlaceBlockCallback {
	Event<PlaceBlockCallback> EVENT = EventFactory.createArrayBacked(PlaceBlockCallback.class,
			(listeners) -> (player, base) -> {
				for (PlaceBlockCallback listener : listeners) {
					var result = listener.place(player, base);
					if (result != InteractionResult.PASS) {
						return result;
					}
				}
				return InteractionResult.PASS;
			});

	InteractionResult place(BlockPlaceContext context, BlockState state);
}
