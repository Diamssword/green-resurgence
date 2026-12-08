package com.diamssword.greenresurgence.commands;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.items.helpers.IStructureProvider;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.command.v2.ArgumentTypeRegistry;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.commands.arguments.StringRepresentableArgument;
import net.minecraft.commands.synchronization.SingletonArgumentInfo;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import java.util.Collection;
import java.util.stream.Stream;

import static net.minecraft.commands.Commands.argument;

public class StructureItemCommand {

	private static final SuggestionProvider<CommandSourceStack> SUGGESTION_PROVIDER = (context, builder) -> {
		IStructureProvider.StructureType type = StructureTypeArgumentType.getStructureType(context, "type");
		if(type == IStructureProvider.StructureType.jigsaw) {
			Collection<ResourceKey<StructureTemplatePool>> collection = ((CommandSourceStack) context.getSource()).getServer().registryAccess().registryOrThrow(Registries.TEMPLATE_POOL).registryKeySet();
			return SharedSuggestionProvider.suggestResource(collection.stream().map(ResourceKey::location), builder);
		} else {
			Stream<ResourceLocation> collection = ((CommandSourceStack) context.getSource()).getServer().getStructureManager().listTemplates();
			return SharedSuggestionProvider.suggestResource(collection, builder);
		}
	};

	public static void register(LiteralArgumentBuilder<CommandSourceStack> builder) {
		builder.requires(ctx -> ctx.hasPermission(2))
				.then(Commands.argument("targets", EntityArgument.players())
						.then(argument("type", StructureTypeArgumentType.structureType())
								.then(argument("structure", ResourceLocationArgument.id()).suggests(SUGGESTION_PROVIDER)
										.executes(ctx -> {
											Collection<ServerPlayer> players = EntityArgument.getPlayers(ctx, "targets");
											ResourceLocation id = ResourceLocationArgument.getId(ctx, "structure");
											IStructureProvider.StructureType type = StructureTypeArgumentType.getStructureType(ctx, "type");
											ItemStack st = new ItemStack(MItems.UNIVERSAL_PLACER);
											CompoundTag tag = st.getOrCreateTag();
											tag.putString("structure", id.toString());
											tag.putInt("type", type.id);
											players.forEach(v -> {
												v.addItem(st);
											});
											return 1;
										}))));
		ArgumentTypeRegistry.registerArgumentType(new ResourceLocation(GreenResurgence.ID, "structure_type"), StructureTypeArgumentType.class, SingletonArgumentInfo.contextFree(StructureTypeArgumentType::structureType));

	}

	public static class StructureTypeArgumentType extends StringRepresentableArgument<IStructureProvider.StructureType> {
		private StructureTypeArgumentType() {
			super(StringRepresentable.fromEnum(IStructureProvider.StructureType::values), IStructureProvider.StructureType::values);
		}

		public static StructureTypeArgumentType structureType() {
			return new StructureTypeArgumentType();
		}

		public static IStructureProvider.StructureType getStructureType(CommandContext<CommandSourceStack> context, String id) {
			return context.getArgument(id, IStructureProvider.StructureType.class);
		}
	}
}
