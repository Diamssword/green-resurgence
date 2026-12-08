package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.ClientEditableTerrain;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionGuild;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionZone;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.apache.commons.lang3.tuple.ImmutableTriple;
import org.apache.commons.lang3.tuple.Triple;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class CurrentZonePacket {
	public static List<Triple<String, BlockPos, BoundingBox>> DebugViews = Collections.synchronizedList(new ArrayList<>());
	public static ClientEditableTerrain currentZone;
	public static MyGuild myGuild;

	public record ZoneResponse(CompoundTag tag) {
	}

	public record DebugZoneList(CompoundTag tag) {
	}

	public record MyGuild(UUID id, String name) {
	}

	public static ZoneResponse from(FactionGuild base, Player player) {
		return new ZoneResponse(new ClientEditableTerrain(base, player).toNBT());
	}

	public static void sendCreativeDebugZoneToAll(MinecraftServer server) {
		var pls = server.getPlayerList().getPlayers().stream().filter(ServerPlayer::isCreative);
		pls.forEach(CurrentZonePacket::sendCreativeDebugZone);
	}

	public static void sendCreativeDebugZone(Player player) {
		if(player != null && !player.isCreative())
			return;
		ListTag list = new ListTag();
		var bases = player.level().getComponent(Components.BASE_LIST);

		bases.getAll().forEach(v -> {
			v.getClosestArea(player.blockPosition(), 2048).ifPresent(ar -> {
				ar.getAllTerrains().forEach(t -> {
					var tag1 = new CompoundTag();
					tag1.putString("name", v.getName());
					tag1.putLong("pos", t.getBounds().getCenter().asLong());
					tag1.putIntArray("bounds", t.boundsToArray());
					list.add(tag1);
				});
			});
		});
		var nb = new CompoundTag();
		nb.put("list", list);
		Channels.MAIN.serverHandle(player).send(new DebugZoneList(nb));
	}

	public static void init() {
		Channels.MAIN.registerClientbound(MyGuild.class, (msg, ctx) -> myGuild = msg);
		Channels.MAIN.registerClientbound(ZoneResponse.class, (msg, ctx) -> CurrentZonePacket.currentZone = new ClientEditableTerrain(msg.tag()));
		Channels.MAIN.registerClientbound(DebugZoneList.class, (message, access) -> {

			DebugViews.clear();
			var list = message.tag.getList("list", Tag.TAG_COMPOUND);
			list.forEach((c) -> {
				if(c instanceof CompoundTag co) {
					var name = co.getString("name");
					var pos = BlockPos.of(co.getLong("pos"));
					var box = FactionZone.BoundFromArray(co.getIntArray("bounds"));
					DebugViews.add(new ImmutableTriple<>(name, pos, box));
				}
			});
		});
	}
}
