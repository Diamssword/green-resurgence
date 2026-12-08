package com.diamssword.greenresurgence.systems.faction.perimeter.components;

import com.diamssword.greenresurgence.events.BaseEventCallBack;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.CurrentZonePacket;
import com.diamssword.greenresurgence.systems.faction.perimeter.FactionArea;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

public class FactionGuild {
	private String name;
	private final UUID id;
	private FactionMember owner;
	private List<ServerPlayer> inBase = new ArrayList<>();
	private final Map<String, FactionPerm> roles = new HashMap<>();
	private final Map<String, Integer> rolesPriority = new HashMap<>();
	private String startingRole;
	/**
	 * The string is the name of the linked role
	 */
	private Map<FactionMember, String> members = new HashMap<>();
	private final Map<FactionMember, FactionPerm> allies = new HashMap<>();
	//private final List<FactionZone> terrains = new ArrayList<>();
	private final List<FactionArea> areas = new ArrayList<>();
	private final List<DeprecatingFactionZone> deprecatedTerrains = new ArrayList<>();

	public UUID getId() {
		return id;
	}


	public String getName() {
		return name;
	}

	public FactionMember getOwner() {
		return owner;
	}

	public List<FactionMember> getMembers() {
		return members.keySet().stream().toList();
	}

	public boolean changeRole(FactionMember member, String role, Level world) {
		if(roles.containsKey(role)) {
			members.put(member, role);
			onMemberUpdate(member, world);
		}
		return false;
	}

	public Map<FactionMember, String> getMembersAndRoles() {
		var m = new HashMap<FactionMember, String>();
		m.putAll(members);
		m.put(owner, "Chef");
		return m;
	}

	public Map<String, FactionPerm> getRoles() {
		return roles;
	}

	public Map<String, Integer> getRolesAndPriorities() {
		return rolesPriority;
	}

	public FactionPerm getRole(String name) {
		return roles.get(name);
	}

	public int getPriorityOfRole(String role) {
		return rolesPriority.getOrDefault(role, 1);
	}

	private void onMemberUpdate(FactionMember member, Level world) {
		if(!world.isClientSide) {
			if(member.isPlayer()) {
				member.asPlayer(world).ifPresent(v -> {
					Channels.MAIN.serverHandle(v).send(new CurrentZonePacket.MyGuild(this.getId(), this.getName()));
				});

			}
		}
	}

	public boolean replacePerm(String oldName, FactionPerm newPerm) {
		if(oldName.equals(newPerm.getName())) {
			roles.put(oldName, newPerm);
			return true;
		} else if(!roles.containsKey(newPerm.getName())) {
			var list = new HashMap<FactionMember, String>();
			members.forEach((k, v) -> {
				if(v.equals(oldName))
					list.put(k, newPerm.getName());
				else
					list.put(k, v);
			});
			roles.put(newPerm.getName(), newPerm);
			rolesPriority.put(newPerm.getName(), rolesPriority.get(oldName));
			rolesPriority.remove(oldName);
			members = list;
			roles.remove(oldName);
			return true;
		}
		return false;

	}

	public boolean addMember(FactionMember member, String role, Level world) {
		if(roles.containsKey(role)) {
			if(!members.containsKey(member)) {
				members.put(member, role);
				onMemberUpdate(member, world);
				return true;
			}
		}
		return false;
	}

	public void addTerrain(BlockPos center, int size, @Nullable Level world) {
		FactionArea main;
		List<FactionArea> validAreas = new ArrayList<>();
		var zone = new FactionZone(this, center, size);
		for(FactionArea area : areas) {
			if(area.isPositionValid(center)) {
				validAreas.add(area);

			}
		}
		if(validAreas.isEmpty()) {
			areas.add(main = new FactionArea(this, new FactionZone(this, center, size)));
		} else if(validAreas.size() == 1) {
			main = validAreas.get(0);
			main.addIfValid(zone);
		} else {
			main = validAreas.get(0);
			main.addIfValid(zone);
			for(var i = 1; i < validAreas.size(); i++) {
				var v = validAreas.get(i);
				areas.remove(v);
				main.absorb(v);
			}

		}
		if(world != null && !world.isClientSide && world.getServer() != null) {
			CurrentZonePacket.sendCreativeDebugZoneToAll(world.getServer());
			if(world instanceof ServerLevel sw) {
				sw.players().forEach(p -> {
					if(main.isIn(p.blockPosition())) {
						inBase.add(p);
						BaseEventCallBack.ENTER.invoker().enterOrLeave(p, this);
					}
				});
			}
		}
	}

	public static FactionGuild createForPlayer(Player player, BlockPos pos, int radius) {
		var r = new FactionGuild();
		r.owner = new FactionMember(player);
		r.areas.add(new FactionArea(r, new FactionZone(r, pos, radius)));
		r.name = player.getName().getString() + "'s Claim" + r.getId().toString().substring(r.getId().toString().length() - 5);
		r.addDefaultRole();
		return r;
	}

	private void addDefaultRole() {
		startingRole = "Membre";
		var f = new FactionPerm(startingRole);
		f.setPerm(Perms.BREAK, true);
		f.setPerm(Perms.PLACE, true);
		f.setPerm(Perms.INVENTORY, true);
		roles.put(startingRole, f);
		rolesPriority.put(startingRole, 1);
	}

	protected FactionGuild(UUID id) {
		this.id = id;
	}

	protected FactionGuild() {
		this.id = UUID.randomUUID();
	}

	public boolean isIn(Vec3i pos) {
		for(FactionArea b : areas) {
			if(b.isIn(pos))
				return true;
		}
		return false;
	}

	public Optional<FactionArea> getClosestArea(Vec3i pos, int maxDistance) {
		FactionArea c = null;
		double dist = maxDistance;
		for(FactionArea area : areas) {
			var d1 = area.getBounds().getCenter().distSqr(pos);
			if(d1 < dist) {
				c = area;
				dist = d1;
			}
		}
		return Optional.ofNullable(c);
	}

	public List<FactionArea> getAllAreas() {
		return areas;
	}

	public Optional<FactionArea> getAreaAt(Vec3i pos) {
		for(var b : areas) {
			if(b.isIn(pos))
				return Optional.of(b);
		}
		return Optional.empty();
	}

	public Optional<FactionZone> getTerrainAt(Vec3i pos) {
		for(var b : areas) {
			var b1 = b.terrainAt(pos);
			if(b1.isPresent())
				return b1;
		}
		return Optional.empty();
	}

	public FactionPerm getPermsOf(FactionMember member) {
		if(this.owner.equals(member))
			return FactionPerm.ALL;
		var p = this.members.get(member);

		if(p != null)
			return this.roles.get(p);
		var p1 = this.allies.get(member);
		if(p1 != null)
			return p1;
		return FactionPerm.NONE;
	}

	public boolean needSurvival(FactionMember member) {
		if(this.owner.equals(member))
			return true;
		var p = this.members.get(member);

		if(p != null)
			return this.roles.get(p).needSurvival();
		var p1 = this.allies.get(member);
		if(p1 != null)
			return p1.needSurvival();
		return false;
	}

	public boolean isAllowed(FactionMember member, Perms perm) {
		if(this.owner.equals(member))
			return true;
		var p = this.members.get(member);

		if(p != null)
			return this.roles.get(p).isAllowed(perm);
		var p1 = this.allies.get(member);
		if(p1 != null)
			return p1.isAllowed(perm);
		return false;
	}

	public void tick(ServerLevel world) {
		world.players().forEach(p -> {
			if(inBase.contains(p)) {
				if(!this.isIn(p.blockPosition())) {
					inBase.remove(p);
					BaseEventCallBack.LEAVE.invoker().enterOrLeave(p, this);
				} else
					BaseEventCallBack.PLAYER_TICK.invoker().tick(p, this);
			} else {
				if(this.isIn(p.blockPosition())) {
					inBase.add(p);
					BaseEventCallBack.ENTER.invoker().enterOrLeave(p, this);
				}
			}
		});
		inBase = new ArrayList<>(inBase.stream().filter(v -> !v.isDeadOrDying()).toList());
		var it = deprecatedTerrains.iterator();
		while(it.hasNext()) {
			if(it.next().tick(world))
				it.remove();
		}
		areas.forEach(a -> a.tick(world));
	}

	public String getStartingRole() {
		return this.startingRole;
	}

	public static FactionGuild fromNBT(CompoundTag tag, Level world) {
		var id = tag.getUUID("id");
		if(id != null) {
			var res = new FactionGuild(id);
			res.name = tag.getString("name");
			ListTag ls = tag.getList("areas", ListTag.TAG_COMPOUND);
			ls.forEach(c -> {
				FactionArea b = new FactionArea(res, world, (CompoundTag) c);
				res.areas.add(b);
			});
			ListTag lsDe = tag.getList("deprecatingTerrains", ListTag.TAG_COMPOUND);
			lsDe.forEach(c -> {
				DeprecatingFactionZone b = new DeprecatingFactionZone(res, (CompoundTag) c);
				res.deprecatedTerrains.add(b);
			});
			res.owner = new FactionMember(tag.getCompound("owner"));
			var lsRoles = tag.getList("roles", Tag.TAG_COMPOUND);
			res.roles.clear();
			res.members.clear();
			res.rolesPriority.clear();
			for(var el : lsRoles) {
				var perm = FactionPerm.fromNBT((CompoundTag) el);
				if(perm != null) {
					res.roles.put(perm.getName(), perm);
					res.rolesPriority.put(perm.getName(), ((CompoundTag) el).getInt("priority"));
				}
			}
			var br = tag.getString("defaultRole");
			if(res.roles.containsKey(br))
				res.startingRole = br;
			else
				res.startingRole = res.roles.keySet().stream().findFirst().get();
			var ml = tag.getCompound("members");
			for(var k : ml.getAllKeys()) {
				if(res.roles.containsKey(k)) {
					var tm = ml.getList(k, Tag.TAG_COMPOUND);
					tm.forEach(v -> {
						res.members.put(new FactionMember((CompoundTag) v), k);
					});
				}
			}
			var lsAllies = tag.getList("allies", Tag.TAG_COMPOUND);
			res.allies.clear();
			lsAllies.forEach(v -> {
				CompoundTag tc = (CompoundTag) v;
				res.allies.put(new FactionMember(tc.getCompound("member")), FactionPerm.fromNBT(tc.getCompound("perms")));
			});

			return res;
		}
		return null;
	}

	public void writeNbt(CompoundTag tag) {
		tag.putUUID("id", id);
		tag.putString("name", name);
		var t3 = new CompoundTag();
		owner.writeNbt(t3);
		tag.put("owner", t3);
		ListTag zones = new ListTag();
		this.areas.forEach(b -> {
			var tg = new CompoundTag();
			b.writeNbt(tg);
			zones.add(tg);
		});
		tag.put("areas", zones);
		ListTag depZones = new ListTag();
		this.deprecatedTerrains.forEach(b -> {
			var tg = new CompoundTag();
			b.writeNbt(tg);
			depZones.add(tg);
		});
		tag.put("deprecatingTerrains", depZones);

		var permLS = new ListTag();
		var memberLs = new CompoundTag();
		for(var p : this.roles.values()) {
			var nb = p.toNBT();
			nb.putInt("priority", this.rolesPriority.getOrDefault(p.getName(), 1));
			permLS.add(nb);
			var membs = getMembersWithRole(p.getName());
			if(!membs.isEmpty()) {
				var ls = new ListTag();
				membs.forEach(c -> {
					var e = new CompoundTag();
					c.writeNbt(e);
					ls.add(e);
				});
				memberLs.put(p.getName(), ls);
			}
		}
		tag.put("roles", permLS);
		tag.putString("defaultRole", this.startingRole);
		tag.put("members", memberLs);
		var lsAl = new ListTag();
		allies.forEach((k, v) -> {
			var e = new CompoundTag();
			var ne = new CompoundTag();
			k.writeNbt(ne);
			e.put("member", ne);
			e.put("perms", v.toNBT());
			lsAl.add(e);
		});
		tag.put("allies", lsAl);
	}

	public List<FactionMember> getMembersWithRole(String role) {
		var res = new ArrayList<FactionMember>();
		this.members.forEach((a, b) -> {
			if(b.equals(role))
				res.add(a);
		});
		return res;
	}

	public List<FactionMember> getMembersWithPerms(Perms... perms) {
		var m1 = new ArrayList<FactionMember>();
		roles.forEach((k, v) -> {
			if(v.isAllowed(perms))
				m1.addAll(this.getMembersWithRole(k));
		});
		m1.add(owner);
		return m1;
	}

	public String getRoleFor(FactionMember m) {
		return members.get(m);
	}

	public boolean addRole(FactionPerm role) {
		if(!roles.containsKey(role.getName())) {
			roles.put(role.getName(), role);
			rolesPriority.put(role.getName(), 1);
			return true;
		}
		return false;
	}

	public void deprecateTerrain(FactionZone zone, LevelAccessor world) {

		removeTerrain(zone, world);
		deprecatedTerrains.add(new DeprecatingFactionZone(zone));
	}

	public List<FactionZone> getTerrainsAt(BlockPos pos) {
		List<FactionZone> r = new ArrayList<>();
		areas.forEach(f -> f.getTerrainsAt(pos, r));
		return r;
	}

	public boolean deprecateTerrain(BlockPos p, LevelAccessor world) {
		var t = getTerrainAt(p);
		return t.map(v -> {
			removeTerrain(v, world);
			deprecatedTerrains.add(new DeprecatingFactionZone(v));
			return true;
		}).orElse(false);
	}

	public void removeTerrain(FactionZone zone, LevelAccessor world) {
		FactionArea areaRem = null;
		FactionArea picked = null;
		List<FactionArea> splited = new ArrayList<>();
		for(FactionArea area : this.areas) {
			if(area.remove(zone)) {
				if(area.isEmpty())
					areaRem = area;
				else {
					splited = area.split();
					picked = area;
				}
				break;
			}
		}
		if(areaRem != null)
			areas.remove(areaRem);
		if(splited.size() > 1) {
			areas.remove(picked);
			areas.addAll(splited);
			if(world instanceof ServerLevel sw) {
				for(ServerPlayer p : sw.players()) {
					if(picked.isIn(p.blockPosition())) {
						inBase.remove(p);
						BaseEventCallBack.LEAVE.invoker().enterOrLeave(p, this);
					}
				}
			}
		}
		if(world instanceof ServerLevel sw) {
			sw.players().forEach(p -> {
				if(zone.isIn(p.blockPosition())) {
					inBase.remove(p);
					BaseEventCallBack.LEAVE.invoker().enterOrLeave(p, this);
				}
			});
			CurrentZonePacket.sendCreativeDebugZoneToAll(sw.getServer());
		}

	}

	public boolean removeTerrainAt(BlockPos p, Level world) {
		var t = getTerrainAt(p);
		return t.map(v -> {
			removeTerrain(v, world);
			return true;
		}).orElse(false);

	}
}
