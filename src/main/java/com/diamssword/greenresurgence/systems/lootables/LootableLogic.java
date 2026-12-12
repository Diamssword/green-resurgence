package com.diamssword.greenresurgence.systems.lootables;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.LootedBlockEntity;
import com.diamssword.greenresurgence.containers.Containers;
import com.diamssword.greenresurgence.containers.grids.ExtractOnlyGrid;
import com.diamssword.greenresurgence.network.LootedPackets;
import com.diamssword.greenresurgence.systems.equipement.IEquipementItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class LootableLogic {
	public static InteractionResult onRightClick(Player player, Level w, InteractionHand hand, BlockHitResult hit) {
		if(player instanceof ServerPlayer pl && pl.gameMode.getGameModeForPlayer() == GameType.ADVENTURE) {
			BlockPos pos = hit.getBlockPos();
			BlockState state = player.level().getBlockState(pos);
			LootedChunkData data = LootedChunkData.get(player.level(), pos);
			LootEntry entry = data.get(pos);

			if(entry != null) {
				if(!entry.isValidFor(state)) {
					data.remove(pos);
					return InteractionResult.PASS;
				}
				// The empty visual is not lootable anymore; let it behave normally.
				if(entry.isBroken())
					return InteractionResult.PASS;
				if(isContainer(entry.original())) {
					openInventory(pl, data, pos, entry);
					return InteractionResult.SUCCESS;
				}
				return InteractionResult.PASS;
			}

			if(isContainer(state)) {
				entry = data.getOrCreate((ServerLevel) player.level(), pos, state);
				if(entry == null)
					return InteractionResult.PASS;
				openInventory(pl, data, pos, entry);
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.PASS;
	}

	public static void openInventory(ServerPlayer player, LootedChunkData data, BlockPos pos, LootEntry entry) {
		var inventory = entry.getOrCreateInventory(player, pos, data);
		Containers.createHandler(player, pos, (sync, inv, p1) ->
				new LootedBlockEntity.Container(sync, player, new ExtractOnlyGrid("loot", inventory, 3, 3)));
	}

	/**
	 * Applies one loot hit and syncs the new progress to tracking players.
	 */
	public static boolean damage(ServerPlayer player, LootedChunkData data, BlockPos pos, LootEntry entry) {
		ServerLevel level = (ServerLevel) player.level();
		BlockState current = level.getBlockState(pos);
		if(!entry.isValidFor(current)) {
			data.remove(pos);
			return false;
		}
		if(entry.durability() <= 0)
			return false;

		BlockState original = entry.original();
		giveLoot(player, pos, original);
		level.playSound(null, pos, original.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.5f, 1f + (float) Math.random());
		level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(original));

		entry.decrement();
		data.setDirty();
		if(entry.durability() <= 0) {
			level.setBlock(pos, entry.empty(), Block.UPDATE_ALL);
			LootedPackets.sendRemove(level, pos);
		} else {
			LootedPackets.sendProgress(level, pos, entry.durability());
		}
		return true;
	}

	public static void giveLoot(ServerPlayer player, BlockPos pos, BlockState state) {
		LootParams.Builder lootContextParameterSetB = new LootParams.Builder((ServerLevel) player.level())
				.withParameter(LootContextParams.TOOL, player.getMainHandItem())
				.withParameter(LootContextParams.BLOCK_STATE, state)
				.withParameter(LootContextParams.ORIGIN, pos.getCenter());
		lootContextParameterSetB.withDynamicDrop(Lootables.ANY_LOOTABLEFN, c -> {
			var tables1 = new ArrayList<>(Lootables.loader.getTables());
			var tables = tables1.get((int) (Math.random() * tables1.size()));
			var t = new ArrayList<>(tables.getTables());
			var table = t.get((int) (Math.random() * t.size()));
			LootTable lootTable = player.level().getServer().getLootData().getLootTable(table);
			lootTable.getRandomItems(lootContextParameterSetB.create(LootContextParamSets.BLOCK), c);
		});
		var lootContextParameterSet = lootContextParameterSetB.create(LootContextParamSets.BLOCK);

		ServerLevel serverWorld = lootContextParameterSet.getLevel();
		ItemStack st = lootContextParameterSet.getParameter(LootContextParams.TOOL);
		var tool = getGoodTool(st, state, 2);


		if(tool != null) {
			var loot = findLootTag(state, tool);
			if(loot != null) {
				List<ItemStack> granted = new ArrayList<>();
				LootTable lootTable = serverWorld.getServer().getLootData().getLootTable(loot);
				lootTable.getRandomItems(lootContextParameterSet, l -> {
					ItemStack before = l.copy();
					if(!player.addItem(l) && !l.isEmpty())
						player.spawnAtLocation(l);
					// Only tell the client about what actually ended up in the inventory.
					int added = before.getCount() - l.getCount();
					if(added > 0)
						granted.add(before.copyWithCount(added));
				});
				if(!granted.isEmpty())
					LootedPackets.sendLootPopup(player, granted);
			}
		}
	}

	private static final Random rand = new Random();

	public static void createLootInventory(ServerPlayer player, BlockPos pos, BlockState state, Container inv) {
		LootParams lootContextParameterSet = new LootParams.Builder((ServerLevel) player.level())
				.withParameter(LootContextParams.TOOL, player.getMainHandItem())
				.withParameter(LootContextParams.BLOCK_STATE, state)
				.withParameter(LootContextParams.ORIGIN, pos.getCenter())
				.create(LootContextParamSets.BLOCK);
		ServerLevel serverWorld = lootContextParameterSet.getLevel();
		var loot = findLootTag(state, Lootables.CONTAINER.location());
		if(loot != null) {
			LootTable lootTable = serverWorld.getServer().getLootData().getLootTable(loot);
			lootTable.fill(inv, lootContextParameterSet, rand.nextLong());
			inv.setChanged();
		}
	}

	private static ResourceLocation findLootTag(BlockState state, ResourceLocation tool) {
		return Lootables.getTableForBlock(state.getBlock(), tool);

	}

	public static boolean isDestroyInteract(ResourceLocation tool) {
		return !tool.equals(Lootables.CONTAINER.location());
	}

	public static boolean isGoodTool(ItemStack tool, BlockState block, int mode) {
		return getGoodTool(tool, block, mode) != null;
	}

	public static boolean isContainer(BlockState block) {
		return Lootables.isGoodTool(block.getBlock(), Lootables.CONTAINER.location());
	}

	public static boolean meetBreakRequirement(ItemStack tool, BlockState block, Player player) {

		var t = getGoodTool(tool, block, 0);
		if(t != null) {
			return Lootables.meetRequirement(block.getBlock(), t, player);
		}
		return false;
	}

	/**
	 * @param tool  tool itemstack
	 * @param block block to test
	 * @param mode  0= left click only 1= right click only 2= both
	 * @return the tool ID or null;
	 */
	public static ResourceLocation getGoodTool(ItemStack tool, BlockState block, int mode) {

		/*if(tool.isEmpty() && block != null) {
			if(Lootables.isGoodTool(block.getBlock(), Lootables.CONTAINER.id()))
				return (mode == 1 || mode == 2) ? Lootables.CONTAINER.id() : null;
			else if(Lootables.isGoodTool(block.getBlock(), Lootables.HAND.id()))
				return (mode == 0 || mode == 2) ? Lootables.HAND.id() : null;
			else
				return null;
		}*/
		List<TagKey<Item>> list;
		if(tool.getItem() instanceof IEquipementItem eq)
			list = eq.getEquipment(tool).getTags();
		else
			list = tool.getTags().filter(v -> v.location().getNamespace().equals(GreenResurgence.ID) && v.location().getPath().startsWith("lootable/tools")).toList();

		for(TagKey<Item> it : list) {
			if(Lootables.isGoodTool(block.getBlock(), it.location()))
				return it.location();
		}
		if(block != null) {
			if(Lootables.isGoodTool(block.getBlock(), Lootables.CONTAINER.location())) {
				if(mode == 1 || mode == 2)
					return Lootables.CONTAINER.location();
			} else if(Lootables.isGoodTool(block.getBlock(), Lootables.HAND.location())) {
				if(mode == 0 || mode == 2)
					return Lootables.HAND.location();
			}
		}
		return null;
	}

	public static BlockState copyStateProperties(BlockState original, Block replacement) {
		var res = replacement.defaultBlockState();
		Direction dir = null;
		boolean wat = false;
		for(var p : original.getProperties()) {
			if(p instanceof DirectionProperty pd) {
				dir = original.getValue(pd);
			} else if(p == BlockStateProperties.WATERLOGGED) {
				wat = original.getValue(BlockStateProperties.WATERLOGGED);
			}
		}
		for(var p : res.getProperties()) {
			if(dir != null && p instanceof DirectionProperty pd) {
				if(pd.getPossibleValues().contains(dir))
					res = res.setValue(pd, dir);
			} else if(p == BlockStateProperties.WATERLOGGED)
				res = res.setValue(BlockStateProperties.WATERLOGGED, wat);
		}
		return res;
	}
}
