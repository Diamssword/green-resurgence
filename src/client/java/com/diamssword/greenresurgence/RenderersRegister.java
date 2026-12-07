package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.dynamicLight.DynLightEventHandler;
import com.diamssword.greenresurgence.genericBlocks.GenericBlockSet;
import com.diamssword.greenresurgence.genericBlocks.GenericBlocks;
import com.diamssword.greenresurgence.items.*;
import com.diamssword.greenresurgence.items.equipment.upgrades.EquipmentSkinItem;
import com.diamssword.greenresurgence.items.equipment.upgrades.EquipmentSkinTooltipData;
import com.diamssword.greenresurgence.items.helpers.BatteryStorageHelper;
import com.diamssword.greenresurgence.items.helpers.DurabilityStorageHelper;
import com.diamssword.greenresurgence.items.helpers.GasStorageHelper;
import com.diamssword.greenresurgence.items.helpers.ItemStorageHelper;
import com.diamssword.greenresurgence.particles.ParticlesRegister;
import com.diamssword.greenresurgence.render.blockEntityRenderer.*;
import com.diamssword.greenresurgence.render.cosmetics.ModularArmorLayerRenderer;
import com.diamssword.greenresurgence.render.deployables.DeployableRenders;
import com.diamssword.greenresurgence.render.entities.*;
import com.diamssword.greenresurgence.render.environment.EnvironementAreas;
import com.diamssword.greenresurgence.structure.ItemPlacers;
import com.diamssword.greenresurgence.structure.MultiblockInstance;
import com.diamssword.greenresurgence.systems.equipement.Equipments;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.entity.Entity;
import net.minecraft.item.ArmorItem;
import net.minecraft.util.Identifier;

public class RenderersRegister {

	public static void init() {
		blocksRenderers();
		initEntities();
		itemRenderers();

		ArmorRenderer.register(
				new ModularArmorLayerRenderer(GreenResurgence.asRessource("textures/modular/armor/default.png")),
				Equipments.getEquipment(Equipments.TYPE_ARMOR, ArmorItem.Type.HELMET.getName()).get().getEquipmentItem(), Equipments.getEquipment(Equipments.TYPE_ARMOR, ArmorItem.Type.CHESTPLATE.getName()).get().getEquipmentItem(), Equipments.getEquipment(Equipments.TYPE_ARMOR, ArmorItem.Type.LEGGINGS.getName()).get().getEquipmentItem(), Equipments.getEquipment(Equipments.TYPE_ARMOR, ArmorItem.Type.BOOTS.getName()).get().getEquipmentItem()
		);
		ModularArmorItem.ProviderFunction = ModularArmorRenderer::RendererProvider;
		StackBasedGeckoItem.ProviderFunction = GeckoToolEquipmentRenderer::RendererProvider;
		EquipmentSkinItem.ProviderFunction = GeckoToolEquipmentRenderer::RendererProvider;
		BackPackItem.ProviderFunction = BackpackArmorRenderer::RendererProvider;
		TooltipComponentCallback.EVENT.register((a) -> {
			if(a instanceof EquipmentSkinTooltipData dt)
				return new EquipmentSkinTooltipComponent(dt);
			else if(a instanceof BatteryStorageHelper.BatteryHolderTooltipData dt)
				return new BatteryHolderTooltipComponent(dt);
			else if(a instanceof GasStorageHelper.GasHolderTooltipData dt)
				return new GasHolderTooltipComponent(dt);
			else if(a instanceof DurabilityStorageHelper.DurabilityHolderTooltipData dt)
				return new DurabilityHolderTooltipComponent(dt);
			else if(a instanceof ItemStorageHelper.BaseItemStorageTooltip dt)
				return new BaseItemHolderTooltipComponent(dt.stacks());
			return null;
		});

		//DynLight Compat
		if(FabricLoader.getInstance().isModLoaded("lambdynlights")) {
			DynLightEventHandler.register();
		}
		ParticlesRegister.init();
		EnvironementAreas.init();
	}

	private static void itemRenderers() {
		//	BuiltinItemRendererRegistry.INSTANCE.register();
	}

	private static void initEntities() {
		EntityRendererRegistry.register(MEntities.CHAIR, RenderersRegister::emptyEntityRender);
		EntityRendererRegistry.register(MEntities.THROWN_WEAPON, ThrownWeaponRenderer::new);
		EntityRendererRegistry.register(MEntities.BACKPACK, BackpackEntityRenderer::new);
		EntityRendererRegistry.register(MEntities.BIKE, BikeEntityRenderer::new);
		EntityRendererRegistry.register(MEntities.CADDIE, CaddieEntityRenderer::new);
		EntityRendererRegistry.register(MEntities.FLAME_PUDDLE, RenderersRegister::emptyEntityRender);
		EntityRendererRegistry.register(MEntities.DEPLOYABLE_SUB_BOX, RenderersRegister::emptyEntityRender);
		EntityRendererRegistry.register(MEntities.DEPLOYABLE, DeployableEntityRenderer::new);
		EntityRendererRegistry.register(MEntities.NPC, NPCEntityRenderer::new);
		DeployableRenders.init();
	}

	private static void blocksRenderers() {

		for(MultiblockInstance structuresPlacer : ItemPlacers.multiblocksStructure) {
			BlockRenderLayerMap.INSTANCE.putBlock(structuresPlacer.block, RenderLayer.getCutout());
		}
		GenericBlocks.sets.forEach(set -> {
			set.getGlasses().forEach((b, t) -> {
				if(t == GenericBlockSet.Transparency.CUTOUT)
					BlockRenderLayerMap.INSTANCE.putBlock(b, RenderLayer.getCutout());
				else if(t == GenericBlockSet.Transparency.TRANSPARENT)
					BlockRenderLayerMap.INSTANCE.putBlock(b, RenderLayer.getTranslucent());
			});
		});
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.CONNECTOR, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.TRASH_BAGS, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.SHADOW_BLOCk, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.DEPLOYABLE_LADDER, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.NANOTEK_GENERATOR_CANISTER, RenderLayer.getTranslucent());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.NANOTEK_GENERATOR_SERVER, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.NANOTEK_GENERATOR_SMALL_ANTENNA, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.NANOTEK_GENERATOR_BIG_ANTENNA, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.SIDEWAY_SHELF_BLOCK, RenderLayer.getTranslucent());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.ICE_COOLER_SHELF_LEFT, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.ICE_COOLER_SHELF_RIGHT, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.PLASTIC_TRASH_CAN_BROWN, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.EGIDE_LEAVES, RenderLayer.getCutout());
		BlockRenderLayerMap.INSTANCE.putBlock(MBlocks.EGIDE_VINES, RenderLayer.getCutout());


		BlockEntityRendererFactories.register(MBlocks.LOOTED_BLOCK.getEntityType(), LootedBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(MBlocks.ITEM_BLOCK.getEntityType(), ItemBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(MBlocks.IMAGE_BLOCK.getEntityType(), ImageBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(MBlocks.LOOT_ITEM_BLOCK.getEntityType(), ItemBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(MBlocks.SHELF_BLOCK.getEntityType(), ShelfBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(MBlocks.ARMOR_TINKERER.getEntityType(), ArmorTinkererBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(MBlocks.CRUMBELING_BLOCK.getEntityType(), CrumbelingBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(MBlocks.SPAWNER.getEntityType(), SpawnerBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(MBlocks.DEPLOYABLE_MACHINE_BLOCK.getEntityType(), DeployableBlockEntityRenderer::new);
		BlockEntityRendererFactories.register(MBlocks.DEPLOYABLE_LADDER.getEntityType(), DeployableLadderEntityRenderer::new);
	}


	public static EntityRenderer<Entity> emptyEntityRender(EntityRendererFactory.Context ctx) {
		return new EntityRenderer<>(ctx) {
			@Override
			public Identifier getTexture(Entity entity) {
				return null;
			}
		};
	}
}
