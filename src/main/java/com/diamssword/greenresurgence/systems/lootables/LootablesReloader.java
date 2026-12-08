package com.diamssword.greenresurgence.systems.lootables;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.DictionaryPackets;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonParseException;
import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class LootablesReloader implements SimpleSynchronousResourceReloadListener {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
	private static final Logger LOGGER = LogUtils.getLogger();
	private Map<Block, Lootable> lootables = new HashMap<>();
	private boolean shouldSync = false;

	public LootablesReloader() {
	}

	public Collection<Lootable> getTables() {
		return lootables.values();
	}

	public Optional<Lootable> getTable(Block g) {
		return Optional.ofNullable(lootables.get(g));
	}

	@Override
	public ResourceLocation getFabricId() {
		return GreenResurgence.asRessource("lootables");
	}

	@Override
	public void onResourceManagerReload(ResourceManager manager) {
		lootables = new HashMap<>();
		var id = GreenResurgence.asRessource("lootables.json");
		var files = manager.getResourceStack(id);
		files.forEach(file -> {
			try {
				BufferedReader reader = file.openAsReader();
				try {
					JsonArray jsonElement = GsonHelper.fromJson(GSON, reader, JsonArray.class);
					jsonElement.forEach(v -> {
						var ob = v.getAsJsonObject();
						if(ob.has("block")) {
							try {
								Lootable table = new Lootable(new ResourceLocation(ob.get("block").getAsString()), new ResourceLocation(ob.get("empty").getAsString()));
								if(ob.has("tables")) {
									var tables = ob.get("tables").getAsJsonObject();
									tables.keySet().forEach(k -> {
										table.addTool(GreenResurgence.asRessource("lootable/tools/" + k), new ResourceLocation(tables.get(k).getAsString()));
									});
								}
								if(ob.has("requirements")) {
									var tables = ob.get("requirements").getAsJsonObject();
									tables.keySet().forEach(k -> {
										var st1 = tables.get(k).getAsString().split(",");
										for(var d : st1) {
											var st = d.split(":");
											if(st.length > 1)
												table.addRequirement(GreenResurgence.asRessource("lootable/tools/" + k), st[0], Integer.parseInt(st[1]));
										}

									});
								}
								if(ob.has("connected")) {
									table.setConnected(new ResourceLocation(ob.get("connected").getAsString()));
								}
								lootables.put(table.getBlock(), table);
							} catch(Exception e) {
								LOGGER.error("Couldn't parse block from file {} for {}", id, ob.get("block").getAsString());
							}
						} else
							LOGGER.error("Empty declaration in file {}", id);
					});
				} finally {
					((Reader) reader).close();
					shouldSync = true;
				}
			} catch(JsonParseException | IOException | IllegalArgumentException exception) {
				LOGGER.error("Couldn't parse data file {} from {}", id, getFabricId(), exception);
			}
		});

	}

	public void worldTick(MinecraftServer server) {
		if(shouldSync) {
			shouldSync = false;
			Channels.serverHandle(server).send(new DictionaryPackets.LootableList(this));
		}
	}

	public static void serializer(FriendlyByteBuf write, LootablesReloader val) {
		ListTag list = new ListTag();

		val.lootables.forEach((u, v) -> {
			list.add(v.toNBT());
		});
		var comp = new CompoundTag();
		comp.put("list", list);
		write.writeNbt(comp);
	}

	public static LootablesReloader unserializer(FriendlyByteBuf read) {

		LootablesReloader loader = new LootablesReloader();
		var comp = read.readNbt();
		var list = comp.getList("list", Tag.TAG_COMPOUND);
		list.forEach(el -> {
			try {
				var t = Lootable.fromNBT((CompoundTag) el);
				loader.lootables.put(t.getBlock(), t);
			} catch(Exception e) {
				LOGGER.error("Couldn't parse packet data for lootable: {}", el, e);
			}
		});
		return loader;
	}
}
