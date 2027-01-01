package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.blockEntities.ModBlockEntity;
import com.diamssword.greenresurgence.blocks.*;
import com.diamssword.greenresurgence.blocks.SpawnerBlock;
import com.diamssword.greenresurgence.blocks.natural.EgideLeaves;
import com.diamssword.greenresurgence.blocks.natural.EgideVines;
import com.diamssword.greenresurgence.blocks.natural.RedSmokeFlower;
import com.diamssword.greenresurgence.datagen.BlockLootGenerator;
import com.diamssword.greenresurgence.datagen.ModelGenerator;
import com.diamssword.greenresurgence.genericBlocks.GenericBlocks;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import io.wispforest.owo.registration.reflect.BlockRegistryContainer;
import net.fabricmc.fabric.api.object.builder.v1.block.FabricBlockSettings;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.Vec3;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;

public class MBlocks implements BlockRegistryContainer {

	@NoItemGroup
	public static final LootedBlock LOOTED_BLOCK = new LootedBlock(BlockBehaviour.Properties.of().noOcclusion().noLootTable().strength(1, 99999).isSuffocating(Blocks::never));
	@DiamsGroup
	public static final ConnectorBlock CONNECTOR = new ConnectorBlock(BlockBehaviour.Properties.of().noOcclusion().strength(1, 99999).isSuffocating(Blocks::never), new Vec3(0, 0.25, 0));
	@DiamsGroup
	public static final ConnectorBlock ELECTRICAL_POWER_COIL = new ConnectorBlock(BlockBehaviour.Properties.of().noOcclusion().strength(1, 99999).isSuffocating(Blocks::never), new Vec3(0, 0.8, 0));

	@DiamsGroup
	public static final MetroCorridorFull METRO_CORRIDOR = new MetroCorridorFull(BlockBehaviour.Properties.of().sound(SoundType.METAL), 0);
	@DiamsGroup
	public static final MetroCorridorFull METRO_CORRIDOR_SLAB = new MetroCorridorFull(BlockBehaviour.Properties.of().sound(SoundType.METAL), 1);
	@DiamsGroup
	public static final MetroCorridorFull METRO_CORRIDOR_SLAB_INVERT = new MetroCorridorFull(BlockBehaviour.Properties.of().sound(SoundType.METAL), 2);
	@DiamsGroup
	public static final LayerModelBlock CEREALS = new LayerModelBlock(BlockBehaviour.Properties.of().sound(SoundType.CANDLE)) {
		public int layers() {
			return 10;
		}
	};
	@DiamsGroup
	public static final LayerModelBlock TRASH_BAGS = new LayerModelBlock(BlockBehaviour.Properties.of().sound(SoundType.CANDLE)) {
		public int layers() {
			return 10;
		}
	};
	@DiamsGroup
	public static final LayerModelBlock BOOK_VERTICAL_A = new LayerModelBlock(BlockBehaviour.Properties.of().sound(SoundType.CANDLE)) {
		public int layers() {
			return 6;
		}
	};
	@DiamsGroup
	public static final LayerModelBlock BOOK_VERTICAL_B = new LayerModelBlock(BlockBehaviour.Properties.of().sound(SoundType.CANDLE)) {
		public int layers() {
			return 6;
		}
	};
	@DiamsGroup
	public static final LayerModelBlock MILK_CARDBOARD = new LayerModelBlock(BlockBehaviour.Properties.of().sound(SoundType.CANDLE)) {
		public int layers() {
			return 10;
		}
	};
	//public static final StructureBlock STRUCTURE_BLOCK =new StructureBlock(FabricBlockSettings.create().resistance(20000).solidBlock((_1, __, ___)->false).nonOpaque());
	//public static final SmartStructureBlock STRUCTURE_BLOCK_SMART =new SmartStructureBlock(FabricBlockSettings.create().resistance(20000).solidBlock((_1, __, ___)->false).nonOpaque());
	@NoDrop
	public static final ItemBlock ITEM_BLOCK = new ItemBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion());
	@NoDrop
	public static final LootableItemBlock LOOT_ITEM_BLOCK = new LootableItemBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion());
	@DiamsGroup
	public static final ShelfBlock SHELF_BLOCK = new ShelfBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion(), false) {
		@Override
		public boolean hasBottomLogic() {
			return true;
		}

	};
	@DiamsGroup
	public static final ShelfBlock SIDEWAY_SHELF_BLOCK = new SideShelfBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion());
	@DiamsGroup
	public static final ShelfBlock WOOD_CRATE_SHELF_BLOCK = new SideShelfBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion());
	@DiamsGroup
	public static final ShelfBlock ICE_COOLER_SHELF_RIGHT = new ShelfBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion(), true);
	@DiamsGroup
	public static final ShelfBlock ICE_COOLER_SHELF_LEFT = new ShelfBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion(), true);
	@DiamsGroup
	public static final ShelfBlock PLASTIC_TRASH_CAN_BROWN = new ShelfBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion(), true);
	public static final ImageBlock IMAGE_BLOCK = new ImageBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion());

	public static final Block SHADOW_BLOCk = new TintedGlassBlock(FabricBlockSettings.of().noOcclusion().strength(-1.0F, 3600000.0F).noLootTable().isValidSpawn(Blocks::never)) {
		public RenderShape getRenderShape(BlockState state) {
			return RenderShape.INVISIBLE;
		}
	};
	@ModelGen
	public static final BaseStorageBlock BASE_CRATE_T1 = new BaseStorageBlock(FabricBlockSettings.of().randomTicks().explosionResistance(20000).sound(SoundType.WOOD), 9);
	@ModelGen
	public static final BaseStorageBlock BASE_CRATE_T2 = new BaseStorageBlock(FabricBlockSettings.of().randomTicks().explosionResistance(20000).sound(SoundType.WOOD), 18);
	@ModelGen
	public static final CrafterBlock CRAFTER = new CrafterBlock();
	@ModelGen
	public static final StoneCutterBlock STONE_CUTTER = new StoneCutterBlock();
	@ModelGen
	public static final GeneratorBlock GENERATOR_T1 = new GeneratorBlock(FabricBlockSettings.of());
	@NoItemGroup
	public static final DeployableLadderBlock DEPLOYABLE_LADDER = new DeployableLadderBlock(FabricBlockSettings.of().explosionResistance(20000).sound(SoundType.WOOL));
	@ModelGen
	public static final ClaimBlock NANOTEK_GENERATOR_RELAY = new ClaimBlock(FabricBlockSettings.of().noOcclusion().explosionResistance(100).sound(SoundType.METAL));
	@ModelGen
	public static final NanoGeneratorBlock NANOTEK_GENERATOR_BIG_ANTENNA = new NanoGeneratorBlock(FabricBlockSettings.of().noOcclusion().explosionResistance(100).sound(SoundType.METAL), NanoGeneratorBlock.HITBOX.small);
	@ModelGen
	public static final NanoGeneratorBlock NANOTEK_GENERATOR_CANISTER = new NanoGeneratorBlock(FabricBlockSettings.of().noOcclusion().explosionResistance(100).sound(SoundType.AMETHYST), NanoGeneratorBlock.HITBOX.side);
	@ModelGen
	public static final NanoGeneratorBlock NANOTEK_GENERATOR_COMPUTER = new NanoGeneratorBlock(FabricBlockSettings.of().noOcclusion().explosionResistance(100).sound(SoundType.METAL), NanoGeneratorBlock.HITBOX.big);
	@ModelGen
	public static final NanoGeneratorBlock NANOTEK_GENERATOR_PILLAR = new NanoGeneratorBlock(FabricBlockSettings.of().noOcclusion().explosionResistance(100).sound(SoundType.METAL), NanoGeneratorBlock.HITBOX.pole);
	@ModelGen
	public static final NanoGeneratorBlock NANOTEK_GENERATOR_SERVER = new NanoGeneratorBlock(FabricBlockSettings.of().noOcclusion().explosionResistance(100).sound(SoundType.METAL), NanoGeneratorBlock.HITBOX.side_revert);
	@ModelGen
	public static final NanoGeneratorBlock NANOTEK_GENERATOR_SMALL_ANTENNA = new NanoGeneratorBlock(FabricBlockSettings.of().noOcclusion().explosionResistance(100).sound(SoundType.METAL), NanoGeneratorBlock.HITBOX.pole);
	@ModelGen
	@NoDrop
	public static final ArmorTinkererBlock ARMOR_TINKERER = new ArmorTinkererBlock(BlockBehaviour.Properties.of().noOcclusion().strength(1, 100).isSuffocating(Blocks::never));

	public static final EquipmentTinkererBlock EQUIPMENT_TINKERER = new EquipmentTinkererBlock(BlockBehaviour.Properties.of().noOcclusion().strength(1, 100).isSuffocating(Blocks::never));
	@ModelGen
	public static final CrumbelingBlock CRUMBELING_BLOCK = new CrumbelingBlock(BlockBehaviour.Properties.of().noOcclusion().noLootTable().strength(99999, 99999).isSuffocating(Blocks::never));
	@ModelGen
	public static final CameleonBlock CAMO_WALL = new CameleonBlock(true);
	@ModelGen
	public static final CameleonBlock CAMO_FLOOR = new CameleonBlock(false);
	@ModelGen
	public static final SpawnerBlock SPAWNER = new SpawnerBlock(FabricBlockSettings.of().explosionResistance(20000).isRedstoneConductor((_1, __, ___) -> false).noOcclusion());
	@NoItemGroup
	@NoDrop
	public static final DeployableMachineBlock DEPLOYABLE_MACHINE_BLOCK = new DeployableMachineBlock(BlockBehaviour.Properties.of().noOcclusion().noLootTable().strength(99999, 99999).isSuffocating(Blocks::never));
	@NoDrop
	public static final SludgeBlock SLUDGE = new SludgeBlock(BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).replaceable().noCollission().randomTicks().sound(SoundType.SLIME_BLOCK).pushReaction(PushReaction.DESTROY));
	@NatureGroup
	@ModelGen
	public static final Block EGIDE_LEAVES = new EgideLeaves();
	@NatureGroup
	public static final Block EGIDE_VINES = new EgideVines();
	@NatureGroup
	@ModelGen
	public static final Block CONQUEST_RED_SMOKE_ROSE = new RedSmokeFlower();

	@Override
	public void afterFieldProcessing() {
	}

	@Override
	public void postProcessField(String namespace, Block value, String identifier, Field field) {
		boolean isDatagen = GreenResurgence.clientHelper.isDatagen();
		if(value instanceof ModBlockEntity<?> be) {
			MBlockEntities.addToRegister(be);
		}
		if(isDatagen) {
			if(!field.isAnnotationPresent(NoDrop.class))
				BlockLootGenerator.blocks.add(value);
		}
		if(field.isAnnotationPresent(NoItemGroup.class)) return;
		Item i;
		if(field.isAnnotationPresent(DiamsGroup.class))
			i = new BlockItem(value, new OwoItemSettings().group(GenericBlocks.GENERIC_GROUP).tab(1));
		else if(field.isAnnotationPresent(NatureGroup.class))
			i = new BlockItem(value, new OwoItemSettings().group(GenericBlocks.GENERIC_GROUP).tab(2));
		else
			i = new BlockItem(value, new OwoItemSettings().group(MItems.GROUP));
		if(isDatagen && field.isAnnotationPresent(ModelGen.class)) {
			ModelGenerator.blockItems.put(new ResourceLocation(namespace, identifier), i);
		}
		Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(namespace, identifier), i);

	}

	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface NoItemGroup {
	}

	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface DiamsGroup {
	}

	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface NatureGroup {
	}

	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface NoDrop {
	}

	@Retention(RetentionPolicy.RUNTIME)
	@Target(ElementType.FIELD)
	public @interface ModelGen {
	}
}
