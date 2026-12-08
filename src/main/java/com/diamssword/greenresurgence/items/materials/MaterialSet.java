package com.diamssword.greenresurgence.items.materials;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.datagen.LangGenerator;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.models.ItemModelGenerators;
import net.minecraft.data.models.model.ModelLocationUtils;
import net.minecraft.data.models.model.ModelTemplate;
import net.minecraft.data.models.model.TextureMapping;
import net.minecraft.data.models.model.TextureSlot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;
import net.minecraft.world.item.Item;
import java.util.*;

public class MaterialSet {
	public static final Map<String, MaterialSet> sets = new HashMap<>();

	public static MaterialSet createSet(String material) {
		var m = new MaterialSet(material);
		sets.put(material, m);
		return m;
	}

	public final String material;
	private final Map<Integer, String> tiersLabel = new HashMap<>();
	private final Map<ResourceLocation, MaterialItem> items = new HashMap<>();
	private final Map<ResourceLocation, Tuple<String, String>> translates = new HashMap<>();
	private final List<Item> is3D = new ArrayList<>();

	private MaterialSet(String material) {
		this.material = material;
	}

	public static void registerLangs(FabricLanguageProvider.TranslationBuilder builder) {
		sets.forEach((m, v) -> {
			v.translates.forEach((i, p) -> {
				builder.add(v.items.get(i), p.getA());
				builder.add("desc." + i.getNamespace() + "." + i.getPath(), p.getB());
			});
			v.getTiers().forEach(v1 -> {
				String s = v.tiersLabel.get(v1);
				builder.add("desc." + GreenResurgence.ID + ".materials.tier." + v1 + "." + v.material, s != null ? s : "");
			});

		});
	}

	public Item get(String name) {
		return items.get(GreenResurgence.asRessource("material_" + material + "_" + name));
	}

	public static void registerModels(ItemModelGenerators builder) {
		sets.forEach((m, v) -> {
			v.items.forEach((i, it) -> {
				if(!v.is3D.contains(it))
					new ModelTemplate(Optional.of(new ResourceLocation("item/generated")), Optional.empty(), TextureSlot.LAYER0).create(ModelLocationUtils.getModelLocation(it), TextureMapping.layer0(new ResourceLocation(GreenResurgence.ID, "item/materials/" + i.getPath().replace("material_", ""))), builder.output);
			});
		});
	}

	public List<Integer> getTiers() {
		List<Integer> ls = new ArrayList<Integer>();
		this.items.forEach((n, i) -> {
			if(!ls.contains(i.tier))
				ls.add(i.tier);
		});
		return ls;
	}

	public List<MaterialItem> getItems() {
		return new ArrayList<>(items.values());
	}

	public MaterialSet setTierLabel(int tier, String label) {
		tiersLabel.put(tier, label);
		return this;
	}

	public MaterialSet add(int tier, String id) {
		return add(tier, id, false);
	}

	public MaterialSet add(int tier, String id, boolean is3D) {
		return add(tier, id, is3D, MaterialItem::new);
	}

	public MaterialSet add(int tier, String id, boolean is3D, OwoItemSettings settings) {
		return this.add(tier, id, is3D, (a, b, c, d) -> new MaterialItem(settings.group(a.group()).tab(a.tab()), b, c, d));
	}

	public MaterialSet add(int tier, String id, boolean is3D, MaterialItemFactory itemFactory) {
		ResourceLocation idd = GreenResurgence.asRessource("material_" + material + "_" + id);
		var it = itemFactory.create(new OwoItemSettings().group(MItems.GROUP).tab(4), tier, id, material);

		items.put(idd, it);
		if(is3D)
			this.is3D.add(it);
		Registry.register(BuiltInRegistries.ITEM, idd, it);

		if(GreenResurgence.clientHelper.isDatagen()) {
			LangGenerator.addAutoName("material", "desc." + idd.getNamespace() + "." + idd.getPath(), "[WIP]");
			LangGenerator.addAutoName("material", it.getDescriptionId(), "[WIP] " + id);
			//	translates.put(idd, new Pair<>(name, desc));
		}
		return this;
	}

	@FunctionalInterface
	public interface MaterialItemFactory {

		MaterialItem create(OwoItemSettings settings, int tier, String id, String material);
	}

}
