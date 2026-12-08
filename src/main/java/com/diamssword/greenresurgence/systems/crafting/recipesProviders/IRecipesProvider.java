package com.diamssword.greenresurgence.systems.crafting.recipesProviders;

import com.diamssword.greenresurgence.systems.crafting.SimpleRecipe;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public interface IRecipesProvider {

	public Map<String, SimpleRecipe> getRecipes(String id, Level world, Consumer<Block> addBlockToWhitelist);

	public void fromJson(JsonObject ob) throws Exception;

	public void fromNbt(CompoundTag ob);

	public CompoundTag toNbt();

	public static List<UniversalResource> unserializeIngredients(CompoundTag nbt) {
		var ingredients = new ArrayList<UniversalResource>();
		if(nbt.contains("ingredients")) {
			var ls = nbt.getList("ingredients", Tag.TAG_COMPOUND);
			for(int i = 0; i < ls.size(); i++) {
				ingredients.add(UniversalResource.fromNBT(ls.getCompound(i)));
			}
		}
		return ingredients;
	}

	public static CompoundTag serializeIngredients(SimpleRecipe recipe, CompoundTag tag) {
		ListTag ingredients = new ListTag();

		recipe.ingredients(null).forEach(v -> ingredients.add(v.toNBT()));

		tag.put("ingredients", ingredients);
		return tag;
	}
}
