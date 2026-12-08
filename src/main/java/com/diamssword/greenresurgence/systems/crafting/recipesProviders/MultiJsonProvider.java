package com.diamssword.greenresurgence.systems.crafting.recipesProviders;

import com.diamssword.greenresurgence.systems.crafting.SimpleRecipe;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class MultiJsonProvider implements IRecipesProvider {

	private List<SimpleRecipe> recipes = new ArrayList<>();

	@Override
	public Map<String, SimpleRecipe> getRecipes(String id, Level world, Consumer<Block> addBlockToWhitelist) {
		if(recipes != null) {
			var m = new HashMap<String, SimpleRecipe>();
			for(int i = 0; i < recipes.size(); i++) {
				var r = recipes.get(i);
				m.put(id + i, r);
				r.blocksResult().ifPresent(addBlockToWhitelist);
			}
			return m;
		}

		return Map.of();
	}

	@Override
	public void fromJson(JsonObject ob) throws Exception {
		recipes = SimpleRecipe.deserializerMulti(ob);
	}

	@Override
	public void fromNbt(CompoundTag ob) {
		recipes.clear();
		if(ob.contains("ingredients") && ob.contains("results")) {
			var ingredients = IRecipesProvider.unserializeIngredients(ob);
			var ls1 = ob.getList("results", Tag.TAG_COMPOUND);
			for(int i = 0; i < ls1.size(); i++) {
				var res = UniversalResource.fromNBT(ls1.getCompound(i));
				recipes.add(new SimpleRecipe(res, ingredients));
			}
		}
	}


	@Override
	public CompoundTag toNbt() {
		CompoundTag res = new CompoundTag();

		if(recipes != null && !recipes.isEmpty()) {
			IRecipesProvider.serializeIngredients(this.recipes.get(0), res);

			ListTag results = new ListTag();

			recipes.forEach(r -> {
				results.add(r.result(null).toNBT());
			});

			res.put("results", results);
		}

		return res;
	}
}