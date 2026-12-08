package com.diamssword.greenresurgence.commands;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import org.apache.commons.lang3.StringUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class StructureBlockHelperCommand {


	public static void register(LiteralArgumentBuilder<CommandSourceStack> builder) {
		builder.requires(ctx -> ctx.hasPermission(2)).then(Commands.argument("from", BlockPosArgument.blockPos()).then(Commands.argument("to", BlockPosArgument.blockPos())
				.then(Commands.literal("rename").then(Commands.argument("startAt", IntegerArgumentType.integer(0)).executes(StructureBlockHelperCommand::renameExec)))
				.then(Commands.literal("replace").then(Commands.argument("replace", StringArgumentType.string()).then(Commands.argument("with", StringArgumentType.string()).executes(StructureBlockHelperCommand::regexExec))))
				.then(Commands.literal("save").executes(StructureBlockHelperCommand::saveExec)))
		);
	}

	private static int regexExec(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		String from = StringArgumentType.getString(ctx, "replace");
		String to = StringArgumentType.getString(ctx, "with");
		int res = iterateBlocksAndJiggsaw(ctx, s -> {
			String n = s.getStructureName();
			s.setStructureName(n.replaceAll(from, to));
			s.setChanged();
			ctx.getSource().getLevel().sendBlockUpdated(s.getBlockPos(), s.getBlockState(), s.getBlockState(), Block.UPDATE_ALL);
		}, (s) -> {
			String n = s.getPool().location().toString();
			s.setPool(ResourceKey.create(Registries.TEMPLATE_POOL, new ResourceLocation(n.replaceAll(from, to))));
			s.setChanged();
			ctx.getSource().getLevel().sendBlockUpdated(s.getBlockPos(), s.getBlockState(), s.getBlockState(), Block.UPDATE_ALL);
		});
		ctx.getSource().sendSuccess(() -> Component.literal("Modifications de " + res + " structures!"), false);
		return res;

	}

	private static int renameExec(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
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
					ctx.getSource().sendSuccess(() -> Component.literal("Rename de " + s.getStructureName()), false);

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

	private static int iterateBlocksAndJiggsaw(CommandContext<CommandSourceStack> ctx, Consumer<StructureBlockEntity> forEach, Consumer<JigsawBlockEntity> forEach2) throws CommandSyntaxException {
		BoundingBox range = BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(ctx, "from"), BlockPosArgument.getLoadedBlockPos(ctx, "to"));
		int k = 0;
		Predicate<BlockInWorld> filter = (v) -> v.getState().getBlock() == Blocks.STRUCTURE_BLOCK || v.getState().getBlock() == Blocks.JIGSAW;
		for(BlockPos blockPos : BlockPos.betweenClosed(range.minX(), range.minY(), range.minZ(), range.maxX(), range.maxY(), range.maxZ())) {
			if(filter.test(new BlockInWorld(ctx.getSource().getLevel(), blockPos, true))) {
				BlockEntity ent = ctx.getSource().getLevel().getBlockEntity(blockPos);
				if(ent instanceof StructureBlockEntity ste) {
					forEach.accept(ste);
					k++;
				} else if(ent instanceof JigsawBlockEntity ste) {
					forEach2.accept(ste);
					k++;
				}
			}
		}
		return k;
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
