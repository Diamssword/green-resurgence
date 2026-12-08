package com.diamssword.greenresurgence.commands;

import com.diamssword.greenresurgence.systems.crafting.SimpleRecipe;
import com.diamssword.greenresurgence.systems.crafting.UniversalResource;
import com.google.gson.*;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.Dynamic3CommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.mixin.registry.sync.RegistriesAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.pattern.BlockInWorld;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.LevelResource;
import org.apache.commons.io.FileUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RecipeHelperCommand {
	private static final SuggestionProvider<CommandSourceStack> SUGGESTION_PROVIDER_REGISTRY = (context, builder) -> {
		return SharedSuggestionProvider.suggestResource(RegistriesAccessor.getROOT().registryKeySet().stream().map(ResourceKey::location), builder);

	};

	public static void register(LiteralArgumentBuilder<CommandSourceStack> builder) {
		builder.requires(ctx -> ctx.hasPermission(2))
				.then(Commands.literal("getTags").executes(RecipeHelperCommand::getTagsExec))
				.then(Commands.literal("createRecipe").then(Commands.argument("chest", BlockPosArgument.blockPos())
						.then(Commands.argument("name", StringArgumentType.string()).executes(RecipeHelperCommand::createRecipe))))
				.then(Commands.literal("addToRecipe").then(Commands.argument("chest", BlockPosArgument.blockPos()).then(Commands.argument("name", StringArgumentType.string()).executes(RecipeHelperCommand::addRecipe))))
				.then(Commands.literal("listblocks").then(Commands.argument("from", BlockPosArgument.blockPos()).then(Commands.argument("to", BlockPosArgument.blockPos()).executes(RecipeHelperCommand::listblocks))))
				.then(Commands.literal("placeVariants").then(Commands.argument("from", BlockPosArgument.blockPos()).then(Commands.argument("to", BlockPosArgument.blockPos()).then(Commands.argument("variants", StringArgumentType.string()).executes(RecipeHelperCommand::createVariantBlocks)))))
				.then(Commands.literal("dumbRegistry").then(Commands.argument("registry", StringArgumentType.greedyString()).suggests(SUGGESTION_PROVIDER_REGISTRY).executes(RecipeHelperCommand::dumpCreativeTabs)));

	}

	private static int createVariantBlocks(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		BoundingBox range = BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(ctx, "from"), BlockPosArgument.getLoadedBlockPos(ctx, "to"));
		var rawLs = StringArgumentType.getString(ctx, "variants");
		var list = rawLs.split(",");

		for(BlockPos blockPos : BlockPos.betweenClosed(range.minX(), range.minY(), range.minZ(), range.maxX(), range.maxY(), range.maxZ())) {
			var d = new BlockInWorld(ctx.getSource().getLevel(), blockPos, true);
			if(!d.getState().isAir()) {
				var id = BuiltInRegistries.BLOCK.getKey(d.getState().getBlock());
				var i = 0;
				for(String s : list) {
					var newID = new ResourceLocation(id.getNamespace(), s.replaceAll("\\*", id.getPath()));
					var bl1 = BuiltInRegistries.BLOCK.get(newID);
					if(bl1 != null && bl1 != Blocks.AIR) {
						i++;
						ctx.getSource().getLevel().setBlockAndUpdate(blockPos.offset(0, i, 0), bl1.defaultBlockState());
					}
				}
			}
		}
		ctx.getSource().sendSuccess(() -> Component.literal("Variants crées"), false);
		return 1;
	}

	public static MutableComponent copyable(MutableComponent text, String copied) {
		return text.withStyle(style -> style.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, copied)).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("chat.copy.click"))).withInsertion(copied));
	}

	public static MutableComponent open(MutableComponent text, File file) {
		return text.withStyle(style -> style.withColor(ChatFormatting.GREEN).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_FILE, file.getParentFile().getAbsolutePath())).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal("Ouvrir le dossier"))));
	}

	public static Container getBlockInventory(CommandSourceStack source, BlockPos pos) throws CommandSyntaxException {
		BlockEntity blockEntity = source.getLevel().getBlockEntity(pos);
		if(!(blockEntity instanceof Container)) {
			throw new Dynamic3CommandExceptionType((x, y, z) -> Component.translatable("commands.item.target.not_a_container", new Object[]{x, y, z})).create(pos.getX(), pos.getY(), pos.getZ());
		} else {
			return (Container) blockEntity;
		}
	}

	private static int dumpCreativeTabs(CommandContext<CommandSourceStack> ctx) {
		var stRegist = StringArgumentType.getString(ctx, "registry");
		var registry = RegistriesAccessor.getROOT().get(new ResourceLocation(stRegist));
		StringBuilder str = new StringBuilder();
		for(ResourceKey<?> k : registry.registryKeySet()) {
			str.append(",\n").append(k.location());
		}
		ctx.getSource().sendSuccess(() -> copyable(Component.literal("[Registry dump:" + stRegist + " Cliquez pour copier]"), str.toString()), false);
		return 1;
	}

	private static int listblocks(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		BoundingBox range = BoundingBox.fromCorners(BlockPosArgument.getLoadedBlockPos(ctx, "from"), BlockPosArgument.getLoadedBlockPos(ctx, "to"));
		List<Block> blocks = new ArrayList<>();
		for(BlockPos blockPos : BlockPos.betweenClosed(range.minX(), range.minY(), range.minZ(), range.maxX(), range.maxY(), range.maxZ())) {
			var d = new BlockInWorld(ctx.getSource().getLevel(), blockPos, true);
			if(!d.getState().isAir() && !blocks.contains(d.getState().getBlock())) {
				blocks.add(d.getState().getBlock());
			}
		}
		var t1 = ComponentUtils.formatList(blocks, Optional.of(Component.literal(" ")), v -> Component.literal(BuiltInRegistries.BLOCK.getKey(v).toString()));
		ctx.getSource().sendSuccess(() -> copyable(t1, t1.getString()), false);
		return 1;
	}

	private static int addRecipe(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		var pos = BlockPosArgument.getLoadedBlockPos(ctx, "chest");
		var storage = getBlockInventory(ctx.getSource(), pos);
		List<ItemStack> ingrs = new ArrayList<>();
		for(int i = 0; i < storage.getContainerSize(); i++) {
			if(!storage.getItem(i).isEmpty())
				ingrs.add(storage.getItem(i));
		}
		var path = ctx.getSource().getLevel().getServer().getWorldPath(LevelResource.DATAPACK_DIR);
		var id = StringArgumentType.getString(ctx, "name");
		var fold = new File(path.toFile(), "generatedr/green_resurgence/grecipes/" + id + ".json");
		try {
			JsonObject recip = JsonParser.parseString(FileUtils.readFileToString(fold, StandardCharsets.UTF_8)).getAsJsonObject();

			var base = new ArrayList<UniversalResource>();
			if(recip.has("results")) {
				recip.get("results").getAsJsonArray().forEach(v -> {
					try {
						base.add(UniversalResource.deserializer(v.getAsJsonObject()));
					} catch(Exception e) {
						ctx.getSource().sendFailure(Component.literal("can't read json"));

					}
				});
			} else if(recip.has("result")) {
				try {
					base.add(UniversalResource.deserializer(recip.get("result").getAsJsonObject()));
				} catch(Exception e) {
					ctx.getSource().sendFailure(Component.literal("can't read json"));
					return -1;
				}

			}
			ingrs.forEach(v -> base.add(UniversalResource.fromItem(v)));
			var arr = new JsonArray();
			base.forEach(v -> arr.add(v.serializer()));
			recip.remove("result");
			recip.add("results", arr);
			recip.addProperty("type", "multi");
			ctx.getSource().sendSuccess(() -> copyable(Component.literal("[JSON crée, cliquez pour copier]"), recip.toString()), false);
			try {
				fold.getParentFile().mkdirs();
				FileWriter w = new FileWriter(fold);
				Gson gson = new GsonBuilder().setPrettyPrinting().create();
				w.write(gson.toJson(recip));
				w.close();
				ctx.getSource().sendSuccess(() -> open(Component.literal("[Recette Modifiée]"), fold), false);
			} catch(IOException e) {
				e.printStackTrace();
			}
		} catch(IOException e) {
			ctx.getSource().sendFailure(Component.literal("can't read json"));
			return -1;
		}
		return 1;
	}

	private static int createRecipe(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		var pos = BlockPosArgument.getLoadedBlockPos(ctx, "chest");
		var storage = getBlockInventory(ctx.getSource(), pos);
		List<ItemStack> ingrs = new ArrayList<>();
		for(int i = 0; i < storage.getContainerSize() - 1; i++) {
			if(!storage.getItem(i).isEmpty())
				ingrs.add(storage.getItem(i));
		}
		var res = storage.getItem(storage.getContainerSize() - 1);
		var i = new SimpleRecipe(UniversalResource.fromItem(res), ingrs.stream().map(UniversalResource::fromItem).toList());
		var sel = i.serialize();
		sel.addProperty("type", "simple");
		var path = ctx.getSource().getLevel().getServer().getWorldPath(LevelResource.DATAPACK_DIR);
		var id = StringArgumentType.getString(ctx, "name");
		var fold = new File(path.toFile(), "generatedr/green_resurgence/grecipes/" + id + ".json");
		ctx.getSource().sendSuccess(() -> copyable(Component.literal("[JSON modifié, cliquez pour copier]"), sel.toString()), false);
		try {
			fold.getParentFile().mkdirs();
			FileWriter w = new FileWriter(fold);
			Gson gson = new GsonBuilder().setPrettyPrinting().create();
			w.write(gson.toJson(sel));
			w.close();
			ctx.getSource().sendSuccess(() -> open(Component.literal("[Recette Sauvegardée]"), fold), false);
		} catch(IOException e) {
			e.printStackTrace();
		}
		return 1;
	}

	private static int getTagsExec(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
		if(ctx.getSource().isPlayer()) {
			var item = ctx.getSource().getPlayer().getMainHandItem();
			ctx.getSource().sendSuccess(() -> Component.literal("ItemTags:").withStyle(ChatFormatting.BOLD), false);
			var ls = ComponentUtils.formatList(item.getTags().toList(), Optional.empty(), v -> Component.literal(v.location().toString()));
			ctx.getSource().sendSuccess(() -> copyable(ls, ls.getString()), false);
			if(item.getItem() instanceof BlockItem bi) {
				ctx.getSource().sendSuccess(() -> Component.literal("\nBlockTags:").withStyle(ChatFormatting.BOLD), false);
				var ls1 = ComponentUtils.formatList(bi.getBlock().defaultBlockState().getTags().toList(), Optional.empty(), v -> Component.literal(v.location().toString()));
				ctx.getSource().sendSuccess(() -> copyable(ls1, ls1.getString()), false);
			}
			return 1;
		} else
			ctx.getSource().sendFailure(Component.literal("Must be executed by player"));
		return -1;
	}
}
