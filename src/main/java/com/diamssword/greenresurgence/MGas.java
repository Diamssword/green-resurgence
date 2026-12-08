package com.diamssword.greenresurgence;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class MGas {
	private static Map<ResourceLocation, GasInfos> registry = new ConcurrentHashMap<>();
	public static final GasInfos EMPTY = register(new ResourceLocation("empty"), 0);
	public static final GasInfos OXYGEN = register(GreenResurgence.asRessource("oxygen"), 0x8f009da5);
	public static final GasInfos NATURAL_GAS = register(GreenResurgence.asRessource("natural_gas"), 0xcf86bf0b);
	public static final GasInfos LPG = register(GreenResurgence.asRessource("lpg"), 0xafdbe041);
	public static final GasInfos PROPANE = register(GreenResurgence.asRessource("propane"), 0xef64665f);

	public static void init() {

	}

	public static GasInfos getGas(ResourceLocation gas) {
		return registry.getOrDefault(gas, EMPTY);
	}

	private static GasInfos register(ResourceLocation id, int color) {
		var inf = new GasInfos(id, color);
		registry.put(id, inf);
		return inf;
	}

	public record GasInfos(ResourceLocation id, int color) {
		public Component getTranslation() {
			return Component.translatable(id.getNamespace() + ".gas." + id.getPath() + ".name");
		}
	}


}
