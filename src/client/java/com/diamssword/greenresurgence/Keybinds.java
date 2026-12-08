package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.gui.faction.FactionMainGui;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.CurrentZonePacket;
import com.diamssword.greenresurgence.network.GuiPackets;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class Keybinds {
	private static final Map<KeyMapping, Runnable> bindings = new HashMap<>();
	private static final List<KeyMapping> keys = new ArrayList<>();
	private static final String CAT = "category." + GreenResurgence.ID;
	private static final String K = "key." + GreenResurgence.ID;
	private static final Minecraft client = Minecraft.getInstance();
	public static KeyMapping FACTION_INV = registerOnTap(new KeyMapping(K + ".base_inv", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, CAT), 5, () -> Channels.MAIN.clientHandle().send(new GuiPackets.KeyPress(GuiPackets.KEY.Inventory)));
	public static KeyMapping FACTION_MAIN = registerOnTap(new KeyMapping(K + ".faction", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F, CAT), 5, () -> {
		if(CurrentZonePacket.myGuild != null)
			client.setScreen(new FactionMainGui(CurrentZonePacket.myGuild.id(), CurrentZonePacket.myGuild.name()));
	});
	public static KeyMapping CRAWL = registerOnTap(new KeyMapping(K + ".crawl", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_X, CAT), 10, () -> Channels.MAIN.clientHandle().send(new GuiPackets.KeyPress(GuiPackets.KEY.Crawl)));
	public static KeyMapping VEHICLE_KLAXON = registerOnTap(new KeyMapping(K + ".vehicle_sound", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, CAT), 10, () -> Channels.MAIN.clientHandle().send(new GuiPackets.KeyPress(GuiPackets.KEY.Klaxon)));
	public static KeyMapping VEHICLE_LIGHT = registerOnTap(new KeyMapping(K + ".vehicle_light", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_L, CAT), 10, () -> Channels.MAIN.clientHandle().send(new GuiPackets.KeyPress(GuiPackets.KEY.Flashlight)));

	public static void init() {
		keys.forEach(KeyBindingHelper::registerKeyBinding);
		bindings.keySet().forEach(KeyBindingHelper::registerKeyBinding);

	}

	public static void tick() {
		bindings.values().forEach(Runnable::run);
	}

	public static KeyMapping register(KeyMapping key, Runnable callback) {
		bindings.put(key, callback);
		return key;
	}

	public static KeyMapping register(KeyMapping key) {
		keys.add(key);
		return key;
	}

	public static KeyMapping registerOnPress(KeyMapping key, Runnable callback) {

		bindings.put(key, () -> {
			if(key.consumeClick()) {
				callback.run();
			}
		});
		return key;
	}

	public static KeyMapping registerOnTap(KeyMapping key, int cooldown, Runnable callback) {
		AtomicInteger d = new AtomicInteger();
		bindings.put(key, () -> {
			if(key.isDown() && d.get() == 0) {
				callback.run();
				d.set(cooldown);
			}
			if(d.get() > 0)
				d.getAndDecrement();

		});
		return key;
	}

	public static KeyMapping registerContinuous(KeyMapping key, Runnable callback) {

		bindings.put(key, () -> {
			if(key.isDown())
				callback.run();
		});
		return key;
	}
}
