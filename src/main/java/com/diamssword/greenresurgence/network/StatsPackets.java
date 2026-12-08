package com.diamssword.greenresurgence.network;

import com.diamssword.characters.api.ComponentManager;
import java.util.Random;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;

public class StatsPackets {
	public record RollStat(String role) {
	}

	public static Random random = new Random();

	public static void init() {
		Channels.MAIN.registerServerbound(RollStat.class, (msg, ctx) -> {
			var stats = ComponentManager.getPlayerDatas(ctx.player()).getStats();
			var stat = stats.getLevel(msg.role);
			var pname = ctx.player().getDisplayName().copy().withStyle(ChatFormatting.BOLD, ChatFormatting.LIGHT_PURPLE);
			var res = 1 + random.nextInt(100);
			var tooltip = Component.literal(res + "").withStyle(ChatFormatting.BLUE).append(Component.translatable("message.green_resurgence.dice_roll.details.dice").withStyle(ChatFormatting.GRAY));
			if(stat > 0) {
				tooltip.append(Component.literal("\n+" + stat).withStyle(ChatFormatting.GREEN)).append(Component.translatable("message.green_resurgence.dice_roll.details.stats")).withStyle(ChatFormatting.GRAY);
				tooltip.append(Component.literal("\n=" + (res + stat)).withStyle(ChatFormatting.GOLD));
			}
			var dicet = Component.literal(" :").append("\n \uD83C\uDFB2 " + (res + stat) + "/100").setStyle(Style.EMPTY.withColor(ChatFormatting.GREEN).withBold(true)
					.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, tooltip)));
			ctx.player().sendSystemMessage(Component.translatable("message.green_resurgence.dice_roll.roll", pname).setStyle(Style.EMPTY.withBold(false).withColor(ChatFormatting.GREEN)).append(Component.literal(msg.role.toUpperCase() + " " + msg.role).withStyle(ChatFormatting.LIGHT_PURPLE))
					.append(dicet));
		});

	}
}
