package com.diamssword.greenresurgence.commands;

import com.diamssword.greenresurgence.network.GuiPackets;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public class OpenScreenCommand {

	public static void register(LiteralArgumentBuilder<CommandSourceStack> builder) {
		builder.requires(ctx -> ctx.hasPermission(2))

				.then(Commands.literal("stats").executes((ctx) -> openGuiPacket(ctx, GuiPackets.GUI.Stats)));


	}

	private static int openGuiPacket(CommandContext<CommandSourceStack> ctx, GuiPackets.GUI gui) {
		if (ctx.getSource().isPlayer()) {
			GuiPackets.send(ctx.getSource().getPlayer(), gui);
			return 1;
		}
		return 0;
	}
}
