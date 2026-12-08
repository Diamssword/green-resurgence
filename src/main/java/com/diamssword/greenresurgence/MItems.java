package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.entities.vehicles.BikeEntity;
import com.diamssword.greenresurgence.entities.vehicles.CaddieEntity;
import com.diamssword.greenresurgence.genericBlocks.GenericBlocks;
import com.diamssword.greenresurgence.items.*;
import com.diamssword.greenresurgence.items.cosmetics.HoloStyleEditableFloppy;
import com.diamssword.greenresurgence.items.cosmetics.HoloStyleFloppy;
import com.diamssword.greenresurgence.items.cosmetics.PimpboyItem;
import com.diamssword.greenresurgence.systems.deployable.DeployableRegistry;
import io.wispforest.owo.itemgroup.Icon;
import io.wispforest.owo.itemgroup.OwoItemGroup;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import io.wispforest.owo.registration.reflect.ItemRegistryContainer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class MItems implements ItemRegistryContainer {
	public static final OwoItemGroup GROUP = OwoItemGroup.builder(new ResourceLocation(GreenResurgence.ID, "item_group"), () -> {
				var st = new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(GreenResurgence.ID, "equipments/skin_modifier")));
				st.getOrCreateTag().putString("skin", "iron_pipe");
				return Icon.of(st);
			})
			.initializer((group) -> {
				group.addTab(Icon.of(new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(GreenResurgence.ID, "item_block")))), "base", null, true);
				var st = new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(GreenResurgence.ID, "equipments/skin_modifier")));
				st.getOrCreateTag().putString("skin", "iron_pipe");
				group.addTab(Icon.of(new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(GreenResurgence.ID, "backpack")))), "equipments", null, false);
				group.addTab(Icon.of(st), "weapons", null, false);
				group.addTab(Icon.of(new ItemStack(BuiltInRegistries.ITEM.get(new ResourceLocation(GreenResurgence.ID, "placers/container")))), "placer", null, false);
				group.addTab(Icon.of(GreenResurgence.asRessource("textures/item/materials/wood_furniture.png"), 0, 0, 16, 16), "materials", null, false);
			}).build();
	public static final Item WIRE_SPOOL = new CableItem(withDiamsTab());
	public static final UniversalPlacerItem UNIVERSAL_PLACER = new UniversalPlacerItem(new Item.Properties().stacksTo(1));
	public static final ClaimBlockPlacerItem CLAIM_PLACER = new ClaimBlockPlacerItem(new OwoItemSettings().group(GROUP));

	public static final Item REMOVABLE_LADDER = new DeployableLadder(new OwoItemSettings().group(GROUP).tab(1));
	public static final Item BACKPACK = new BackPackItem(new OwoItemSettings().group(GROUP).tab(1), 5, 2);
	public static final Item SATCHEL = new SatchelItem(new OwoItemSettings().group(GROUP).tab(1), 2, 2);
	public static final Item SATCHEL_MEDIC = new MedicalSatchelItem(new OwoItemSettings().group(GROUP).tab(1), 2, 3);

	public static final EntityPlacerItem CADDIE = new EntityPlacerItem((u, p) -> new CaddieEntity(MEntities.CADDIE, u.level(), p.x, p.y, p.z), new OwoItemSettings().maxCount(1).group(GROUP).tab(1));
	public static final EntityPlacerItem BIKE = new EntityPlacerItem((u, p) -> new BikeEntity(MEntities.BIKE, u.level(), p.x, p.y, p.z), new OwoItemSettings().maxCount(1).group(GROUP).tab(1));
	public static final FlashlightItem FLASHLIGHT = new FlashlightItem(new OwoItemSettings().group(GROUP).tab(1).maxCount(1));
	public static final CustomSpawnEgg CUSTOM_SPAWN_EGG = new CustomSpawnEgg();
	public static final ClothBagItem CLOTH_BAG = new ClothBagItem();
	public static final StackableDamagableItem AIR_FILTER = new StackableDamagableItem(new OwoItemSettings().group(GROUP).tab(1).maxCount(8), 2000);
	public static final GasMaskItem GAS_MASK = new GasMaskItem(new OwoItemSettings().group(GROUP).tab(1).maxCount(1));
	public static final GasTankItem SMALL_GAS_TANK = new GasTankItem(new OwoItemSettings().group(GROUP).tab(1).maxCount(1), 10000);
	public static final DeployablePlacer CAMPFIRE = new DeployablePlacer(new OwoItemSettings().group(GROUP).tab(0).maxCount(1), DeployableRegistry.CAMPFIRE);
	public static final VehicleToolKit VEHICLE_TOOLKIT = new VehicleToolKit();
	public static final PimpboyItem PIMPBOY = new PimpboyItem();
	public static final HoloStyleFloppy HOLO_STYLE_FLOPPY = new HoloStyleFloppy();
	public static final HoloStyleEditableFloppy CUSTOM_HOLO_STYLE_FLOPPY = new HoloStyleEditableFloppy();

	@Override
	public void afterFieldProcessing() {
	}

	public static <T extends Block> OwoItemSettings withDiamsTab() {

		return new OwoItemSettings().group(GenericBlocks.GENERIC_GROUP).tab(1);
	}
}
