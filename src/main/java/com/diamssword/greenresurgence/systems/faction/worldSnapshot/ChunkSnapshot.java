package com.diamssword.greenresurgence.systems.faction.worldSnapshot;

import com.diamssword.greenresurgence.systems.Components;
import dev.onyxstudios.cca.api.v3.component.Component;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class ChunkSnapshot implements Component {
	private final ChunkAccess chunk;
	private final Map<BlockPos, BlockState> blocks = new HashMap<>();
	private final Map<BlockPos, CompoundTag> tiles = new HashMap<>();

	public ChunkSnapshot(ChunkAccess chunk) {this.chunk = chunk;}

	public static ChunkSnapshot getSnapshotFor(Level world, BlockPos pos) {
		return Components.CHUNK_SNAPSHOT.get(world.getChunk(pos));
	}

	public static ChunkSnapshot getSnapshotFor(Level world, ChunkPos pos) {
		return Components.CHUNK_SNAPSHOT.get(world.getChunk(pos.x, pos.z));
	}

	@Override
	public void readFromNbt(CompoundTag tag) {
		blocks.clear();
		tiles.clear();
		var ls = tag.getList("blocks", Tag.TAG_COMPOUND);
		ls.forEach(t -> {
			var c = (CompoundTag) t;
			var p = BlockPos.of(c.getLong("pos"));
			blocks.put(p, NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), c.getCompound("state")));
			if(c.contains("tile")) {
				tiles.put(p, c.getCompound("tile"));
			}
		});
	}

	@Override
	public void writeToNbt(CompoundTag tag) {
		var ls = new ListTag();
		blocks.forEach((p, b) -> {
			var nb = new CompoundTag();
			nb.putLong("pos", p.asLong());
			nb.put("state", NbtUtils.writeBlockState(b));
			var tile = tiles.get(p);
			if(tile != null)
				nb.put("tile", tile);
			ls.add(nb);
		});
		tag.put("blocks", ls);
	}

	public void putBlockIfAbsent(BlockPos pos, BlockState state) {
		putBlockIfAbsent(pos, state, false);
	}

	public void putBlockIfAbsent(BlockPos pos, BlockState state, boolean destructive) {
		if(!blocks.containsKey(pos)) {
			blocks.put(pos, state);
			if(state.hasBlockEntity()) {
				var p = this.chunk.getBlockEntity(pos);
				tiles.put(pos, p.saveWithoutMetadata());
				if(destructive)
					p.load(new CompoundTag());
			}
			chunk.setUnsaved(true);
		}
	}

	public Optional<CompoundTag> getTilesDataAt(BlockPos pos) {
		return Optional.ofNullable(tiles.get(pos));
	}

	public Optional<BlockState> getBlockAt(BlockPos pos) {
		return Optional.ofNullable(blocks.get(pos));
	}

	public Map<BlockPos, BlockState> getAllBlocks() {
		return new HashMap<>(blocks);
	}

	public BlockState getBlockAtOrAir(BlockPos pos) {
		return getBlockAt(pos).orElse(Blocks.AIR.defaultBlockState());
	}

	public void removeBlock(BlockPos pos) {
		blocks.remove(pos);
		tiles.remove(pos);
		chunk.setUnsaved(true);
	}

	public void putBlock(BlockPos pos, BlockState state, boolean destructive) {
		blocks.put(pos, state);
		if(state.hasBlockEntity()) {
			var p = chunk.getBlockEntity(pos);
			tiles.put(pos, p.saveWithoutMetadata());
			if(destructive)
				p.load(new CompoundTag());
		}
		chunk.setUnsaved(true);
	}

	public ChunkAccess getChunk() {
		return chunk;
	}
}