package com.diamssword.greenresurgence.systems.crafting.recipesProviders;

import com.diamssword.greenresurgence.systems.crafting.SimpleRecipe;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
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
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class CreativeTabJsonProvider implements IRecipesProvider {

	protected List<UniversalResource> ingredients = new ArrayList<>();
	protected List<ResourceLocation> tabs = new ArrayList<>();
	protected boolean ignoreFullBlocks = true;
	protected boolean blocksOnly = true;

	@Override
	public Map<String, SimpleRecipe> getRecipes(String id, Level world, Consumer<Block> addBlockToWhitelist) {
		var recipes = createRecipes(world, addBlockToWhitelist);
		var m = new HashMap<String, SimpleRecipe>();
		recipes.forEach((k, v) -> m.put(id + "_" + k, v));

		return m;

	}

	@Override
	public void fromJson(JsonObject ob) throws Exception {
		tabs.clear();
		var tabs = ob.get("tabs").getAsJsonArray();
		tabs.forEach(e -> {
			var tabId = new ResourceLocation(e.getAsString());
			this.tabs.add(tabId);
		});
		ingredients = SimpleRecipe.deserializeIngredients(ob);
		if(ob.has("ignoreFullBlocks"))
			this.ignoreFullBlocks = ob.get("ignoreFullBlocks").getAsBoolean();
		if(ob.has("blocksOnly"))
			this.blocksOnly = ob.get("blocksOnly").getAsBoolean();
	}

	protected Map<String, SimpleRecipe> createRecipes(Level world, Consumer<Block> addBlockToWhitelist) {
		Map<String, SimpleRecipe> recipes = new HashMap<>();
		tabs.forEach(e -> {
			var entry = BuiltInRegistries.CREATIVE_MODE_TAB.getHolder(ResourceKey.create(Registries.CREATIVE_MODE_TAB, e));
			entry.ifPresent(tab -> {
				tab.value().getDisplayItems().forEach(st -> {
					if(!blocksOnly || st.getItem() instanceof BlockItem be) {
						var flg = true;
						Block block = st.getItem() instanceof BlockItem be ? be.getBlock() : null;
						if(ignoreFullBlocks && st.getItem() instanceof BlockItem be) {
							flg = !be.getBlock().defaultBlockState().isCollisionShapeFullBlock(world, BlockPos.ZERO);
						}
						if(flg) {
							var id = BuiltInRegistries.ITEM.getKey(st.getItem()).toDebugFileName();
							recipes.put(id, new SimpleRecipe(UniversalResource.fromItem(st), ingredients));
							addBlockToWhitelist.accept(block);

						}
					}
				});
			});
		});
		return recipes;
	}

	@Override
	public void fromNbt(CompoundTag ob) {
		tabs.clear();
		if(ob.contains("ingredients") && ob.contains("tabs")) {
			var ls1 = ob.getList("tabs", Tag.TAG_STRING);
			ls1.forEach(l -> {
				if(l instanceof StringTag st)
					tabs.add(new ResourceLocation(st.getAsString()));
			});
			this.blocksOnly = ob.getBoolean("blocksOnly");
			this.ignoreFullBlocks = ob.getBoolean("ignoreFull");
			ingredients = IRecipesProvider.unserializeIngredients(ob);
		}

	}


	@Override
	public CompoundTag toNbt() {
		CompoundTag res = new CompoundTag();

		if(!ingredients.isEmpty()) {
			ListTag ing = new ListTag();

			this.ingredients.forEach(v -> ing.add(v.toNBT()));
			res.putBoolean("ignoreFull", ignoreFullBlocks);
			res.putBoolean("blocksOnly", blocksOnly);
			res.put("ingredients", ing);
			ListTag tabs = new ListTag();
			this.tabs.forEach(r -> tabs.add(StringTag.valueOf(r.toString())));
			res.put("tabs", tabs);
		}

		return res;
	}
}