package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.systems.environment.EnvironementAreas;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class EnvironmentPacket {

	public record AreaList(CompoundTag areas) {
	}

	public static void init() {
		Channels.MAIN.registerClientboundDeferred(AreaList.class);
	}

	public static void sendListFor(Player player, Level world) {
		var list = new ListTag();
		EnvironementAreas.getAreas(world).forEach(v -> {
			list.add(EnvironementAreas.areaToNBT(v));
		});
		var comp = new CompoundTag();
		comp.put("list", list);
		Channels.MAIN.serverHandle(player).send(new AreaList(comp));
	}

	public static void sendListForAll(ServerLevel world) {
		var list = new ListTag();
		EnvironementAreas.getAreas(world).forEach(v -> {
			list.add(EnvironementAreas.areaToNBT(v));
		});
		var comp = new CompoundTag();
		comp.put("list", list);
		Channels.MAIN.serverHandle(world.players()).send(new AreaList(comp));
	}
}
