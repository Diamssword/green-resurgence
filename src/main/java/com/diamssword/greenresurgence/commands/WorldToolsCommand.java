package com.diamssword.greenresurgence.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class WorldToolsCommand {

	public static void register(LiteralArgumentBuilder<CommandSourceStack> builder) {
		//	var apply=CommandManager.literal("apply").then(CommandManager.argument("from", BlockPosArgumentType.blockPos()).then(CommandManager.argument("to", BlockPosArgumentType.blockPos()).executes(WorldToolsCommand::selectPatternChest)));
		var select = Commands.literal("select").then(Commands.argument("chest", BlockPosArgument.blockPos()).executes(WorldToolsCommand::selectPatternChest));
		builder.requires(ctx -> ctx.hasPermission(2))
				.then(Commands.literal("palette").then(select));
		//.then(CommandManager.literal("save").then(CommandManager.argument("from", BlockPosArgumentType.blockPos()).then(CommandManager.argument("to", BlockPosArgumentType.blockPos()).executes(WorldToolsCommand::saveExec))));
	}

	private static void sendWEReplaceCommand(CommandContext<CommandSourceStack> ctx, ItemStack in, ItemStack out) {
		if(in.getItem() instanceof BlockItem ib) {
			var b1 = ib.getBlock();
			if(out.getItem() instanceof BlockItem ib1) {
				String cmd = "//replace " + BuiltInRegistries.BLOCK.getKey(b1) + " " + BuiltInRegistries.BLOCK.getKey(ib1.getBlock());
				ctx.getSource().sendSuccess(() -> Component.literal(cmd).withStyle(s -> s.withColor(ChatFormatting.AQUA).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, cmd)).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Cliquez pour executer")))), false);
			}
		}
	}

	private static int selectPatternChest(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		var pos = BlockPosArgument.getLoadedBlockPos(ctx, "chest");
		var inventory = RecipeHelperCommand.getBlockInventory(ctx.getSource(), pos);
		if(inventory != null) {
			Map<Block, Block> map = new HashMap<>();
			boolean simple = inventory.getContainerSize() == 27;
			if(!simple && inventory.getContainerSize() != 54)
				throw new Dynamic3CommandExceptionType((x, y, z) -> Component.literal("The target container at " + x + " " + y + " " + z + " should be a normal or double chest")).create(pos.getX(), pos.getY(), pos.getZ());
			ctx.getSource().sendSuccess(() -> Component.literal("===Palette du coffre[" + pos.getX() + " " + pos.getY() + " " + pos.getZ() + "]===").withStyle(ChatFormatting.GREEN), false);
			ctx.getSource().sendSuccess(() -> Component.literal("(Cliquez sur une commande pour l'executer directement)"), false);

			for(var pass = 0; pass < (simple ? 1 : 3); pass++) {
				for(int i = 0; i < 9; i++) {
					sendWEReplaceCommand(ctx, inventory.getItem((pass * 18) + i), inventory.getItem((pass * 18) + 9 + i));
				}
			}
			ctx.getSource().sendSuccess(() -> Component.literal("=================").withStyle(ChatFormatting.GREEN), false);
		}
		return 1;
	}

	private static int switchPaletteExec(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		Map<String, Integer> map = new HashMap<>();
		int start = IntegerArgumentType.getInteger(ctx, "startAt");
		int res = iterateBlocks(ctx, s -> {
			String n = s.getStructureName();
			int ind = n.lastIndexOf('_');
			if(ind > -1) {

				if(n.length() > ind + 1 && StringUtils.isNumeric(n.substring(ind + 1))) {
					Integer ct = map.getOrDefault(n.substring(0, ind), start);
					s.setStructureName(n.substring(0, ind) + "_" + ct);
					s.setChanged();
					ctx.getSource().getLevel().sendBlockUpdated(s.getBlockPos(), s.getBlockState(), s.getBlockState(), Block.UPDATE_ALL);
					map.put(n.substring(0, ind), ct + 1);
					ctx.getSource().sendSuccess(() -> Component.literal("Sauvegarde de " + s.getStructureName()), false);

				}


			}
		});
		ctx.getSource().sendSuccess(() -> Component.literal("Sauvgarde de " + res + " structures!"), false);
		return res;

	}

	private static int saveExec(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {


		int res = iterateBlocks(ctx, StructureBlockEntity::saveStructure);
		ctx.getSource().sendSuccess(() -> Component.literal("Sauvgarde de " + res + " structures!"), false);
		return res;

	}

	private static int iterateBlocks(CommandContext<CommandSourceStack> ctx, Consumer<StructureBlockEntity> forEach) throws CommandSyntaxException {
		BoundingBox range = BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(ctx, "from"), BlockPosArgument.getLoadedBlockPos(ctx, "to"));
		int k = 0;
		Predicate<BlockInWorld> filter = (v) -> v.getState().getBlock() == Blocks.STRUCTURE_BLOCK;
		for(BlockPos blockPos : BlockPos.betweenClosed(range.minX(), range.minY(), range.minZ(), range.maxX(), range.maxY(), range.maxZ())) {

			if(filter.test(new BlockInWorld(ctx.getSource().getLevel(), blockPos, true))) {
				BlockEntity ent = ctx.getSource().getLevel().getBlockEntity(blockPos);
				if(ent instanceof StructureBlockEntity ste) {
					forEach.accept(ste);
					k++;
				}
			}
		}
		return k;
	}
}
