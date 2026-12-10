package com.diamssword.greenresurgence.systems.lootables;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.network.LootedPackets;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.worldSnapshot.ChunkSnapshot;
import dev.onyxstudios.cca.api.v3.component.Component;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;

/**
 * Chunk-scoped loot data. The real block stays in the world while intact; this component only
 * stores durability/timer/inventory. No block entity or per-block ticker is involved.
 */
public class LootedChunkData implements Component {
	private final ChunkAccess chunk;
	private final Long2ObjectMap<LootEntry> entries = new Long2ObjectOpenHashMap<>();

	public LootedChunkData(ChunkAccess chunk) {
		this.chunk = chunk;
	}

	public static LootedChunkData get(Level level, BlockPos pos) {
		return Components.LOOTED_CHUNK.get(level.getChunk(pos));
	}

	public Long2ObjectMap<LootEntry> entries() {
		return entries;
	}

	public LootEntry get(BlockPos pos) {
		return entries.get(pos.asLong());
	}

	public void setDirty() {
		chunk.setUnsaved(true);
	}

	public LootEntry getOrCreate(ServerLevel level, BlockPos pos, BlockState state) {
		LootEntry existing = entries.get(pos.asLong());
		if(existing != null) {
			BlockState current = level.getBlockState(pos);
			long now = level.getGameTime();
			if(existing.isValidFor(current) && existing.respawnAt() > now)
				return existing;

			boolean hadProgress = existing.hasProgress();
			remove(pos);
			if(hadProgress)
				LootedPackets.sendRemove(level, pos);
			// Do not start a new loot session on the empty visual; the timer owns that block.
			if(current == existing.empty())
				return null;
		}

		long respawnAt = level.getGameTime()
				+ GreenResurgence.CONFIG.serverOptions.cooldowns.respawnLootedBlockInSec() * 20L;
		LootEntry entry = LootEntry.create(state, respawnAt);
		entries.put(pos.asLong(), entry);
		ChunkSnapshot.getSnapshotFor(level, pos).putBlockIfAbsent(pos, state, false);
		setDirty();
		LootedRespawnQueue.schedule(level, pos, respawnAt);
		return entry;
	}

	public void remove(BlockPos pos) {
		if(entries.remove(pos.asLong()) != null)
			setDirty();
	}

	public boolean isEmpty() {
		return entries.isEmpty();
	}

	/**
	 * Restores an entry to its original block, or discards it if the world no longer matches.
	 */
	public static void expire(ServerLevel level, BlockPos pos) {
		LevelChunk chunk = level.getChunkSource().getChunkNow(
				SectionPos.blockToSectionCoord(pos.getX()),
				SectionPos.blockToSectionCoord(pos.getZ()));
		if(chunk == null)
			return;

		LootedChunkData data = Components.LOOTED_CHUNK.get(chunk);
		LootEntry entry = data.entries.get(pos.asLong());
		if(entry == null)
			return;

		long now = level.getGameTime();
		if(entry.respawnAt() > now) {
			LootedRespawnQueue.schedule(level, pos, entry.respawnAt());
			return;
		}

		boolean hadProgress = entry.hasProgress();
		BlockState current = chunk.getBlockState(pos);
		if(entry.isValidFor(current)) {
			if(current == entry.empty())
				level.setBlock(pos, entry.original(), Block.UPDATE_ALL);
			data.remove(pos);
			if(hadProgress)
				LootedPackets.sendRemove(level, pos);
		} else {
			// Something else replaced the block (creative break, /fill, another mod).
			data.remove(pos);
			if(hadProgress)
				LootedPackets.sendRemove(level, pos);
		}
	}

	public static void onChunkLoad(ServerLevel level, LevelChunk chunk) {
		LootedChunkData data = Components.LOOTED_CHUNK.get(chunk);
		if(data.entries.isEmpty())
			return;

		long now = level.getGameTime();
		for(Long2ObjectMap.Entry<LootEntry> mapEntry : data.entries.long2ObjectEntrySet()) {
			BlockPos pos = BlockPos.of(mapEntry.getLongKey());
			// Never touch the world here: getBlockState() re-enters the chunk loader while the
			// chunk is still loading and deadlocks the server thread. Validation happens later
			// in expire()/interactions, outside the chunk-load event.
			LootedRespawnQueue.schedule(level, pos, Math.max(now, mapEntry.getValue().respawnAt()));
		}
	}

	@Override
	public void readFromNbt(CompoundTag tag) {
		entries.clear();
		ListTag list = tag.getList("entries", Tag.TAG_COMPOUND);
		for(Tag element : list) {
			CompoundTag entryTag = (CompoundTag) element;
			BlockPos pos = BlockPos.of(entryTag.getLong("pos"));
			LootEntry entry = LootEntry.load(entryTag);
			entry.attachInventoryListener(this);
			entries.put(pos.asLong(), entry);
		}
	}

	@Override
	public void writeToNbt(CompoundTag tag) {
		ListTag list = new ListTag();
		for(Long2ObjectMap.Entry<LootEntry> mapEntry : entries.long2ObjectEntrySet()) {
			CompoundTag entryTag = mapEntry.getValue().save();
			entryTag.putLong("pos", mapEntry.getLongKey());
			list.add(entryTag);
		}
		tag.put("entries", list);
	}
}
