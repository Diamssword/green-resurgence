package com.diamssword.greenresurgence;

import com.diamssword.characters.api.CharactersApi;
import com.diamssword.greenresurgence.compat.DiegesisClientCompat;
import com.diamssword.greenresurgence.gui.character_sheet.BodyPartEditorGui;
import com.diamssword.greenresurgence.gui.character_sheet.WardrobeGui;
import com.diamssword.greenresurgence.gui.components.ComponentsRegister;
import com.diamssword.greenresurgence.gui.hud.CustomHud;
import com.diamssword.greenresurgence.items.GeckoToolEquipmentRenderer;
import com.diamssword.greenresurgence.items.ItemModelOverrideProvider;
import com.diamssword.greenresurgence.render.environment.vignettes.VignetteItemsRegistry;
import com.diamssword.greenresurgence.systems.equipement.EquipmentSkins;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;

public class GreenResurgenceClient implements ClientModInitializer {
	public static Item[] MARKER_ITEMS = {
			MBlocks.SHADOW_BLOCk.asItem(),
			MBlocks.ITEM_BLOCK.asItem(),
			MBlocks.IMAGE_BLOCK.asItem(),
			MBlocks.LOOT_ITEM_BLOCK.asItem(),
	};

	@Override
	public void onInitializeClient() {
		Keybinds.init();
		RenderersRegister.init();
		ClientNetwork.initialize();
		ClientEvents.initialize();
		if(FabricLoader.getInstance().isModLoaded("diegesis")) {
			DiegesisClientCompat.init();
		}
		ItemModelOverrideProvider.init();
		VignetteItemsRegistry.init();
		ScreenHandlers.init();
		ComponentsRegister.init();
		CustomHud.init();
		ClientLifecycleEvents.CLIENT_STARTED.register(GreenResurgenceClient::postInit);
		ModelLoadingPlugin.register(pluginContext -> {
			EquipmentSkins.skins.values().forEach(v -> {
				v.values().forEach(c -> {
					pluginContext.addModels(new ModelResourceLocation(c.getVanillaPath(), "inventory"));
				});
			});
			pluginContext.addModels(new ModelResourceLocation(GeckoToolEquipmentRenderer.BP_BG, "inventory"));
		});
		GreenResurgence.clientHelper = new ClientSideHelperImp();
		CharactersApi.onReady(api -> {
			api.overrideWardrobeGui(WardrobeGui::new);
			api.overrideCharacterGui(BodyPartEditorGui::new);
		});
	}

	@Environment(EnvType.CLIENT)
	private static void postInit(Minecraft client) {
	}

}
