package com.diamssword.greenresurgence.systems.lootables;

import com.diamssword.greenresurgence.network.LootedPackets;
import dev.onyxstudios.cca.api.v3.chunk.ChunkSyncCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class LootedSystem {
	private LootedSystem() {
	}

	public static void init() {
		ChunkSyncCallback.EVENT.register((player, chunk) -> LootedPackets.sendChunk(player, chunk));
		ServerChunkEvents.CHUNK_LOAD.register(LootedChunkData::onChunkLoad);
		ServerTickEvents.END_SERVER_TICK.register(LootedRespawnQueue::tick);
		ServerLifecycleEvents.SERVER_STOPPED.register(server -> LootedRespawnQueue.clearAll());

		PlayerBlockBreakEvents.BEFORE.register(LootedSystem::beforeBlockBreak);
		PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
			if(world instanceof ServerLevel level)
				LootedChunkData.get(level, pos).remove(pos);
		});
	}

	private static boolean beforeBlockBreak(Level world, Player player, BlockPos pos, BlockState state, BlockEntity blockEntity) {
		if(!(world instanceof ServerLevel level))
			return true;
		if(player.isCreative())
			return true;

		LootedChunkData data = LootedChunkData.get(level, pos);
		LootEntry entry = data.get(pos);
		if(entry == null)
			return true;
		if(!entry.isValidFor(state)) {
			data.remove(pos);
			return true;
		}
		// The empty visual can be broken normally; AFTER removes the entry without restoring it.
		if(entry.isBroken())
			return true;
		// Intact looted blocks are handled by the loot interaction path.
		return false;
	}
}
