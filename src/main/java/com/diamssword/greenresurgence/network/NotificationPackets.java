package com.diamssword.greenresurgence.network;

import com.diamssword.characters.api.appearence.Cloth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

public class NotificationPackets {
	public static float BASE_TIME = 4;

	public enum Size {
		Normal,
		Double
	}

	public enum Renderer {
		Item,
		Cloth,
		None,
	}

	public record NotificationPacket(float time, Component title, Component desc, Size size, Renderer renderer, String renderId, CompoundTag additionalDatas) {
	}


	public static void init() {
		Channels.MAIN.registerClientboundDeferred(NotificationPacket.class);

	}

	public static void sendToast(Player entity, NotificationPacket packet) {
		Channels.MAIN.serverHandle(entity).send(packet);
	}

	public static void sendMessage(Player entity, Component message) {
		sendToast(entity, new NotificationPacket(BASE_TIME, Component.translatable("gui.green_resurgence.notification.cloth.new"), message, Size.Normal, Renderer.Item, "stone", null));
	}

	public static void sendCloth(Player entity, Cloth cloth) {
		sendToast(entity, new NotificationPacket(BASE_TIME, Component.translatable("gui.green_resurgence.notification.cloth.new"), Component.literal(cloth.name()), Size.Normal, Renderer.Cloth, cloth.id().toString(), null));
	}


}
