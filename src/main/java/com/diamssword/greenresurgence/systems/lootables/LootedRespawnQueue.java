package com.diamssword.greenresurgence.systems.lootables;

import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.PriorityQueue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;

/**
 * Due-time queue for looted positions. Entries are only processed when their timer expires;
 * there is no per-block ticker.
 */
public final class LootedRespawnQueue {
	private static final Map<ServerLevel, PriorityQueue<Due>> QUEUES = new IdentityHashMap<>();
	private static final Map<ServerLevel, Map<Long, Long>> SCHEDULED = new IdentityHashMap<>();

	private LootedRespawnQueue() {
	}

	public static void schedule(ServerLevel level, BlockPos pos, long time) {
		Map<Long, Long> scheduled = SCHEDULED.computeIfAbsent(level, ignored -> new HashMap<>());
		long key = pos.asLong();
		Long previous = scheduled.put(key, time);
		if(previous != null && previous.longValue() == time)
			return;

		QUEUES.computeIfAbsent(level, ignored -> new PriorityQueue<>(Comparator.comparingLong(Due::time)))
				.add(new Due(time, pos.immutable()));
	}

	public static void tick(MinecraftServer server) {
		for(ServerLevel level : server.getAllLevels()) {
			PriorityQueue<Due> queue = QUEUES.get(level);
			if(queue == null || queue.isEmpty())
				continue;

			Map<Long, Long> scheduled = SCHEDULED.get(level);
			long now = level.getGameTime();
			while(!queue.isEmpty() && queue.peek().time() <= now) {
				Due due = queue.poll();
				long key = due.pos().asLong();
				Long current = scheduled == null ? null : scheduled.get(key);
				if(current == null || current.longValue() != due.time())
					continue;
				scheduled.remove(key);
				LootedChunkData.expire(level, due.pos());
			}
		}
	}

	public static void clear(ServerLevel level) {
		QUEUES.remove(level);
		SCHEDULED.remove(level);
	}

	public static void clearAll() {
		QUEUES.clear();
		SCHEDULED.clear();
	}

	private record Due(long time, BlockPos pos) {
	}
}
