package com.diamssword.greenresurgence.systems.crafting.recipesProviders;

import com.diamssword.greenresurgence.systems.crafting.SimpleRecipe;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class CreativeTabConquest extends CreativeTabJsonProvider {
	protected List<String> tags = new ArrayList<>();

	@Override
	protected Map<String, SimpleRecipe> createRecipes(Level world, Consumer<Block> addBlockToWhitelist) {
		Map<String, SimpleRecipe> recipes = new HashMap<>();
		var trueTags = tags.stream().map(t -> TagKey.create(Registries.BLOCK, new ResourceLocation(t))).toList();
		tabs.forEach(e -> {
			var entry = BuiltInRegistries.CREATIVE_MODE_TAB.getHolder(ResourceKey.create(Registries.CREATIVE_MODE_TAB, e));
			entry.ifPresent(tab -> {
				tab.value().getDisplayItems().forEach(st -> {
					if(st.getItem() instanceof BlockItem be) {
						if(be.getBlock().defaultBlockState().isCollisionShapeFullBlock(world, BlockPos.ZERO) && trueTags.stream().anyMatch(t -> be.getBlock().defaultBlockState().is(t))) {
							var id = BuiltInRegistries.ITEM.getKey(st.getItem()).toDebugFileName();
							recipes.put(id, new SimpleRecipe(UniversalResource.fromItem(st).withCustomName(Component.literal("[Material] ").append(st.getHoverName())).withLore(Component.literal("This is just craft material"), Component.literal("You can craft it into useful shapes \n on the stonework table")), ingredients));
						}
					}
				});
			});
		});
		return recipes;
	}

	@Override
	public void fromNbt(CompoundTag ob) {
		super.fromNbt(ob);
		var strL = ob.getList("tags", Tag.TAG_STRING);
		tags = new ArrayList<>();
		for(Tag nbtElement : strL) {
			tags.add(nbtElement.getAsString());
		}
	}

	@Override
	public CompoundTag toNbt() {
		var o = super.toNbt();
		var ls = new ListTag();
		for(String material : tags) {
			ls.add(StringTag.valueOf(material));
		}
		o.put("tags", ls);
		return o;
	}

	@Override
	public void fromJson(JsonObject ob) throws Exception {
		super.fromJson(ob);
		if(ob.has("tags"))
			this.tags = ob.get("tags").getAsJsonArray().asList().stream().map(JsonElement::getAsString).toList();
	}
}