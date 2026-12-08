package com.diamssword.greenresurgence.systems.lootables;

import com.diamssword.greenresurgence.GreenResurgence;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class TableHelper {

	private static final Map<ResourceLocation, LootTable.Builder> tables = new HashMap<>();

	public static ResourceLocation create(String name, LootTable.Builder loottable) {
		var id = GreenResurgence.asRessource("lootable/" + name);
		tables.put(id, loottable);
		return id;
	}

	public static void generate(BiConsumer<ResourceLocation, LootTable.Builder> exporter) {
		tables.forEach(exporter);

	}


	public static LootPoolSingletonContainer.Builder<?> item(ResourceLocation item, int min, int max, boolean byToolLevel) {
		return LootItem.lootTableItem(BuiltInRegistries.ITEM.get(item)).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
	}

	public static LootPoolSingletonContainer.Builder<?> item(Item item, int min, int max, boolean byToolLevel) {
		return LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max)));
	}

	public static LootPool.Builder fixed(int min, int max, boolean byToolLevel) {
		return LootPool.lootPool().setRolls(UniformGenerator.between(min, max));
	}

	public static ToolTableMaterial simple(int min, int max, boolean byToolLevel) {
		return new ToolTableMaterial(min, max, byToolLevel);
	}

	public static ToolTableMaterial simple(int max) {
		return new ToolTableMaterial(1, max, false);
	}

	public static class ToolTableMaterial {
		private final LootPool.Builder pool;

		private ToolTableMaterial(int min, int max, boolean byToolLevel) {
			pool = LootPool.lootPool().setRolls(UniformGenerator.between(min, max));
		}

		public ToolTableMaterial add(Item item, int min, int max, boolean byToolLevel) {
			pool.add(LootItem.lootTableItem(item).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max))));
			return this;
		}

		public ToolTableMaterial add(Item item, int min, int max, int weight, boolean byToolLevel) {

			pool.add(LootItem.lootTableItem(item).setWeight(weight).apply(SetItemCountFunction.setCount(UniformGenerator.between(min, max))));
			return this;
		}

		public ToolTableMaterial addAir(int weight) {
			pool.add(LootItem.lootTableItem(Items.AIR).setWeight(weight));
			return this;
		}

		public ToolTableMaterial add(Item item, int min, int max, int weight) {
			return this.add(item, min, max, weight, false);
		}

		public ToolTableMaterial add(Item item, int min, int max) {
			return this.add(item, min, max, false);
		}

		public LootTable.Builder build() {
			return LootTable.lootTable().withPool(pool);
		}
	}
}
