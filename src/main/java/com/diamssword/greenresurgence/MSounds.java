package com.diamssword.greenresurgence;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

public class MSounds {

	public static SoundEvent BIKE_DRIVING = register("entity.bike.driving");
	public static SoundEvent BIKE_BELL = register("entity.bike.bell");
	public static SoundEvent BREATH = register("player.mask.breath");
	public static SoundEvent BUTTON_CLICK = register("item.button.click");
	public static SoundEvent CHAINSAW_IDLE = register("item.chainsaw.idle");
	public static SoundEvent CHAINSAW_CUT = register("item.chainsaw.cut");

	private static SoundEvent register(String name) {
		var ev = SoundEvent.createVariableRangeEvent(GreenResurgence.asRessource(name));
		Registry.register(BuiltInRegistries.SOUND_EVENT, GreenResurgence.asRessource(name), ev);
		return ev;
	}

	public static void init() {

	}

}
