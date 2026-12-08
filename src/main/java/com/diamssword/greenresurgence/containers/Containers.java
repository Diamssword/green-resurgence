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
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import org.jetbrains.annotations.Nullable;

public class Containers implements ContainerRegistryContainer {
	//public static final ScreenHandlerType<MutliInvScreenHandler> RELATIVE = build(MutliInvScreenHandler::new);
	public static final MenuType<ItemBlock.ScreenHandler> ITEMBLOCK = build(ItemBlock.ScreenHandler::new);
	public static final MenuType<SpawnerBlock.ScreenHandler> SPAWNER_BLOCK = build(SpawnerBlock.ScreenHandler::new);
	public static final MenuType<CustomSpawnEgg.ScreenHandler> SPAWN_EGG = build(CustomSpawnEgg.ScreenHandler::new);
	public static final MenuType<VehicleToolKit.ScreenHandler> VEHICLE_TOOLKIT = build(VehicleToolKit.ScreenHandler::new);
	public static final MenuType<PimpboyItem.ScreenHandler> PIMPBOY_ITEM = build(PimpboyItem.ScreenHandler::new);
	public static final MenuType<ShelfBlock.ScreenHandler> ITEMBLOCKSIMPLE = build(ShelfBlock.ScreenHandler::new);
	public static final MenuType<LootedBlockEntity.Container> LOOTABLE_INV = build(LootedBlockEntity.Container::new);
	public static final MenuType<ArmorTinkererBlockEntity.Container> ARMOR_TINKERER = build(ArmorTinkererBlockEntity.Container::new);
	public static final MenuType<BlockVariantItem.Container> BLOCK_VARIANT_INV = build(BlockVariantItem.Container::new);
	public static final MenuType<CrafterBlock.ScreenHandler> CRAFTER = build(CrafterBlock.ScreenHandler::new);
	public static final MenuType<StoneCutterBlockEntity.ScreenHandler> STONE_CUTTER = build(StoneCutterBlockEntity.ScreenHandler::new);
	public static final MenuType<FactionTerrainStorage.ScreenHandler> FAC_STORAGE = build(FactionTerrainStorage.ScreenHandler::new);
	public static final MenuType<BaseStorageBlock.ScreenHandler> FAC_CHEST = build(BaseStorageBlock.ScreenHandler::new);
	public static final MenuType<GenericContainer> GENERIC_CONTAINER = build(GenericContainer::new);
	public static final MenuType<CustomPlayerInventory.VanillaPlayerInvMokup> PLAYER = build(CustomPlayerInventory.VanillaPlayerInvMokup::new);
	public static final MenuType<EquipmentScreenHandler> EQUIPMENT_TINKERER = build(EquipmentScreenHandler::new);

	private static <T extends AbstractContainerMenu> MenuType<T> build(MenuType.MenuSupplier<T> factory) {
		return new MenuType<T>(factory, FeatureFlags.VANILLA_SET);
	}

	public static void createHandler(Player player, @Nullable BlockPos pos, HandlerFactory factory) {
		MenuProvider screen = new MenuProvider() {
			@Nullable
			@Override
			public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
				var handler = factory.create(syncId, playerInventory, player);
				handler.setPos(pos);
				return handler;
			}

			@Override
			public Component getDisplayName() {
				return Component.nullToEmpty("");
			}
		};
		player.openMenu(screen);
	}

	@FunctionalInterface
	public interface HandlerFactory {
		AbstractMultiInvScreenHandler create(int syncId, Inventory inventory, Player player);
	}

}
