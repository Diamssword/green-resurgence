package com.diamssword.greenresurgence.commands;

import com.diamssword.greenresurgence.network.EnvironmentPacket;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.environment.EffectArea;
import com.diamssword.greenresurgence.systems.environment.EnvironementAreas;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.CompoundTagArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.phys.AABB;

public class EnvironmentAreaCommand {

	private static final SuggestionProvider<CommandSourceStack> SUGGESTION_PROVIDER = (context, builder) -> SharedSuggestionProvider.suggest(EnvironementAreas.FACTORIES.keySet(), builder);

	public static void register(LiteralArgumentBuilder<CommandSourceStack> builder) {

		builder.requires(ctx -> ctx.hasPermission(2))
				.then(Commands.literal("get").then(Commands.argument("at", BlockPosArgument.blockPos()).executes(EnvironmentAreaCommand::getExec)))
				.then(Commands.literal("list").then(Commands.argument("page", IntegerArgumentType.integer(0)).executes(EnvironmentAreaCommand::getList)).executes(EnvironmentAreaCommand::getList))
				.then(Commands.literal("add").then(Commands.argument("from", BlockPosArgument.blockPos()).then(Commands.argument("to", BlockPosArgument.blockPos()).then(Commands.argument("type", StringArgumentType.word()).suggests(SUGGESTION_PROVIDER).then(Commands.argument("nbt", CompoundTagArgument.compoundTag()).executes(EnvironmentAreaCommand::createExec))))))
				.then(Commands.literal("delete").then(Commands.argument("at", BlockPosArgument.blockPos()).executes(EnvironmentAreaCommand::removeExec)))
				.then(Commands.literal("edit").then(Commands.argument("at", BlockPosArgument.blockPos()).then(Commands.argument("nbt", CompoundTagArgument.compoundTag()).executes(EnvironmentAreaCommand::editExec))))
				.then(Commands.literal("refresh").executes(ctx -> {
					EnvironmentPacket.sendListForAll(ctx.getSource().getLevel());
					return 1;
				}));

	}

	private static int editExec(CommandContext<CommandSourceStack> ctx) {
		BlockPos p = BlockPosArgument.getBlockPos(ctx, "at");
		CompoundTag nbt = CompoundTagArgument.getCompoundTag(ctx, "nbt");
		EnvironementAreas areas = ctx.getSource().getLevel().getComponent(Components.ENVIRONMENT_AREAS);
		var ls = areas.getAtFirst(p.getCenter());
		if(ls.isPresent()) {
			ls.get().fromNBT(nbt);
			EnvironmentPacket.sendListForAll(ctx.getSource().getLevel());
			ctx.getSource().sendSuccess(() -> RecipeHelperCommand.copyable(Component.literal("Zone modifiée à '" + p + "'"), ls.get().toNBT().toString()).withStyle(st -> st.withColor(ChatFormatting.GREEN).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("NBT datas: " + ls.get().toNBT() + "\n(Cliquez pour copier)")))), false);
			return 1;
		}
		ctx.getSource().sendSuccess(() -> Component.literal("Pas de zone en :[" + p.getX() + "," + p.getY() + "," + p.getZ() + "]"), false);
		return -1;

	}

	private static int createExec(CommandContext<CommandSourceStack> ctx) {
		BlockPos from = BlockPosArgument.getBlockPos(ctx, "from");
		BlockPos to = BlockPosArgument.getBlockPos(ctx, "to");
		String type = StringArgumentType.getString(ctx, "type");
		CompoundTag nbt = CompoundTagArgument.getCompoundTag(ctx, "nbt");
		EnvironementAreas areas = ctx.getSource().getLevel().getComponent(Components.ENVIRONMENT_AREAS);
		var fac = EnvironementAreas.FACTORIES.get(type);
		if(fac != null) {
			var created = fac.get().fromNBT(nbt);
			created.setArea(new AABB(from, to));
			areas.add(created);
			EnvironmentPacket.sendListForAll(ctx.getSource().getLevel());
			ctx.getSource().sendSuccess(() -> Component.literal("Zone crée."), false);
			return 1;
		}
		ctx.getSource().sendSuccess(() -> Component.literal("Type inconnu: " + type), false);
		return -1;
	}


	private static int getList(CommandContext<CommandSourceStack> ctx) {
		int page = 0;

		try {
			page = IntegerArgumentType.getInteger(ctx, "page");
		} catch(IllegalArgumentException ignored) {
		}
		var base = Component.literal("====Liste des zones environmental [page " + page + "]====\n");
		var ls = ctx.getSource().getLevel().getComponent(Components.ENVIRONMENT_AREAS).getAreas();
		for(int i = page * 10; i < ls.size(); i++) {
			var b = ls.get(i);
			base = base.append(getDisplayVersion(b));
		}
		int finalPage = page;
		var arrowA = Component.literal("[<]").withStyle(st -> st.withColor(ChatFormatting.LIGHT_PURPLE).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(("Précédent")))).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/environmentAreas list " + (finalPage - 1))));
		var arrowB = Component.literal("[>]").withStyle(st -> st.withColor(ChatFormatting.LIGHT_PURPLE).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(("Suivant")))).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/environmentAreas list " + (finalPage + 1))));
		base = base.append("====");
		if(page > 0)
			base = base.append(arrowA).append(Component.literal(" "));
		base = base.append(arrowB).append("====");
		net.minecraft.network.chat.MutableComponent finalBase = base;
		ctx.getSource().sendSuccess(() -> finalBase, false);
		return 1;
	}

	private static int getExec(CommandContext<CommandSourceStack> ctx) {
		BlockPos p = BlockPosArgument.getBlockPos(ctx, "at");
		EnvironementAreas areas = ctx.getSource().getLevel().getComponent(Components.ENVIRONMENT_AREAS);
		var ls = areas.getAt(p.getCenter());
		var base = Component.literal("====Zones à " + p + "====\n");
		for(EffectArea b : ls) {
			base = base.append(getDisplayVersion(b));
		}
		base = base.append("================");

		net.minecraft.network.chat.MutableComponent finalBase = base;
		ctx.getSource().sendSuccess(() -> finalBase, false);

		return ls.isEmpty() ? 0 : 1;

	}

	private static MutableComponent getDisplayVersion(EffectArea area) {
		return RecipeHelperCommand.copyable(Component.literal(area.getArea() + "\n"), area.toNBT().toString()).withStyle(st -> st.withColor(ChatFormatting.GREEN).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("NBT datas: " + area.toNBT() + "\n(Cliquez pour copier)"))));
	}

	private static int removeExec(CommandContext<CommandSourceStack> ctx) {
		BlockPos p = BlockPosArgument.getBlockPos(ctx, "at");
		EnvironementAreas areas = ctx.getSource().getLevel().getComponent(Components.ENVIRONMENT_AREAS);
		var ls = areas.getAtFirst(p.getCenter());
		if(ls.isPresent()) {
			areas.remove(ls.get());

			ctx.getSource().sendSuccess(() -> RecipeHelperCommand.copyable(Component.literal("Zone supprimé à '" + p + "'"), ls.get().toNBT().toString()).withStyle(st -> st.withColor(ChatFormatting.GREEN).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("NBT datas: " + ls.get().toNBT() + "\n(Cliquez pour copier)")))), false);
			return 1;
		}
		ctx.getSource().sendSuccess(() -> Component.literal("Pas de zone en :[" + p.getX() + "," + p.getY() + "," + p.getZ() + "]"), false);
		return -1;

	}
}
