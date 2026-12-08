package com.diamssword.greenresurgence.systems.faction.perimeter;

import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.CurrentZonePacket;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionGuild;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionMember;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionZone;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.Perms;
import dev.onyxstudios.cca.api.v3.component.tick.ServerTickingComponent;
import java.util.*;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class FactionList implements ServerTickingComponent {
	private final List<FactionGuild> guilds = new ArrayList<>();
	private final Level provider;

	public FactionList(Level provider) {
		this.provider = provider;
	}

	public List<FactionGuild> getAll() {
		return guilds;
	}

	public Map<UUID, String> getNames() {
		HashMap<UUID, String> res = new HashMap<>();
		guilds.forEach(v -> res.put(v.getId(), v.getName()));
		return res;
	}

	public Optional<FactionGuild> getAt(Vec3i pos) {
		return guilds.stream().filter(b -> b.isIn(pos)).findFirst();

	}

	public Optional<FactionArea> getAreaAt(Vec3i pos) {
		for(FactionGuild base : guilds) {
			var b = base.getAreaAt(pos);
			if(b.isPresent())
				return b;
		}
		return Optional.empty();
	}

	public Optional<FactionZone> getTerrainAt(Vec3i pos) {
		for(FactionGuild base : guilds) {
			var b = base.getTerrainAt(pos);
			if(b.isPresent())
				return b;
		}
		return Optional.empty();
	}

	public boolean isAllowedAt(Vec3i pos, FactionMember member, Perms perm) {
		Optional<FactionGuild> base = getAt(pos);
		return base.map(baseInstance -> baseInstance.isAllowed(member, perm)).orElse(false);
	}

	public boolean addGuild(FactionGuild guild) {
		if(guilds.stream().noneMatch(v -> v.getId().equals(guild.getId()))) {
			guilds.add(guild);
			guild.getOwner().asPlayer(this.provider).ifPresent(p -> {
				if(!p.level().isClientSide) {

					Channels.MAIN.serverHandle(p).send(new CurrentZonePacket.MyGuild(guild.getId(), guild.getName()));
				}
			});
			if(this.provider.getServer() != null && !this.provider.isClientSide)
				CurrentZonePacket.sendCreativeDebugZoneToAll(this.provider.getServer());
			return true;
		} else
			return false;
	}

	public boolean delete(UUID id) {
		Optional<FactionGuild> t = this.get(id);
		if(t.isPresent()) {
			guilds.remove(t.get());
			return true;
		}
		return false;

	}

	public boolean doBoxIntersectWithOtherFaction(UUID guildOwner, BoundingBox box) {
		for(FactionGuild guild : guilds) {
			if(!guild.getOwner().getId().equals(guildOwner)) {
				for(FactionArea area : guild.getAllAreas()) {
					if(area.getBounds().intersects(box)) {
						for(var t : area.getAllTerrains()) {
							if(t.getBounds().intersects(box))
								return true;
						}
					}
				}
			}
		}
		return false;
	}

	public Optional<FactionGuild> get(UUID id) {
		return guilds.stream().filter(v -> v.getId().equals(id)).findFirst();
	}

	public Optional<FactionGuild> getForPlayer(UUID playerID, boolean ownerOnly) {
		var ls = guilds.stream().filter(v -> v.getOwner().isPlayer() && v.getOwner().getId().equals(playerID));
		var f = ls.findFirst();
		if(f.isEmpty() && !ownerOnly) {
			var m = new FactionMember(playerID, "Notch", false);
			f = guilds.stream().filter(v -> v.getMembers().contains(m)).findFirst();
		}
		return f;
	}

	@Override
	public void readFromNbt(CompoundTag tag) {
		ListTag ls = tag.getList("guilds", ListTag.TAG_COMPOUND);
		guilds.clear();
		ls.forEach(c -> {
			FactionGuild b = FactionGuild.fromNBT((CompoundTag) c, provider);
			if(b != null)
				guilds.add(b);
		});

	}

	@Override
	public void writeToNbt(CompoundTag tag) {
		ListTag ls = new ListTag();
		guilds.forEach(b -> {
			CompoundTag t = new CompoundTag();
			b.writeNbt(t);
			ls.add(t);
		});
		tag.put("guilds", ls);
	}

	@Override
	public void serverTick() {
		if(provider.getGameTime() % 40 == 0) {

			guilds.forEach(b -> b.tick((ServerLevel) provider));
		}
	}
}
