package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.items.helpers.IStructureProvider;
import com.diamssword.greenresurgence.structure.JigsawHelper;
import com.diamssword.greenresurgence.structure.StructureInfos;
import com.diamssword.greenresurgence.structure.StructureProcessor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public class JigsawPlacerItem extends Item implements IStructureProvider {
	private final ResourceLocation structureName;

	public JigsawPlacerItem(Item.Properties properties, ResourceLocation structurename) {
		super(properties);
		this.structureName = structurename;
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		if(stack.hasTag()) {
			if(stack.getTag().contains("pos")) {
				BlockPos p = BlockPos.of(stack.getTag().getLong("pos"));
				tooltip.add(Component.literal("Placement à:").append(Component.nullToEmpty(p.getX() + " " + p.getY() + " " + p.getZ())));
			}
			if(stack.getTag().contains("dir")) {

				tooltip.add(Component.literal("Orientation:").append(Component.nullToEmpty(Direction.from3DDataValue(stack.getTag().getInt("dir")).toString())));
			}
		}
		tooltip.add(Component.literal("Clique droit sur un bloc pour choisir le placement et la direction.").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Clique droit à nouveau au même endroit pour placer").withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Sneak au moment du placement pour ne remplacer QUE l'air").withStyle(ChatFormatting.GRAY));

	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		if(context.getLevel().isClientSide || context.getPlayer() == null) return InteractionResult.PASS;
		if(structureName == null) return InteractionResult.CONSUME;

		CompoundTag tag = context.getItemInHand().getOrCreateTag();
		if(tag.contains("pos")) {
			BlockPos pos = BlockPos.of(tag.getLong("pos"));
			var dir = Direction.from3DDataValue(tag.getInt("dir"));
			if(pos.equals(context.getClickedPos().relative(context.getClickedFace()))) {
				boolean res = loadStructure((ServerPlayer) context.getPlayer(), (ServerLevel) context.getLevel(), structureName, pos, dir);
				tag.remove("pos");
				tag.remove("dir");
				if(!res) {
					context.getPlayer().displayClientMessage(Component.nullToEmpty("Impossible de charger " + this.structureName), true);
				}
				return res ? InteractionResult.SUCCESS : InteractionResult.FAIL;
			} else {
				tag.putLong("pos", context.getClickedPos().relative(context.getClickedFace()).asLong());
				tag.putInt("dir", context.getHorizontalDirection().get3DDataValue());
				return InteractionResult.SUCCESS;
			}
		} else {
			tag.putLong("pos", context.getClickedPos().relative(context.getClickedFace()).asLong());
			tag.putInt("dir", context.getHorizontalDirection().get3DDataValue());
			return InteractionResult.SUCCESS;
		}

	}

	public boolean loadStructure(ServerPlayer playerEntity, ServerLevel serverLevel, ResourceLocation structureName, BlockPos blockPos, Direction facing) {
		if(structureName != null) {
			try {
				return loadJigSaw(playerEntity, serverLevel, blockPos, facing);
			} catch(Exception e) {
				return false;
			}
		}
		return false;
	}

	public boolean loadJigSaw(ServerPlayer playerEntity, ServerLevel world, BlockPos pos, Direction dir) {
		//BlockPos blockPos = pos.offset(dir);
		BlockPos blockPos = pos.relative(Direction.UP);
		Registry<StructureTemplatePool> registry = world.registryAccess().registryOrThrow(Registries.TEMPLATE_POOL);
		ResourceKey<StructureTemplatePool> ent = ResourceKey.create(Registries.TEMPLATE_POOL, this.structureName);
		Holder.Reference<StructureTemplatePool> registryEntry = registry.getHolderOrThrow(ent);
		ChunkGenerator chunkGenerator = world.getChunkSource().getGenerator();
		StructureTemplateManager structureTemplateManager = world.getStructureManager();
		StructureManager structureAccessor = world.structureManager();
		RandomSource random = world.getRandom();
		Structure.GenerationContext context = new Structure.GenerationContext(world.registryAccess(), chunkGenerator, chunkGenerator.getBiomeSource(), world.getChunkSource().randomState(), structureTemplateManager, world.getSeed(), new ChunkPos(pos), world, biome -> true);
		Optional<Structure.GenerationStub> optional = JigsawHelper.generate(context, registryEntry, Optional.of(StructureInfos.PLACER_ENTRY), 32, blockPos, false, Optional.empty(), 128, StructureInfos.getRotation(dir));
		StructureProcessor.setPlayerPlacement(playerEntity);
		if(optional.isEmpty())
			optional = JigsawHelper.generate(context, registryEntry, Optional.empty(), 32, blockPos, true, Optional.empty(), 128, StructureInfos.getRotation(dir));
		if(optional.isPresent()) {
			StructurePiecesBuilder structurePiecesCollector = optional.get().getPiecesBuilder();
			for(StructurePiece structurePiece : structurePiecesCollector.build().pieces()) {
				if(!(structurePiece instanceof PoolElementStructurePiece poolStructurePiece)) continue;
				poolStructurePiece.place((WorldGenLevel) world, structureAccessor, chunkGenerator, random, BoundingBox.infinite(), pos, false);
			}
			StructureProcessor.clearPlayerPlacement();
			return true;
		}
		StructureProcessor.clearPlayerPlacement();
		return false;
	}

	@Override
	public BlockPos getPosition(ItemStack stack, Level w) {
		CompoundTag tag = stack.getOrCreateTag();
		if(tag.contains("pos")) {
			return BlockPos.of(tag.getLong("pos"));
		}
		return null;
	}

	@Override
	public Direction getDirection(ItemStack stack, Level w) {
		CompoundTag tag = stack.getOrCreateTag();
		if(tag.contains("dir")) {
			return Direction.from3DDataValue(tag.getInt("dir"));
		}
		return Direction.NORTH;
	}

	@Override
	public ResourceLocation getStructureName(ItemStack stack, Level w) {
		return this.structureName;
	}

	@Override
	public IStructureProvider.StructureType strutctureType(ItemStack stack, Level w) {
		return IStructureProvider.StructureType.jigsaw;
	}


}
