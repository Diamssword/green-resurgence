package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.blockEntities.LootedBlockEntity;
import com.diamssword.greenresurgence.systems.faction.BaseInteractions;
import com.diamssword.greenresurgence.systems.faction.worldSnapshot.ChunkSnapshot;
import com.diamssword.greenresurgence.systems.lootables.IAdvancedLootableBlock;
import com.diamssword.greenresurgence.systems.lootables.LootableLogic;
import com.diamssword.greenresurgence.systems.lootables.Lootables;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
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

			if(ctx.player().gameMode.getGameModeForPlayer() == GameType.ADVENTURE && checkCooldown(ctx.player())) {
				if(ctx.player().position().distanceTo(msg.pos.getCenter()) < 16) {
					ItemStack st = ctx.player().getMainHandItem();
					BlockState state = ctx.player().level().getBlockState(msg.pos);
					if(state.getBlock() == MBlocks.LOOTED_BLOCK) {
						LootedBlockEntity ent = MBlocks.LOOTED_BLOCK.getBlockEntity(msg.pos, ctx.player().level());
						if(st != null && LootableLogic.meetBreakRequirement(st, ent.getRealBlock(), ctx.player())) {
							setCooldown(ctx.player());
							ent.attackBlock(ctx.player());
							st.mineBlock(ctx.player().level(), state, msg.pos, ctx.player());
							Lootables.loader.getTable(ent.getRealBlock().getBlock()).ifPresent(l -> {
								if(l.getConnected() != null) {
									for(var dir : Direction.values()) {
										if(dir.getAxis() != Direction.Axis.Y) {
											interactAdjacentBlock(ctx.player(), msg.pos.relative(dir), ctx.player().level(), l.getConnected());
										}
									}
								}
							});
						}
					} else if(state.hasBlockEntity() && ctx.player().level().getBlockEntity(msg.pos) instanceof IAdvancedLootableBlock res) {
						if(res.canBeInteracted()) {
							setCooldown(ctx.player());
							res.lootBlock(ctx.player());
						}
					} else if(st != null && LootableLogic.meetBreakRequirement(st, state, ctx.player())) {
						ctx.player().level().setBlockAndUpdate(msg.pos, MBlocks.LOOTED_BLOCK.defaultBlockState());
						var te = MBlocks.LOOTED_BLOCK.getBlockEntity(msg.pos, ctx.player().level());
						te.setRealBlock(state);
						setCooldown(ctx.player());
						te.lastBreak = System.currentTimeMillis();
						te.setChanged();
						st.mineBlock(ctx.player().level(), state, msg.pos, ctx.player());
						LootableLogic.giveLoot(ctx.player(), msg.pos, state);
						ctx.player().level().levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, msg.pos, Block.getId(state));
						ChunkSnapshot.getSnapshotFor(ctx.player().level(), msg.pos).putBlock(msg.pos, ctx.player().level().getBlockState(msg.pos), false);
						ctx.player().level().playSound(null, msg.pos, state.getSoundType().getBreakSound(), SoundSource.BLOCKS, 0.5f, 1f + (float) Math.random());
						Lootables.loader.getTable(state.getBlock()).ifPresent(l -> {
							if(l.getConnected() != null) {
								for(var dir : Direction.values()) {
									if(dir.getAxis() != Direction.Axis.Y) {
										interactAdjacentBlock(ctx.player(), msg.pos.relative(dir), ctx.player().level(), l.getConnected());
									}
								}
							}
						});
					}
				}
			}
		});
	}

	private static void interactAdjacentBlock(ServerPlayer player, BlockPos pos, Level world, Block block) {
		BlockState state = player.level().getBlockState(pos);
		if(state.getBlock() == MBlocks.LOOTED_BLOCK) {
			LootedBlockEntity ent = MBlocks.LOOTED_BLOCK.getBlockEntity(pos, world);
			ent.attackBlock(player);
		} else if(state.getBlock() == block) {
			player.level().setBlockAndUpdate(pos, MBlocks.LOOTED_BLOCK.defaultBlockState());
			var te = MBlocks.LOOTED_BLOCK.getBlockEntity(pos, world);
			te.setRealBlock(state);
			setCooldown(player);
			te.lastBreak = System.currentTimeMillis();
			te.setChanged();
			LootableLogic.giveLoot(player, pos, state);
			ChunkSnapshot.getSnapshotFor(world, pos).putBlock(pos, world.getBlockState(pos), false);
			world.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));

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
