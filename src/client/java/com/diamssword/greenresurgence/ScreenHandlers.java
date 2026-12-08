package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.gui.*;
import com.diamssword.greenresurgence.gui.playerContainers.*;
import com.diamssword.greenresurgence.gui.playerContainers.survivalInventory.PlayerInventoryGui;
import net.minecraft.client.gui.screens.MenuScreens;

public class ScreenHandlers {
	public static void init() {

		// HandledScreens.register(Containers.RELATIVE, SurvivalistInventory::new);
		MenuScreens.register(Containers.ITEMBLOCK, ItemBlockGui::new);
		MenuScreens.register(Containers.ITEMBLOCKSIMPLE, ItemBlockGuiSimple::new);
		MenuScreens.register(Containers.SPAWNER_BLOCK, SpawnerBlockGui::new);
		MenuScreens.register(Containers.SPAWN_EGG, SpawnEggGui::new);
		MenuScreens.register(Containers.VEHICLE_TOOLKIT, VehicleToolkitGui::new);
		MenuScreens.register(Containers.LOOTABLE_INV, LootableInvGui::new);
		MenuScreens.register(Containers.BLOCK_VARIANT_INV, BlockVariantScreen::new);
		MenuScreens.register(Containers.CRAFTER, CrafterScreen::new);
		MenuScreens.register(Containers.STONE_CUTTER, StoneCutterScreen::new);
		MenuScreens.register(Containers.FAC_STORAGE, FactionStorageScreen::new);
		MenuScreens.register(Containers.FAC_CHEST, FactionChestGui::new);
		MenuScreens.register(Containers.GENERIC_CONTAINER, GenericContainerGui::new);
		MenuScreens.register(Containers.PLAYER, PlayerInventoryGui::new);
		//HandledScreens.register(Containers.ARMOR_TINKERER, ArmorTinkererContainerGui::new);
		MenuScreens.register(Containers.ARMOR_TINKERER, ArmorEquipmentTinkererContainerGui::new);
		MenuScreens.register(Containers.EQUIPMENT_TINKERER, EquipmentTinkererContainerGui::new);
		MenuScreens.register(Containers.PIMPBOY_ITEM, PimpboyGui::new);

	}
}
