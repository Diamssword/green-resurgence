package com.diamssword.greenresurgence.systems.faction;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.network.AdventureInteract;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AllowedBlocksList {
	public static TagKey<Block> CAN_BREAK = TagKey.create(BuiltInRegistries.BLOCK.key(), GreenResurgence.asRessource("breakable"));
	public final boolean dontCheckGeneric;
	private final List<Block> allowedBlocks = new ArrayList<>();
	private final List<Item> allowedItems = new ArrayList<>();

	public AllowedBlocksList(boolean dontCheckGeneric) {this.dontCheckGeneric = dontCheckGeneric;}

	/**
	 * Add the block to the list only if it can't be placed by default
	 *
	 * @param world
	 * @param block
	 * @return true if it's been added, false if the rules already allow for placement
	 */
	public boolean addBlockToList(Level world, Block block) {
		if(!canPlaceBlock(world, BlockPos.ZERO, block.defaultBlockState())) {
			allowedBlocks.add(block);
			return true;
		}
		return false;
	}

	public boolean genericCanPlaceBlock(Level world, BlockPos pos, BlockState blockstate) {
		if(!blockstate.isCollisionShapeFullBlock(world, pos))
			return true;
		return blockstate.is(CAN_BREAK);
	}

	public void fromPacket(AdventureInteract.AllowedList packet) {
		allowedBlocks.clear();
		allowedItems.clear();
		for(ResourceLocation block : packet.blocks()) {
			allowedBlocks.add(BuiltInRegistries.BLOCK.get(block));
		}
		for(ResourceLocation block : packet.items()) {
			allowedItems.add(BuiltInRegistries.ITEM.get(block));
		}
	}

	public AdventureInteract.AllowedList toPacket() {
		var l1 = allowedItems.stream().map(BuiltInRegistries.ITEM::getKey);
		var l2 = allowedBlocks.stream().map(BuiltInRegistries.BLOCK::getKey);
		return new AdventureInteract.AllowedList(l2.toList().toArray(new ResourceLocation[0]), l1.toList().toArray(new ResourceLocation[0]));
	}

	public boolean genericCanBreakBlock(Level world, BlockPos pos, BlockState blockstate) {
		return genericCanPlaceBlock(world, pos, blockstate);
	}

	public boolean canBreakBlock(Level world, BlockPos pos, BlockState blockState) {
		return canPlaceBlock(world, pos, blockState);
	}

	public boolean canPlaceBlock(Level world, BlockPos pos, BlockState blockstate) {
		if(dontCheckGeneric || !genericCanPlaceBlock(world, pos, blockstate)) {
			return allowedBlocks.contains(blockstate.getBlock());
		}
		return true;
	}

	public boolean canUseItem(Level world, BlockPos pos, ItemStack stack) {

		if(stack.getItem() instanceof BlockItem be) {
			return canPlaceBlock(world, pos, be.getBlock().defaultBlockState());
		} else
			return allowedItems.contains(stack.getItem());
	}

	public void clear() {
		allowedBlocks.clear();
		allowedItems.clear();
	}
}
