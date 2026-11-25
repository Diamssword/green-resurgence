package com.diamssword.greenresurgence.containers;

import com.diamssword.greenresurgence.blockEntities.ArmorTinkererBlockEntity;
import com.diamssword.greenresurgence.blockEntities.LootedBlockEntity;
import com.diamssword.greenresurgence.blockEntities.StoneCutterBlockEntity;
import com.diamssword.greenresurgence.blocks.*;
import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.items.BlockVariantItem;
import com.diamssword.greenresurgence.items.CustomSpawnEgg;
import com.diamssword.greenresurgence.items.VehicleToolKit;
import com.diamssword.greenresurgence.items.cosmetics.PimpboyItem;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionTerrainStorage;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public class Containers implements ContainerRegistryContainer {
	//public static final ScreenHandlerType<MutliInvScreenHandler> RELATIVE = build(MutliInvScreenHandler::new);
	public static final ScreenHandlerType<ItemBlock.ScreenHandler> ITEMBLOCK = build(ItemBlock.ScreenHandler::new);
	public static final ScreenHandlerType<SpawnerBlock.ScreenHandler> SPAWNER_BLOCK = build(SpawnerBlock.ScreenHandler::new);
	public static final ScreenHandlerType<CustomSpawnEgg.ScreenHandler> SPAWN_EGG = build(CustomSpawnEgg.ScreenHandler::new);
	public static final ScreenHandlerType<VehicleToolKit.ScreenHandler> VEHICLE_TOOLKIT = build(VehicleToolKit.ScreenHandler::new);
	public static final ScreenHandlerType<PimpboyItem.ScreenHandler> PIMPBOY_ITEM = build(PimpboyItem.ScreenHandler::new);
	public static final ScreenHandlerType<ShelfBlock.ScreenHandler> ITEMBLOCKSIMPLE = build(ShelfBlock.ScreenHandler::new);
	public static final ScreenHandlerType<LootedBlockEntity.Container> LOOTABLE_INV = build(LootedBlockEntity.Container::new);
	public static final ScreenHandlerType<ArmorTinkererBlockEntity.Container> ARMOR_TINKERER = build(ArmorTinkererBlockEntity.Container::new);
	public static final ScreenHandlerType<BlockVariantItem.Container> BLOCK_VARIANT_INV = build(BlockVariantItem.Container::new);
	public static final ScreenHandlerType<CrafterBlock.ScreenHandler> CRAFTER = build(CrafterBlock.ScreenHandler::new);
	public static final ScreenHandlerType<StoneCutterBlockEntity.ScreenHandler> STONE_CUTTER = build(StoneCutterBlockEntity.ScreenHandler::new);
	public static final ScreenHandlerType<FactionTerrainStorage.ScreenHandler> FAC_STORAGE = build(FactionTerrainStorage.ScreenHandler::new);
	public static final ScreenHandlerType<BaseStorageBlock.ScreenHandler> FAC_CHEST = build(BaseStorageBlock.ScreenHandler::new);
	public static final ScreenHandlerType<GenericContainer> GENERIC_CONTAINER = build(GenericContainer::new);
	public static final ScreenHandlerType<CustomPlayerInventory.VanillaPlayerInvMokup> PLAYER = build(CustomPlayerInventory.VanillaPlayerInvMokup::new);
	public static final ScreenHandlerType<EquipmentScreenHandler> EQUIPMENT_TINKERER = build(EquipmentScreenHandler::new);

	private static <T extends ScreenHandler> ScreenHandlerType<T> build(ScreenHandlerType.Factory<T> factory) {
		return new ScreenHandlerType<T>(factory, FeatureFlags.VANILLA_FEATURES);
	}

	public static void createHandler(PlayerEntity player, @Nullable BlockPos pos, HandlerFactory factory) {
		NamedScreenHandlerFactory screen = new NamedScreenHandlerFactory() {
			@Nullable
			@Override
			public ScreenHandler createMenu(int syncId, PlayerInventory playerInventory, PlayerEntity player) {
				var handler = factory.create(syncId, playerInventory, player);
				handler.setPos(pos);
				return handler;
			}

			@Override
			public Text getDisplayName() {
				return Text.of("");
			}
		};
		player.openHandledScreen(screen);
	}

	@FunctionalInterface
	public interface HandlerFactory {
		AbstractMultiInvScreenHandler create(int syncId, PlayerInventory inventory, PlayerEntity player);
	}

}
