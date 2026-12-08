package com.diamssword.greenresurgence.structure;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.items.helpers.IStructureProvider;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.StructureSizePacket;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;

public class StructureInfos {
	public final static ResourceLocation PLACER_ENTRY = new ResourceLocation("build:placer_entry");
	private static Map<ResourceLocation, Map<Direction, StructureInfo>> clientCache = new HashMap<>();

	public static void clearCache() {
		GreenResurgence.LOGGER.info("Clearing the client StructureInfos Cache.");
		clientCache.clear();
	}

	public static StructureInfo getInfos(ResourceLocation structure, Direction dir, IStructureProvider.StructureType type) {
		if(clientCache.containsKey(structure)) {
			StructureInfo inf = clientCache.get(structure).get(dir);

			if(inf != null)
				return inf;
		}
		Map<Direction, StructureInfo> m = clientCache.getOrDefault(structure, new HashMap<>());

		Channels.MAIN.clientHandle().send(new StructureSizePacket.StructureRequest(structure, dir, type));
		m.put(dir, new StructureInfo(BlockPos.ZERO, new Vec3i(0, 0, 0), new HashMap<>()));
		clientCache.put(structure, m);
		return getInfos(structure, dir, type);
	}

	public static void setStructureInfos(StructureSizePacket.StructureResponse packet) {
		if(!clientCache.containsKey(packet.name()))
			clientCache.put(packet.name(), new HashMap<>());
		clientCache.get(packet.name()).put(packet.dir(), new StructureInfo(packet.offset(), packet.size(), packet.blocks()));
	}

	public static int[] getOffsetSide(Direction facing, boolean centered) {
		switch(facing) {
			case DOWN, NORTH, UP -> {
				return new int[]{1, centered ? 1 : 0};
			}
			case SOUTH -> {
				return new int[]{-1, centered ? -1 : 0};
			}
			case WEST -> {
				return new int[]{centered ? 1 : 0, -1};
			}
			case EAST -> {
				return new int[]{centered ? -1 : 0, 1};
			}
		}
		return new int[]{-1, -1};
	}

	public static Rotation getRotation(Direction facing) {
		switch(facing) {
			case DOWN, NORTH, UP -> {
				return Rotation.CLOCKWISE_180;
			}
			case SOUTH -> {
				return Rotation.NONE;
			}
			case WEST -> {
				return Rotation.CLOCKWISE_90;
			}
			case EAST -> {
				return Rotation.COUNTERCLOCKWISE_90;
			}
		}
		return Rotation.NONE;
	}

	public static record StructureInfo(BlockPos offset, Vec3i size, Map<BlockPos, BlockState> blocks) {}

	;

}
