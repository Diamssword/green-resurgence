package com.diamssword.greenresurgence.datagen;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.Shields;
import com.diamssword.greenresurgence.items.materials.MaterialSet;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import java.util.concurrent.CompletableFuture;

public class ItemTagGenerator extends FabricTagProvider.ItemTagProvider {

	public static TagKey<Item> SHIELD = TagKey.create(Registries.ITEM, new ResourceLocation("c", "shields"));
	public static TagKey<Item> DURABILITY = TagKey.create(Registries.ITEM, new ResourceLocation("enchantable/durability"));

	public ItemTagGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
		super(output, completableFuture);

	}

	@Override
	protected void addTags(HolderLookup.Provider arg) {
		//getOrCreateTagBuilder(Lootables.HAMMER).add(Weapons.SLEDGEHAMMER);
		//getOrCreateTagBuilder(Lootables.WRENCH).add(Weapons.WRENCH);
		MaterialSet.sets.forEach((m, s) -> {
			s.getItems().forEach(i -> {
				getOrCreateTagBuilder(TagKey.create(Registries.ITEM, GreenResurgence.asRessource("materials/" + s.material + "/" + i.tier))).add(i);
			});
		});
		getOrCreateTagBuilder(DURABILITY).add(Shields.specialRenderRegister.toArray(new Item[0]));
		getOrCreateTagBuilder(SHIELD).add(Shields.specialRenderRegister.toArray(new Item[0]));
	}
}
