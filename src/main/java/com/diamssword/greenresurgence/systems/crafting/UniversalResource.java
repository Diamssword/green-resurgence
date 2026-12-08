package com.diamssword.greenresurgence.systems.crafting;

import com.google.gson.JsonObject;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

public class UniversalResource implements IRessourceDisplay {
	@Override
	public UniversalResource getDisplay(@Nullable Player player) {
		return this;
	}

	public enum Type {
		item(true, false),
		fluid(false, true),
		itemtag(true, false),
		fluidtag(false, true),
		time(false, false),
		energy(false, false);

		private Type(boolean isItem, boolean isFluid) {
			this.isItem = isItem;
			this.isFluid = isFluid;
		}

		public final boolean isFluid;
		public final boolean isItem;

	}

	private ItemStack[] itemCache = new ItemStack[]{ItemStack.EMPTY};
	private Fluid[] fluidCache = new Fluid[]{};
	private final int count;

	private CompoundTag data;
	private final ResourceLocation item;
	private final Type type;

	public static UniversalResource fromItemTag(TagKey<Item> key, int count) {
		return new UniversalResource(Type.itemtag, key.location(), count, null);
	}

	public static UniversalResource fromItemTag(TagKey<Item> key, int count, CompoundTag tag) {
		return new UniversalResource(Type.itemtag, key.location(), count, tag);
	}

	public static UniversalResource fromItemOpti(ItemStack stack) {
		return new UniversalResource(stack);
	}

	public static UniversalResource fromItem(ItemStack stack) {
		return new UniversalResource(Type.item, BuiltInRegistries.ITEM.getKey(stack.getItem()), stack.getCount(), null);
	}

	public static UniversalResource fromItem(ResourceLocation itemId) {
		return new UniversalResource(Type.item, itemId, 1, null);
	}

	public static UniversalResource fromItem(ItemStack stack, CompoundTag tag) {
		return new UniversalResource(Type.item, BuiltInRegistries.ITEM.getKey(stack.getItem()), stack.getCount(), tag);
	}

	protected UniversalResource(ItemStack stack) {
		this.count = stack.getCount();
		this.data = stack.getTag();
		this.item = new ResourceLocation("empty");
		this.type = Type.item;
		this.itemCache = new ItemStack[]{stack};
	}

	protected UniversalResource(Type type, ResourceLocation id, int count, @Nullable CompoundTag tag) {
		this.count = count;
		this.data = tag;
		this.item = id;
		this.type = type;
		fillCache();
	}

	public Type getType() {
		return type;
	}

	private void fillCache() {
		if(this.type == Type.item) {
			itemCache = new ItemStack[]{buildItemStack(this.item)};
		} else if(type == Type.itemtag) {
			var r = new ArrayList<ItemStack>();
			BuiltInRegistries.ITEM.getTagOrEmpty(TagKey.create(Registries.ITEM, item)).forEach(i -> {
				i.unwrapKey().ifPresent(v -> {
					r.add(buildItemStack(v.location()));
				});
			});
			if(r.isEmpty()) {
				BuiltInRegistries.BLOCK.getTagOrEmpty(TagKey.create(Registries.BLOCK, item)).forEach(i -> {
					i.unwrapKey().ifPresent(v -> {
						r.add(buildItemStack(v.location()));
					});
				});
			}
			itemCache = r.toArray(new ItemStack[0]);
		} else if(type == Type.fluid) {
			fluidCache = new Fluid[]{BuiltInRegistries.FLUID.get(this.item)};
		} else if(type == Type.fluidtag) {

			var r = new ArrayList<Fluid>();
			BuiltInRegistries.FLUID.getTagOrEmpty(TagKey.create(Registries.FLUID, item)).forEach(i -> {
				i.unwrapKey().ifPresent(v -> {
					r.add(BuiltInRegistries.FLUID.get(v.location()));
				});
			});
			fluidCache = r.toArray(new Fluid[0]);
		}
	}

	private ItemStack buildItemStack(ResourceLocation id) {
		var i = new ItemStack(BuiltInRegistries.ITEM.get(id), this.count);
		if(this.data != null)
			i.setTag(this.data);
		return i;
	}

	/**
	 * Only implemented for item types for now
	 */
	public UniversalResource withCustomName(@Nullable Component name) {
		if(data == null)
			data = new CompoundTag();
		CompoundTag nbtCompound = data.getCompound(ItemStack.TAG_DISPLAY);
		data.put(ItemStack.TAG_DISPLAY, nbtCompound);
		if(name != null) {
			nbtCompound.putString(ItemStack.TAG_DISPLAY_NAME, Component.Serializer.toJson(name));
		} else {
			nbtCompound.remove(ItemStack.TAG_DISPLAY_NAME);
		}
		fillCache();
		return this;
	}

	/**
	 * Add lore to the item
	 * Only implemented for item types for now
	 *
	 * @param lorelines if empty, remove all lore
	 */
	public UniversalResource withLore(Component... lorelines) {
		if(data == null)
			data = new CompoundTag();
		CompoundTag nbtCompound = data.getCompound(ItemStack.TAG_DISPLAY);
		data.put(ItemStack.TAG_DISPLAY, nbtCompound);
		if(lorelines.length > 0) {
			var ls = new ListTag();
			for(Component loreline : lorelines) {
				ls.add(StringTag.valueOf(Component.Serializer.toJson(loreline)));
			}
			nbtCompound.put(ItemStack.TAG_LORE, ls);
		} else {
			nbtCompound.remove(ItemStack.TAG_LORE);
		}
		fillCache();
		return this;
	}

	public Fluid[] getAllFluids() {
		return this.fluidCache;
	}

	public ItemStack[] getAllStacks() {
		return this.itemCache;
	}

	public ResourceLocation getID() {
		return item;
	}

	public ResourceLocation[] getAllPossibleIds() {
		if(type == Type.itemtag) {
			var r = new ResourceLocation[itemCache.length];
			for(int i = 0; i < r.length; i++) {
				r[i] = BuiltInRegistries.ITEM.getKey(itemCache[i].getItem());
			}
			return r;
		}
		if(type == Type.fluidtag) {
			var r = new ResourceLocation[fluidCache.length];
			for(int i = 0; i < r.length; i++) {
				r[i] = BuiltInRegistries.FLUID.getKey(fluidCache[i]);
			}
			return r;
		}
		return new ResourceLocation[]{getID()};
	}

	/**
	 * @return send back an ItemStrack or ItemStack.EMPTY if the resource is not available as an item. Always return the first item present
	 */
	public ItemStack asItem() {
		if(type.isItem) {
			return itemCache[0].copy();
		}
		return ItemStack.EMPTY.copy();
	}

	public Optional<Fluid> asFluid() {
		if(type.isFluid) {
			return Optional.of(fluidCache[0]);
		}
		return Optional.empty();
	}

	/**
	 *
	 * @param time a moving float based on deltatick
	 * @return a variant of the itemstack (used for use with tags for example)
	 */
	public ItemStack getCurrentItem(float time) {
		ItemStack[] itemStacks = this.itemCache;
		return itemStacks.length == 0 ? ItemStack.EMPTY : itemStacks[Mth.floor(time / 30.0F) % itemStacks.length].copy();
	}

	/**
	 *
	 * @param time a moving float based on deltatick
	 * @return a variant of the fluid
	 */
	public Optional<Fluid> getCurrentFluid(float time) {
		Fluid[] itemStacks = this.fluidCache;
		return itemStacks.length == 0 ? Optional.empty() : Optional.of(itemStacks[Mth.floor(time / 30.0F) % itemStacks.length]);
	}

	public int getAmount() {
		return count;
	}

	public Component getName() {
		if(type.isItem)
			return asItem().getHoverName();
		if(type.isFluid)
			return asFluid().get().defaultFluidState().createLegacyBlock().getBlock().getName();
		return Component.nullToEmpty("Energy");
	}

	public Component getName(float time) {
		if(type.isItem)
			return getCurrentItem(time).getHoverName();
		if(type.isFluid) {
			var f = getCurrentFluid(time);
			if(f.isPresent())
				return f.get().defaultFluidState().createLegacyBlock().getBlock().getName();
			else
				return Component.nullToEmpty("(Fluid Manquant)");
		}

		return Component.nullToEmpty("⚡ Energie");
	}

	public CompoundTag extra() {
		return this.data;
	}

	@Override
	public boolean equals(Object obj) {
		if(obj instanceof UniversalResource re) {
			if(re.type == this.type && re.item.equals(this.item) && re.count == this.count) {
				if(re.extra() == null && this.extra() == null)
					return true;
				if(re.extra() != null && this.extra() != null)
					return re.extra().equals(this.extra());
				return false;
			}
		}
		return false;
	}

	@Override
	public int hashCode() {
		return this.type.hashCode() + this.getID().hashCode() + this.count;
	}

	public static UniversalResource deserializer(JsonObject ob) throws Exception {

		var type = Type.item;
		var name = "";
		if(ob.has("type")) {
			switch(ob.get("type").getAsString()) {
				case "tag" -> type = Type.itemtag;
				case "fluid" -> type = Type.fluid;
				case "fluidtag" -> type = Type.fluidtag;
				case "energy" -> type = Type.energy;
				case "time" -> type = Type.time;
			}
		}
		if((type.isFluid || type.isItem) && !ob.has("name"))
			throw new Exception("Ingredient is missing 'name' field");
		else if(ob.has("name"))
			name = ob.get("name").getAsString();
		else
			name = type.toString().toLowerCase();
		CompoundTag tag = null;
		int c = 1;
		if(ob.has("count"))
			c = ob.get("count").getAsInt();
		if(ob.has("nbt")) {
			tag = TagParser.parseTag(ob.get("nbt").getAsString());
		}
		return new UniversalResource(type, new ResourceLocation(name), c, tag);
	}

	public CompoundTag toNBT() {
		var res = new CompoundTag();
		res.putString("name", item.toString());
		switch(type) {
			case item -> res.putString("type", "item");
			case fluid -> res.putString("type", "fluid");
			case itemtag -> res.putString("type", "tag");
			case fluidtag -> res.putString("type", "fluidTag");
			case time -> res.putString("type", "time");
			case energy -> res.putString("type", "energy");
		}
		res.putInt("count", this.count);
		if(data != null)
			res.put("nbt", data);
		return res;
	}

	public static UniversalResource fromNBT(CompoundTag tag) {
		var id = new ResourceLocation(tag.getString("name"));
		var type = Type.item;
		switch(tag.getString("type")) {
			case "fluid" -> type = Type.fluid;
			case "tag" -> type = Type.itemtag;
			case "fluidTag" -> type = Type.fluidtag;
			case "energy" -> type = Type.energy;
			case "time" -> type = Type.time;
		}
		var count = tag.getInt("count");
		CompoundTag extra = null;
		if(tag.contains("nbt"))
			extra = tag.getCompound("nbt");
		return new UniversalResource(type, id, count, extra);
	}

	public JsonObject serializer() {
		var res = new JsonObject();
		res.addProperty("name", item.toString());
		switch(type) {
			case item -> res.addProperty("type", "item");
			case fluid -> res.addProperty("type", "fluid");
			case itemtag -> res.addProperty("type", "tag");
			case fluidtag -> res.addProperty("type", "fluidtag");
			case energy -> res.addProperty("type", "energy");
			case time -> res.addProperty("type", "time");
		}
		res.addProperty("count", this.count);
		if(data != null)
			res.addProperty("nbt", data.toString());
		return res;
	}
}
