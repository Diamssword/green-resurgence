package com.diamssword.greenresurgence.systems.faction.perimeter.components;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.entity.player.Player;

public class ClientEditableTerrain {
	public List<FactionZone> zones = Collections.synchronizedList(new ArrayList<>());
	public FactionPerm perms;

	public ClientEditableTerrain(FactionGuild guild, Player player) {

		guild.getAreaAt(player.blockPosition()).ifPresent(p -> {
			zones = Collections.synchronizedList(p.getAllTerrains());
		});

		perms = guild.getPermsOf(new FactionMember(player));
	}

	public ClientEditableTerrain(CompoundTag tag) {

		var guild = new FactionGuild();
		ListTag ls = tag.getList("terrains", ListTag.TAG_COMPOUND);
		ls.forEach(c -> {
			FactionZone b = new FactionZone(guild, (CompoundTag) c);
			zones.add(b);
		});
		perms = FactionPerm.fromNBT(tag.getCompound("perms"));
	}

	public CompoundTag toNBT() {
		CompoundTag tag = new CompoundTag();
		ListTag zones = new ListTag();
		this.zones.forEach(b -> {
			var tg = new CompoundTag();
			b.writeNbt(tg);
			zones.add(tg);
		});
		tag.put("terrains", zones);
		tag.put("perms", perms.toNBT());
		return tag;
	}
}
