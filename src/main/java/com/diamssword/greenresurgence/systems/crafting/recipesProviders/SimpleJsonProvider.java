package com.diamssword.greenresurgence.systems.crafting.recipesProviders;

import com.diamssword.greenresurgence.systems.crafting.SimpleRecipe;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.google.gson.JsonObject;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class SimpleJsonProvider implements IRecipesProvider {

	private SimpleRecipe recipe;

	@Override
	public Map<String, SimpleRecipe> getRecipes(String id, Level world, Consumer<Block> addBlockToWhitelist) {
		if(recipe != null) {
			recipe.blocksResult().ifPresent(addBlockToWhitelist);
			return Map.of(id, recipe);
		}
		return Map.of();
	}

	@Override
	public void fromJson(JsonObject ob) throws Exception {
		recipe = SimpleRecipe.deserializer(ob);
	}

	@Override
	public void fromNbt(CompoundTag ob) {
		if(ob.contains("ingredients") && ob.contains("result")) {
			var ingredients = IRecipesProvider.unserializeIngredients(ob);
			var res = UniversalResource.fromNBT(ob.getCompound("result"));
			recipe = new SimpleRecipe(res, ingredients);
		}
	}

	@Override
	public CompoundTag toNbt() {
		CompoundTag res = new CompoundTag();

		if(recipe != null) {
			IRecipesProvider.serializeIngredients(recipe, res);
			res.put("result", recipe.result(null).toNBT());
		}

		return res;
	}
}
