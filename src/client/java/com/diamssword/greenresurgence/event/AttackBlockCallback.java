package com.diamssword.greenresurgence.event;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;

public interface AttackBlockCallback {
 
    Event<AttackBlockCallback> EVENT = EventFactory.createArrayBacked(AttackBlockCallback.class,
        (listeners) -> (pos,direction) -> {
            for (AttackBlockCallback listener : listeners) {
                InteractionResult result = listener.interact(pos, direction);
 
                if(result != InteractionResult.PASS) {
                    return result;
                }
            }
 
        return InteractionResult.PASS;
    });
 
    InteractionResult interact(BlockPos pos, Direction direction);
}