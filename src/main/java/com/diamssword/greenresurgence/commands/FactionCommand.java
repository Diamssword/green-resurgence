package com.diamssword.greenresurgence.commands;

import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.GuildPackets;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.perimeter.FactionList;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionGuild;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import java.util.Comparator;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;

public class FactionCommand {

	/*private static final SuggestionProvider<ServerCommandSource> SUGGESTION_PROVIDER = (context, builder) -> {
		World w = context.getSource().getWorld();
		FactionList ls = w.getComponent(Components.BASE_LIST);
		return CommandSource.suggestMatching(ls.getNames(), builder);

	};
	private static final SuggestionProvider<ServerCommandSource> SUGGESTION_PROVIDER1 = (context, builder) -> {
		var name = StringArgumentType.getString(context, "name");
		if (name != null) {
			World w = context.getSource().getWorld();
			FactionList ls = w.getComponent(Components.BASE_LIST);
			var op = ls.get(name);
			if (op.isPresent())
				return CommandSource.suggestMatching(new ArrayList<>(op.get().getSubTerrains().keySet()), builder);
		}
		return CommandSource.suggestMatching(new ArrayList<>(), builder);

	};
*/
	public static void register(LiteralArgumentBuilder<CommandSourceStack> builder) {

		builder.requires(ctx -> ctx.hasPermission(2))
				.then(Commands.literal("get").then(Commands.argument("at", BlockPosArgument.blockPos()).executes(FactionCommand::getExec)))
				.then(Commands.literal("list").then(Commands.argument("page", IntegerArgumentType.integer(0)).executes(FactionCommand::getList)).executes(FactionCommand::getList))
				.then(Commands.literal("removeArea").then(Commands.argument("at", BlockPosArgument.blockPos()).executes(FactionCommand::removeExec)))
				.then(Commands.literal("impersonate").then(Commands.argument("uuid", UuidArgument.uuid()).executes(FactionCommand::impersonateExec)))
				.then(Commands.literal("delete").then(Commands.argument("uuid", UuidArgument.uuid()).then(Commands.argument("confirm", StringArgumentType.string()).executes(FactionCommand::deleteExec))))
				.then(Commands.literal("refresh").executes(ctx -> {
					Components.BASE_LIST.sync(ctx.getSource().getLevel());
					return 1;
				}));

	}

	private static int impersonateExec(CommandContext<CommandSourceStack> ctx) {
		if (ctx.getSource().isPlayer()) {
			var id = UuidArgument.getUuid(ctx, "uuid");
			if (id != null) {
				var op = ctx.getSource().getLevel().getComponent(Components.BASE_LIST).get(id);
				if (op.isPresent()) {
					Channels.MAIN.serverHandle(ctx.getSource().getPlayer()).send(new GuildPackets.OpenFactionGui(op.get().getId(), op.get().getName()));
					return 1;
				} else {
					ctx.getSource().sendSuccess(() -> Component.literal("Aucune faction trouvé avec cet id"), false);
					return -1;
				}


			}
			return -1;
		}
		return -1;
	}

	private static int getList(CommandContext<CommandSourceStack> ctx) {
		int page = 0;

		try {
			page = IntegerArgumentType.getInteger(ctx, "page");
		} catch (IllegalArgumentException ignored) {
		}
		var base = Component.literal("====Liste des guilds [page " + page + "]====\n");
		var ls = ctx.getSource().getLevel().getComponent(Components.BASE_LIST).getAll();
		ls.sort(Comparator.comparing(FactionGuild::getName));
		for (int i = page * 10; i < ls.size(); i++) {
			var b = ls.get(i);
			base = base.append(RecipeHelperCommand.copyable(Component.literal("[" + b.getName() + "]\n"), b.getId().toString()).withStyle(st -> st.withColor(ChatFormatting.GREEN).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Gestionnaire: " + b.getOwner().getName() + "\nUuid: " + b.getId() + " (Cliquez pour copier)")))));
		}
		int finalPage = page;
		var arrowA = Component.literal("[<]").withStyle(st -> st.withColor(ChatFormatting.LIGHT_PURPLE).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(("Précédent")))).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/faction list " + (finalPage - 1))));
		var arrowB = Component.literal("[>]").withStyle(st -> st.withColor(ChatFormatting.LIGHT_PURPLE).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(("Suivant")))).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/faction list " + (finalPage + 1))));
		base = base.append("====");
		if (page > 0)
			base = base.append(arrowA).append(Component.literal(" "));
		base = base.append(arrowB).append("====");
		net.minecraft.network.chat.MutableComponent finalBase = base;
		ctx.getSource().sendSuccess(() -> finalBase, false);
		return 1;
	}

	private static int getExec(CommandContext<CommandSourceStack> ctx) {
		BlockPos p = BlockPosArgument.getBlockPos(ctx, "at");
		FactionList base = ctx.getSource().getLevel().getComponent(Components.BASE_LIST);
		Optional<FactionGuild> b = base.getAt(p);
		b.ifPresentOrElse((i) -> {
			var name = RecipeHelperCommand.copyable(Component.literal("[" + i.getName() + "]"), i.getId().toString()).withStyle(st -> st.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Cliquez pour copier l'id: " + i.getId().toString()))));
			Component t = Component.literal("[Inconnu]");
			var pl = i.getOwner().asPlayer(ctx.getSource().getLevel());
			if (pl.isPresent())
				t = pl.get().getDisplayName();
			else {
				t = RecipeHelperCommand.copyable(Component.literal("[" + i.getOwner().getName() + "]"), i.getOwner().getId().toString()).withStyle(st -> st.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Cliquez pour copier l'id: " + i.getId().toString() + "\n Type: " + (i.getOwner().isPlayer() ? "Player" : "Guild")))));

			}


			Component finalT = t;
			ctx.getSource().sendSuccess(() -> Component.literal("Guild trouvée en [" + p.getX() + "," + p.getY() + "," + p.getZ() + "]: ").append(name).append(Component.literal(" \nGerée par ").append(finalT)), false);
		}, () -> {
			ctx.getSource().sendSuccess(() -> Component.literal("Aucune guild trouvée en [" + p.getX() + "," + p.getY() + "," + p.getZ() + "]"), false);
		});
		return b.isPresent() ? 1 : -1;

	}

	private static int deleteExec(CommandContext<CommandSourceStack> ctx) {
		var id = UuidArgument.getUuid(ctx, "uuid");
		String confirm = StringArgumentType.getString(ctx, "confirm");
		if (confirm.equals("Confirm")) {
			FactionList base = ctx.getSource().getLevel().getComponent(Components.BASE_LIST);
			boolean t = base.delete(id);
			if (!t) {
				ctx.getSource().sendSuccess(() -> Component.literal("Aucune faction trouvé avec cet id"), false);
				return -1;
			} else {
				ctx.getSource().sendSuccess(() -> Component.literal("Faction " + id.toString() + " supprimée!"), false);

				Components.BASE_LIST.sync(ctx.getSource().getLevel());
				return 1;
			}
		} else {
			ctx.getSource().sendSuccess(() -> Component.literal("Cette action supprimera definitivement toute les zones d'une factions, pour confirmer tapez le text 'Confirm' (avec la maj) dans la commande"), false);
			return 0;
		}

	}

	private static int removeExec(CommandContext<CommandSourceStack> ctx) {
		BlockPos p = BlockPosArgument.getBlockPos(ctx, "at");
		FactionList bases = ctx.getSource().getLevel().getComponent(Components.BASE_LIST);
		Optional<FactionGuild> base = bases.getAt(p);
		if (base.isPresent()) {
			boolean flg = base.get().removeTerrainAt(p, ctx.getSource().getLevel());
			if (flg) {
				ctx.getSource().sendSuccess(() -> Component.literal("Zone supprimé pour '" + base.get().getName() + "'"), false);
				Components.BASE_LIST.sync(ctx.getSource().getLevel());
			} else
				ctx.getSource().sendSuccess(() -> Component.literal("Faction introuvable en :[" + p.getX() + "," + p.getY() + "," + p.getZ() + "]"), false);
			return flg ? 1 : -1;
		}
		ctx.getSource().sendSuccess(() -> Component.literal("Faction introuvable en :[" + p.getX() + "," + p.getY() + "," + p.getZ() + "]"), false);
		return -1;

	}
}
