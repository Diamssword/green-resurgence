package com.diamssword.greenresurgence.systems.lootables;

import com.diamssword.greenresurgence.network.LootedPackets;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Client-side progress cache. Only damaged entries are present; the block state is captured
 * locally so the server does not need to send it.
 */
public final class ClientLootedData {
	private static final Long2ObjectMap<Long2ObjectMap<Entry>> CHUNKS = new Long2ObjectOpenHashMap<>();
	private static ResourceKey<Level> dimension;

	private ClientLootedData() {
	}

	public static final class Entry {
		public final BlockPos pos;
		public int durability;
		public BlockState original;

		private Entry(BlockPos pos) {
			this.pos = pos;
		}
	}

	public static void applyChunk(LootedPackets.ChunkSync message) {
		Long2ObjectMap<Entry> map = new Long2ObjectOpenHashMap<>();
		ListTag list = message.entries().getList("entries", Tag.TAG_COMPOUND);
		for(Tag element : list) {
			CompoundTag tag = (CompoundTag) element;
			BlockPos pos = BlockPos.of(tag.getLong("pos"));
			int durability = tag.getInt("durability");
			if(!isValid(durability))
				continue;
			Entry entry = new Entry(pos);
			entry.durability = durability;
			capture(entry);
			map.put(pos.asLong(), entry);
		}

		if(map.isEmpty())
			CHUNKS.remove(message.chunk());
		else
			CHUNKS.put(message.chunk(), map);
	}

	public static void setProgress(BlockPos pos, int durability) {
		if(!isValid(durability)) {
			remove(pos);
			return;
		}

		long chunkKey = ChunkPos.asLong(pos);
		Long2ObjectMap<Entry> map = CHUNKS.computeIfAbsent(chunkKey, ignored -> new Long2ObjectOpenHashMap<>());
		Entry entry = map.computeIfAbsent(pos.asLong(), ignored -> new Entry(pos));
		entry.durability = durability;
		capture(entry);
	}

	public static void remove(BlockPos pos) {
		long chunkKey = ChunkPos.asLong(pos);
		Long2ObjectMap<Entry> map = CHUNKS.get(chunkKey);
		if(map == null)
			return;
		map.remove(pos.asLong());
		if(map.isEmpty())
			CHUNKS.remove(chunkKey);
	}

	public static void clearChunk(long chunkKey) {
		CHUNKS.remove(chunkKey);
	}

	public static void clearAll() {
		CHUNKS.clear();
		dimension = null;
	}

	public static void checkLevel(Level level) {
		if(level == null) {
			if(dimension != null)
				clearAll();
			return;
		}
		if(dimension != level.dimension()) {
			CHUNKS.clear();
			dimension = level.dimension();
		}
	}

	public static List<Entry> snapshot() {
		List<Entry> entries = new ArrayList<>();
		for(Long2ObjectMap<Entry> map : CHUNKS.values())
			entries.addAll(map.values());
		return entries;
	}

	private static boolean isValid(int durability) {
		return durability > 0 && durability < LootEntry.MAX;
	}

	private static void capture(Entry entry) {
		if(entry.original != null)
			return;
		var level = Minecraft.getInstance().level;
		if(level == null)
			return;
		BlockState state = level.getBlockState(entry.pos);
		if(!state.isAir())
			entry.original = state;
	}
}
