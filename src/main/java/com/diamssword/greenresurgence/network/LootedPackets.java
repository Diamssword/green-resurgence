package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.lootables.LootEntry;
import com.diamssword.greenresurgence.systems.lootables.LootedChunkData;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import java.util.Collection;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Sparse client sync. Only damaged-but-not-broken entries are sent; the client uses its own
 * world block state to render the crack overlay.
 */
public final class LootedPackets {
	private LootedPackets() {
	}

	public record ChunkSync(long chunk, CompoundTag entries) {
	}

	public record Progress(BlockPos pos, int durability) {
	}

	public record Remove(BlockPos pos) {
	}

	public static void init() {
		Channels.MAIN.registerClientboundDeferred(ChunkSync.class);
		Channels.MAIN.registerClientboundDeferred(Progress.class);
		Channels.MAIN.registerClientboundDeferred(Remove.class);
	}

	public static void sendChunk(ServerPlayer player, LevelChunk chunk) {
		LootedChunkData data = Components.LOOTED_CHUNK.get(chunk);
		CompoundTag tag = new CompoundTag();
		ListTag list = new ListTag();
		for(Long2ObjectMap.Entry<LootEntry> mapEntry : data.entries().long2ObjectEntrySet()) {
			LootEntry entry = mapEntry.getValue();
			if(!entry.hasProgress())
				continue;
			BlockPos pos = BlockPos.of(mapEntry.getLongKey());
			if(!entry.isValidFor(chunk.getBlockState(pos)))
				continue;
			CompoundTag entryTag = new CompoundTag();
			entryTag.putLong("pos", mapEntry.getLongKey());
			entryTag.putInt("durability", entry.durability());
			list.add(entryTag);
		}
		tag.put("entries", list);
		Channels.MAIN.serverHandle(player).send(new ChunkSync(chunk.getPos().toLong(), tag));
	}

	public static void sendProgress(ServerLevel level, BlockPos pos, int durability) {
		if(durability <= 0 || durability >= LootEntry.MAX)
			return;
		Collection<ServerPlayer> players = PlayerLookup.tracking(level, pos);
		for(ServerPlayer player : players)
			Channels.MAIN.serverHandle(player).send(new Progress(pos, durability));
	}

	public static void sendRemove(ServerLevel level, BlockPos pos) {
		Collection<ServerPlayer> players = PlayerLookup.tracking(level, pos);
		for(ServerPlayer player : players)
			Channels.MAIN.serverHandle(player).send(new Remove(pos));
	}
}
