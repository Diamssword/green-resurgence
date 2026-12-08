package com.diamssword.greenresurgence.systems.faction.perimeter.components;

import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.blocks.SludgeBlock;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.worldSnapshot.ChunkSnapshot;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.ChunkPos;

public class DeprecatingFactionZone extends FactionZone {
	private List<ChunkPos> chunksPos = new ArrayList<>();
	public List<BlockPos> posToProcess = new ArrayList<>();
	public List<BlockPos> processedPos = new ArrayList<>();
	private ChunkSnapshot currentChunk;

	public DeprecatingFactionZone(FactionZone zone) {
		super(zone.getOwner(), zone.getBounds());
		calculateChunksPos();
	}

	public DeprecatingFactionZone(FactionGuild owner, CompoundTag tag) {
		super(owner, tag);
		for(long processed : tag.getLongArray("processed")) {
			processedPos.add(BlockPos.of(processed));
		}
		calculateChunksPos();
	}

	public boolean tick(ServerLevel world) {
		if(currentChunk == null) {
			if(chunksPos.isEmpty()) {
				return true;
			}
			var pos = chunksPos.get(world.random.nextInt(chunksPos.size()));
			if(!world.hasChunk(pos.x, pos.z))
				return false;
			chunksPos.remove(pos);
			currentChunk = ChunkSnapshot.getSnapshotFor(world, pos);
			posToProcess = new ArrayList<>(currentChunk.getAllBlocks().keySet().stream().toList());
			posToProcess.removeAll(processedPos);
		}
		if(posToProcess.isEmpty()) {
			currentChunk = null;
			return false;
		}

		var l = posToProcess.get(world.random.nextInt(posToProcess.size()));
		if(!world.hasChunk(currentChunk.getChunk().getPos().x, currentChunk.getChunk().getPos().z))
			return false;

		var guilds = world.getComponent(Components.BASE_LIST);
		if(getBounds().isInside(l) && guilds.getTerrainAt(l).isEmpty()) {
			posToProcess.remove(l);
			processedPos.add(l);
			currentChunk.getBlockAt(l).ifPresent(state -> {
				if(state.isAir()) {
					var st = MBlocks.SLUDGE.defaultBlockState().setValue(SludgeBlock.LEVEL, world.random.nextIntBetweenInclusive(5, 8));
					world.setBlockAndUpdate(l, st);
					world.blockUpdated(l, MBlocks.SLUDGE);
				} else {
					world.setBlockAndUpdate(l, state);
					world.blockUpdated(l, state.getBlock());
					if(state.hasBlockEntity()) {
						currentChunk.getTilesDataAt(l).ifPresent(td -> {
							var te = world.getBlockEntity(l);
							if(te != null) {
								te.load(td);
							}
						});

					}
				}
				world.playSound(null, l.getX(), l.getY(), l.getZ(), SoundEvents.NYLIUM_BREAK, SoundSource.BLOCKS, 0.5f, 0.8f + world.random.nextFloat() * 0.4f);
				currentChunk.removeBlock(l);
			});
		} else
			posToProcess.remove(l);
		if(posToProcess.isEmpty())
			currentChunk = null;
		return false;
	}


	public void calculateChunksPos() {
		chunksPos.clear();
		int minChunkX = getBounds().minX() >> 4;
		int maxChunkX = getBounds().maxX() >> 4;
		int minChunkZ = getBounds().minZ() >> 4;
		int maxChunkZ = getBounds().maxZ() >> 4;

		for(int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
			for(int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
				chunksPos.add(new ChunkPos(chunkX, chunkZ));
			}
		}
	}

	@Override
	public void writeNbt(CompoundTag tag) {
		super.writeNbt(tag);
		tag.putLongArray("processed", this.processedPos.stream().map(BlockPos::asLong).toList());

	}
}
