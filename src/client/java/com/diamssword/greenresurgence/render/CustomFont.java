package com.diamssword.greenresurgence.render;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.mixin.client.ClientAccessor;
import com.diamssword.greenresurgence.mixin.client.FontManagerAccessor;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Tuple;

public abstract class CustomFont {

	private static final Minecraft mc = Minecraft.getInstance();
	private static final List<ResourceLocation> toLoad = List.of();
	private static final Map<ResourceLocation, Font> fonts = new HashMap<>();

	private static Tuple<Font, Boolean> getTextRenderer(ResourceLocation identifier) {
		FontManagerAccessor fma = ((FontManagerAccessor) ((ClientAccessor) mc).getFontManager());
		AtomicBoolean d = new AtomicBoolean(false);
		Font tr = new Font(id -> {
			FontSet storage = fma.getFontStorages().getOrDefault(identifier, fma.getFontStorages().getOrDefault(new ResourceLocation("default"), fma.getMissingStorage()));
			if(storage == fma.getFontStorages().get(new ResourceLocation("default"))) {
				d.set(true);
			}
			return storage;
		}, true);
		return new Tuple<>(tr, d.get());
	}

	public static Font getFont(ResourceLocation font) {
		return fonts.getOrDefault(font, mc.font);
	}

	private static Font loadFont(ResourceLocation id) {
		Tuple<Font, Boolean> textRendererAndDefault = getTextRenderer(id);
		var renderer = textRendererAndDefault.getA();
		if(textRendererAndDefault.getB()) {
			GreenResurgence.LOGGER.error("Error initializing TTF renderer for " + id + ", defaulting to minecraft font");
			return mc.font;
		}
		return renderer;
	}

	public static void initTextRenderer() {
		fonts.clear();
		for(var i : toLoad) {
			fonts.put(i, loadFont(i));
		}
	}
}



