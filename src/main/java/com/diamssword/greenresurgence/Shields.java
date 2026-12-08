package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.datagen.LangGenerator;
import io.wispforest.owo.itemgroup.OwoItemGroup;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import io.wispforest.owo.registration.reflect.ItemRegistryContainer;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ShieldItem;

public class Shields implements ItemRegistryContainer {
	public static final List<Item> specialRenderRegister = new ArrayList<>();
	private static final OwoItemGroup GROUP = MItems.GROUP;

	public static final Item SHIELD_TRASH_CAN = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_TRASH_CAN_GREEN = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_WOOD_PLANK = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_NO_WAY = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_POLICE = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_BARREL_BLUE = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_BARREL_RED = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_BARREL_RUST = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_BARREL_TOXIC = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_FRIDGE = new ShieldItem(defaut().durability(500));
	public static final Item SHIELD_FRIDGE_SQUARE = new ShieldItem(defaut().durability(500));

	private static OwoItemSettings defaut() {
		return new OwoItemSettings().group(GROUP).tab(1);
	}

	@Override
	public void postProcessField(String namespace, Item value, String identifier, Field field) {
		specialRenderRegister.add(value);
		if(GreenResurgence.clientHelper.isDatagen())
			LangGenerator.addAutoName("equipment_auto", "item." + namespace + ".tools.shields." + identifier, identifier);
	}
}
