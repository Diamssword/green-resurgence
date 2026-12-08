package com.diamssword.greenresurgence.systems.lootables;

import com.diamssword.characters.api.ComponentManager;
import java.util.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class Lootable {
	private final Map<ResourceLocation, ResourceLocation> tables = new HashMap<>();
	private final Map<ResourceLocation, List<Tuple<String, Integer>>> statRequirement = new HashMap<>();
	private final Block block;
	private final Block empty;
	private Block connected = null;

	public Lootable(ResourceLocation block, ResourceLocation empty) throws Exception {
		Block b = BuiltInRegistries.BLOCK.get(block);
		Block b1 = BuiltInRegistries.BLOCK.get(empty);
		if(b == null || b == Blocks.AIR)
			throw new Exception();
		this.block = b;
		if(b1 == null)
			b1 = Blocks.AIR;
		this.empty = b1;
	}

	public Lootable(Block block, Block empty) {
		this.block = block;
		this.empty = empty;
	}

	public Lootable setConnected(ResourceLocation block) {
		this.connected = BuiltInRegistries.BLOCK.get(block);
		return this;
	}

	public Block getConnected() {
		return this.connected;
	}

	public boolean asTool(ResourceLocation id) {
		return tables.containsKey(id);
	}

	public Block getEmptyBlock() {
		return empty;
	}

	public Block getBlock() {
		return block;
	}

	public Collection<ResourceLocation> getTables() {
		return tables.values();
	}

	public ResourceLocation getLootForTool(ResourceLocation tool) {
		return tables.get(tool);
	}

	public Lootable addTool(ResourceLocation tool, ResourceLocation lootable) {
		tables.put(tool, lootable);
		return this;
	}

	public boolean playerMeetRequirement(ResourceLocation tool, Player player) {
		var req = statRequirement.get(tool);
		if(req != null) {
			for(var v : req) {
				if(v.getB() <= ComponentManager.getPlayerDatas(player).getStats().getPalier(v.getA()))
					return true;
			}
			return req.isEmpty();
		}
		return true;

	}

	public Lootable addRequirement(ResourceLocation tool, String classe, int min_level) {
		if(!statRequirement.containsKey(tool))
			statRequirement.put(tool, new ArrayList<>());
		statRequirement.get(tool).add(new Tuple<>(classe, min_level));
		return this;
	}

	public CompoundTag toNBT() {
		var comp = new CompoundTag();
		comp.putString("block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
		comp.putString("empty", BuiltInRegistries.BLOCK.getKey(this.empty).toString());
		var ls = new CompoundTag();
		this.tables.forEach((v, t) -> {
			ls.putString(v.toString(), t.toString());
		});
		comp.put("tools", ls);
		return comp;
	}

	public static Lootable fromNBT(CompoundTag comp) throws Exception {
		ResourceLocation b = new ResourceLocation(comp.getString("block"));
		ResourceLocation b1 = new ResourceLocation(comp.getString("empty"));
		var res = new Lootable(b, b1);
		var ls = comp.getCompound("tools");
		ls.getAllKeys().forEach(k -> {
			res.addTool(new ResourceLocation(k), new ResourceLocation(ls.getString(k)));
		});
		return res;
	}
}
