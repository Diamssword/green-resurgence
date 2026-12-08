package com.diamssword.greenresurgence.structure;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.items.JigsawPlacerItem;
import com.diamssword.greenresurgence.items.StructurePlacerItem;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public class ItemPlacers {

	private static final Map<String, Item> toRegister = new HashMap<>();
	public static final List<MultiblockInstance> multiblocksStructure = new ArrayList<>();
	//public static MultiblockInstance rusted_car=multiblock("rusted_car",false);
	//public static StructurePlacerItem electric_post = structure("electric_post", true);
	public static JigsawPlacerItem road_droit = jigsaw("road_droit", new ResourceLocation("build", "roads/droit"));
	public static JigsawPlacerItem road_inter = jigsaw("road_inter", new ResourceLocation("build", "roads/intersection"));
	public static JigsawPlacerItem road_carrfour = jigsaw("road_carrfour", new ResourceLocation("build", "roads/carrefour"));

	public static JigsawPlacerItem road_angle_d = jigsaw("road_angle_d", new ResourceLocation("build", "roads/angle_d"));
	public static JigsawPlacerItem road_angle_g = jigsaw("road_angle_g", new ResourceLocation("build", "roads/angle_g"));
	public static JigsawPlacerItem road_slope = jigsaw("road_slope", new ResourceLocation("build", "roads/slope"));
	public static JigsawPlacerItem container = jigsaw("container", new ResourceLocation("build", "containers/small"));
	public static JigsawPlacerItem small_house = jigsaw("small_house", new ResourceLocation("build", "small_house"));
	public static JigsawPlacerItem medium_house = jigsaw("medium_house", new ResourceLocation("build", "medium_house"));
	public static JigsawPlacerItem car_civil = jigsaw("car_civil", new ResourceLocation("build", "car/civil"));
	public static JigsawPlacerItem car_any = jigsaw("car_any", new ResourceLocation("build", "car"));
	public static JigsawPlacerItem truck = jigsaw("truck", new ResourceLocation("build", "truck"));
	public static JigsawPlacerItem bus = jigsaw("bus", new ResourceLocation("build", "bus"));
	public static JigsawPlacerItem facade_small = jigsaw("facade_small", new ResourceLocation("build", "deco/house_facade/small"));
	public static JigsawPlacerItem sidewalk_large = jigsaw("sidewalk_large", new ResourceLocation("build", "sidewalk/deco/large"));
	public static JigsawPlacerItem sidewalk_medium = jigsaw("sidewalk_medium", new ResourceLocation("build", "sidewalk/deco/medium"));
	public static JigsawPlacerItem sidewalk_small = jigsaw("sidewalk_small", new ResourceLocation("build", "sidewalk/deco/small"));
	public static JigsawPlacerItem parking_large = jigsaw("parking_large", new ResourceLocation("build", "props/sideroad/large/parking"));

	public static JigsawPlacerItem big_house = jigsaw("big_house", new ResourceLocation("build", "big_house"));
	public static JigsawPlacerItem tree = jigsaw("tree", new ResourceLocation("build", "props/tree/basic"));

	public static JigsawPlacerItem jigsaw(String name, ResourceLocation pool) {
		JigsawPlacerItem item = new JigsawPlacerItem(new OwoItemSettings().group(MItems.GROUP).tab(3), pool);
		toRegister.put(name, item);
		return item;
	}

	public static StructurePlacerItem structure(String name, boolean centered) {
		return structure(name, centered, new ResourceLocation(GreenResurgence.ID + ":placer/" + name));
	}

	public static StructurePlacerItem structure(String name, boolean centered, ResourceLocation structure) {
		StructurePlacerItem item = new StructurePlacerItem(new OwoItemSettings().group(MItems.GROUP).tab(3), structure, centered);
		toRegister.put(name, item);
		return item;
	}

	public static MultiblockInstance multiblock(String name, boolean centered) {
		return multiblock(name, centered, new ResourceLocation(GreenResurgence.ID + ":placer/" + name));
	}

	public static MultiblockInstance multiblock(String name, boolean centered, ResourceLocation structure) {
		MultiblockInstance item = new MultiblockInstance(name, structure, centered);
		multiblocksStructure.add(item);
		return item;
	}

	public static void init() {
		toRegister.forEach((name, ob) -> {
			Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(GreenResurgence.ID, "placers/" + name), ob);
		});
		multiblocksStructure.forEach(i -> {
			Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(GreenResurgence.ID, "placers/" + i.name), i.placer);
			Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(GreenResurgence.ID, i.name), new BlockItem(i.block, new OwoItemSettings().group(MItems.GROUP)));
			Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation(GreenResurgence.ID, i.name), i.block);
		});

	}
}
