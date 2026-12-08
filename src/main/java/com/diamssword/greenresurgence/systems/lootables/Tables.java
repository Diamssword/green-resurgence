package com.diamssword.greenresurgence.systems.lootables;

import com.diamssword.greenresurgence.items.materials.Materials;
import net.minecraft.resources.ResourceLocation;

public class Tables {

	public static final ResourceLocation FURNACE = TableHelper.create("furnace", TableHelper.simple(1)
			.add(Materials.adesive.get("screw"), 1, 7, 20)
			.add(Materials.metal.get("scrap"), 2, 7, 50)
			.add(Materials.metal.get("copperwire"), 1, 2, 10)
			.addAir(30).build());
	public static final ResourceLocation FURNACE_INV = TableHelper.create("furnace_inv", TableHelper.simple(1, 9, false).add(Materials.adesive.get("screw"), 1, 5, 20, false)
			.add(Materials.components.get("case"), 1, 1, 10, false)
			.add(Materials.components.get("diode"), 1, 2, 10, false)
			.add(Materials.metal.get("copperwire"), 1, 2, 20, false)
			.addAir(60).build());
	public static final ResourceLocation FURNITURE = TableHelper.create("furniture", TableHelper.simple(1)
			.add(Materials.adesive.get("screw"), 4, 12, 20)
			.add(Materials.wood.get("furniture"), 3, 6, 40)
			.add(Materials.paper.get("newspaper"), 1, 3, 10)
			.add(Materials.metal.get("scrap"), 1, 2, 10)
			.addAir(20).build());
}
