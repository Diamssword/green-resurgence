package com.diamssword.greenresurgence.datagen;

import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.genericBlocks.GenericBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.BlockTags;
import java.util.concurrent.CompletableFuture;

public class BlockTagGenerator extends FabricTagProvider.BlockTagProvider {
	public BlockTagGenerator(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> completableFuture) {
		super(output, completableFuture);

	}

	@Override
	protected void addTags(HolderLookup.Provider arg) {
		GenericBlocks.sets.forEach(set -> {
			set.tagGenerator(this::getOrCreateTagBuilder);
		});
		getOrCreateTagBuilder(BlockTags.CLIMBABLE).add(MBlocks.DEPLOYABLE_LADDER);
		getOrCreateTagBuilder(BlockTags.LEAVES).add(MBlocks.EGIDE_VINES);
		getOrCreateTagBuilder(BlockTags.LEAVES).add(MBlocks.EGIDE_LEAVES);

	}
}
