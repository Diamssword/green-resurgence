package com.diamssword.greenresurgence.structure;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.blocks.MainStructureBlock;
import com.diamssword.greenresurgence.items.StructurePlacerItem;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public class MultiblockInstance {

	public final MainStructureBlock block;
	public final StructurePlacerItem placer;

	public final String name;

	public MultiblockInstance(String name, @Nullable ResourceLocation structurePath, boolean centered) {
		block = new MainStructureBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion());
		placer = new StructurePlacerItem(new OwoItemSettings().group(MItems.GROUP).tab(3), structurePath != null ? structurePath : new ResourceLocation(GreenResurgence.ID + ":placer/" + name), centered);
		this.name = name;
	}
}
