package com.diamssword.greenresurgence.datagen;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.genericBlocks.GenericBlockSet;
import com.diamssword.greenresurgence.genericBlocks.GenericBlocks;
import com.diamssword.greenresurgence.items.materials.MaterialSet;
import com.diamssword.greenresurgence.systems.equipement.Equipments;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricModelProvider;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class ModelGenerator extends FabricModelProvider {
	public static Map<Item, ResourceLocation> textureItemModels = new HashMap<>();
	public static Map<ResourceLocation, Item> blockItems = new HashMap<>();

	public static void createTextureItemModel(Item item, ResourceLocation texture) {
		textureItemModels.put(item, texture);
	}

	public ModelGenerator(FabricDataOutput generator) {
		super(generator);
	}

	@Override
	public void generateBlockStateModels(BlockModelGenerators blockStateModelGenerator) {

		for(GenericBlockSet set : GenericBlocks.sets) {
			set.modelGenerator(blockStateModelGenerator);
		}
		AdvancedModelGenerator.fluidLikes.put(MBlocks.SLUDGE, GreenResurgence.asRessource("block/sludge"));
		AdvancedModelGenerator.create(blockStateModelGenerator);
	}

	@Override
	public void generateItemModels(ItemModelGenerators itemModelGenerator) {
		for(GenericBlockSet set : GenericBlocks.sets) {
			set.modelGenerator(itemModelGenerator);
		}
		blockItems.forEach((k, v) -> {
			itemModelGenerator.generateFlatItem(v, new ModelTemplate(Optional.of(new ResourceLocation(k.getNamespace(), "block/" + k.getPath())), Optional.empty()));
		});
		textureItemModels.forEach((i, v) -> {
			new ModelTemplate(Optional.of(new ResourceLocation("item/generated")), Optional.empty(), TextureSlot.LAYER0)
					.create(ModelLocationUtils.getModelLocation(i), TextureMapping.layer0(v), itemModelGenerator.output);
		});
		Equipments.equipments.forEach((k, v) -> {
			v.forEach((k1, v1) -> {
				var it = v1.getEquipmentItem();
				itemModelGenerator.generateFlatItem(it, new DevModelCopy("items/gecko_delegated", new HashMap<>()));

			});
		});
		MaterialSet.registerModels(itemModelGenerator);
	}
}
