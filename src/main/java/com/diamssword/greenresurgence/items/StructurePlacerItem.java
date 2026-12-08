package com.diamssword.greenresurgence.items;


import com.diamssword.greenresurgence.items.helpers.IStructureProvider;
import com.diamssword.greenresurgence.structure.StructureInfos;
import com.diamssword.greenresurgence.structure.StructureProcessor;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;


public class StructurePlacerItem extends Item implements IStructureProvider {
	private final ResourceLocation structureName;
	private final boolean centered;

	public StructurePlacerItem(Properties properties, ResourceLocation structurename, boolean centered) {
		super(properties);
		this.centered = centered;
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
		//BlockPos pos1 = context.getBlockPos().add(0, 1, 0);
		if(structureName == null) return InteractionResult.CONSUME;

		CompoundTag tag = context.getItemInHand().getOrCreateTag();
		if(tag.contains("pos")) {
			BlockPos pos = BlockPos.of(tag.getLong("pos"));
			var dir = Direction.from3DDataValue(tag.getInt("dir"));
			if(pos.equals(context.getClickedPos().relative(context.getClickedFace()))) {
				boolean res = loadStructure((ServerPlayer) context.getPlayer(), (ServerLevel) context.getLevel(), structureName, pos, dir, context.getPlayer().isShiftKeyDown());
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

	public boolean loadStructure(ServerPlayer player, ServerLevel serverLevel, ResourceLocation structureName, BlockPos blockPos, Direction facing, boolean mirror) {
		if(structureName != null) {
			StructureTemplateManager structureManager = serverLevel.getStructureManager();
			Optional<StructureTemplate> structure2;
			structure2 = structureManager.get(structureName);
			return structure2.filter(structureTemplate -> this.place(player, serverLevel, structureTemplate, blockPos, facing, mirror)).isPresent();
		} else {return false;}
	}

	public boolean place(ServerPlayer player, ServerLevel serverLevel, StructureTemplate structure, BlockPos blockPos, Direction facing, boolean mirror) {
		StructureProcessor.setPlayerPlacement(player);
		StructurePlaceSettings structurePlacementData = new StructurePlaceSettings().setMirror(Mirror.values()[mirror ? 1 : 0]).setRotation(StructureInfos.getRotation(facing));
		int[] off = StructureInfos.getOffsetSide(facing, this.centered);
		BlockPos p1 = blockPos.offset(off[0] * (structure.getSize().getX() / 2), 0, off[1] * (structure.getSize().getZ() / 2));
		structure.placeInWorld(serverLevel, p1, p1, structurePlacementData, serverLevel.getRandom(), 2);
		StructureProcessor.clearPlayerPlacement();
		return true;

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
	public StructureType strutctureType(ItemStack stack, Level w) {
		return this.centered ? StructureType.centered : StructureType.normal;
	}


}