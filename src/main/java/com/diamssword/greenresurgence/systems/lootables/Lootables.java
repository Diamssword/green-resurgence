package com.diamssword.greenresurgence.systems.lootables;

import com.diamssword.greenresurgence.GreenResurgence;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class Lootables {
	public static LootablesReloader loader = new LootablesReloader();
	public static final TagKey<Item> WRENCH = createTool("wrench");
	public static final TagKey<Item> HAMMER = createTool("hammer");
	public static final TagKey<Item> HAND = createTool("hand");
	public static final TagKey<Item> CONTAINER = createTool("container");
	public static final ResourceLocation ANY_LOOTABLEFN = GreenResurgence.asRessource("any_lootable");

	private static TagKey<Item> createTool(String name) {
		return TagKey.create(Registries.ITEM, GreenResurgence.asRessource("lootable/tools/" + name));
	}

	public static boolean isGoodTool(Block b, ResourceLocation tool) {
		return loader.getTable(b).map(lootable -> lootable.asTool(tool)).orElse(false);
	}

	public static boolean meetRequirement(Block b, ResourceLocation tool, Player player) {

		return loader.getTable(b).map(lootable -> {
					if(lootable.asTool(tool)) {
						var req = lootable.playerMeetRequirement(tool, player);
						if(req)
							return true;
						else {
							player.displayClientMessage(Component.translatable("message.green_resurgence.loot.error.experience"), true);
							return false;
						}
					}
					return false;
				}
		).orElse(false);
	}

	public static ResourceLocation getTableForBlock(Block b, ResourceLocation tool) {
		var val = loader.getTable(b);
		if(val.isPresent() && val.get().asTool(tool)) {
			return val.get().getLootForTool(tool);
		}
		return null;
	}

	public static Block getEmptyBlock(Block b) {
		return loader.getTable(b).map(Lootable::getEmptyBlock).orElse(Blocks.AIR);

	}


}

