package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.systems.faction.BaseInteractions;
import com.diamssword.greenresurgence.systems.lootables.IAdvancedLootableBlock;
import com.diamssword.greenresurgence.systems.lootables.LootEntry;
import com.diamssword.greenresurgence.systems.lootables.LootableLogic;
import com.diamssword.greenresurgence.systems.lootables.Lootables;
import com.diamssword.greenresurgence.systems.lootables.LootedChunkData;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AdventureInteract {
	static Map<Player, Long> cooldowns = new HashMap<>();

	public record BlockInteract(BlockPos pos) {
	}

	public record AllowedList(ResourceLocation[] blocks, ResourceLocation[] items) {
	}

	public static void init() {
		Channels.MAIN.registerClientbound(AllowedList.class, (msg, ctx) -> {
			BaseInteractions.allowedListSynced.fromPacket(msg);
		});
		Channels.MAIN.registerServerbound(BlockInteract.class, (msg, ctx) -> {
			ServerPlayer player = ctx.player();
			if(player.gameMode.getGameModeForPlayer() != GameType.ADVENTURE || !checkCooldown(player))
				return;
			if(player.position().distanceTo(msg.pos.getCenter()) >= 16)
				return;

			Level level = player.level();
			BlockState state = level.getBlockState(msg.pos);
			ItemStack st = player.getMainHandItem();

			if(state.hasBlockEntity() && level.getBlockEntity(msg.pos) instanceof IAdvancedLootableBlock res) {
				if(res.canBeInteracted()) {
					setCooldown(player);
					res.lootBlock(player);
				}
				return;
			}

			if(!LootableLogic.meetBreakRequirement(st, state, player))
				return;

			LootedChunkData data = LootedChunkData.get(level, msg.pos);
			LootEntry entry = data.get(msg.pos);
			if(entry == null) {
				if(Lootables.loader.getTable(state.getBlock()).isEmpty())
					return;
				entry = data.getOrCreate((ServerLevel) level, msg.pos, state);
				if(entry == null)
					return;
			} else if(!entry.isValidFor(state)) {
				data.remove(msg.pos);
				return;
			}

			if(entry.isBroken())
				return;

			setCooldown(player);
			if(!LootableLogic.damage(player, data, msg.pos, entry))
				return;

			st.mineBlock(level, state, msg.pos, player);
			Lootables.loader.getTable(entry.original().getBlock()).ifPresent(l -> {
				if(l.getConnected() != null) {
					for(var dir : Direction.values()) {
						if(dir.getAxis() != Direction.Axis.Y)
							interactAdjacentBlock(player, msg.pos.relative(dir), level, l.getConnected());
					}
				}
			});
		});
	}

	private static void interactAdjacentBlock(ServerPlayer player, BlockPos pos, Level world, Block block) {
		BlockState state = world.getBlockState(pos);
		LootedChunkData data = LootedChunkData.get(world, pos);
		LootEntry entry = data.get(pos);

		if(entry != null) {
			if(!entry.isValidFor(state))
				data.remove(pos);
			else if(!entry.isBroken())
				LootableLogic.damage(player, data, pos, entry);
		} else if(state.getBlock() == block) {
			if(Lootables.loader.getTable(state.getBlock()).isEmpty())
				return;
			entry = data.getOrCreate((ServerLevel) world, pos, state);
			if(entry != null)
				LootableLogic.damage(player, data, pos, entry);
		}
	}

	private static boolean checkCooldown(Player player) {
		if(cooldowns.containsKey(player)) {
			return player.level().getGameTime() > cooldowns.get(player) + 10;
		}
		return true;
	}

	private static void setCooldown(Player player) {
		cooldowns.put(player, player.level().getGameTime());
	}
}
