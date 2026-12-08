package com.diamssword.greenresurgence.datagen;

import com.diamssword.greenresurgence.GreenResurgence;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.BlockModelGenerators;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

public class AdvancedModelGenerator {
	public static Map<Block, ResourceLocation> fluidLikes = new HashMap<>();

	public static void create(BlockModelGenerators gen) {
		fluidLikes.forEach((k, v) -> {
			var id = BuiltInRegistries.BLOCK.getKey(k);
			var key = TextureSlot.create("0");
			for(int i = 1; i < 9; i++) {
				int ind = i * 2;
				new ModelTemplate(Optional.of(GreenResurgence.asRessource("block/fluidlike/base/" + ind)), Optional.empty(), key)
						.create(GreenResurgence.asRessource("block/fluidlike/" + id.getPath() + "/" + i), TextureMapping.singleSlot(key, v), gen.modelOutput);
				new ModelTemplate(Optional.of(GreenResurgence.asRessource("block/fluidlike/base/" + ind + "_off")), Optional.empty(), key)
						.create(GreenResurgence.asRessource("block/fluidlike/" + id.getPath() + "/" + i + "_off"), TextureMapping.singleSlot(key, v), gen.modelOutput);
			}
			gen.blockStateOutput.accept(new SchematicBlockStateSupplier(k, "fluidlike", Map.of("sub", id.getPath())));


		});
	}
}
