package com.diamssword.greenresurgence.systems.faction;

import com.diamssword.greenresurgence.events.BaseEventCallBack;
import com.diamssword.greenresurgence.events.PlaceBlockCallback;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.CurrentZonePacket;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.perimeter.FactionList;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.*;
import com.diamssword.greenresurgence.systems.faction.worldSnapshot.ChunkSnapshot;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class BaseInteractions {

	public static AllowedBlocksList allowedListSynced = new AllowedBlocksList(false);
	public static AllowedBlocksList allowedListRecipe = new AllowedBlocksList(true);


	public static void register() {
		// ServerTickEvents.START_WORLD_TICK.register(BaseInteractions::playerTick);
		AttackBlockCallback.EVENT.register(BaseInteractions::destroyBlock);
		// UseBlockCallback.EVENT.register(BaseInteractions::placeBlock);

		BaseEventCallBack.ENTER.register(BaseInteractions::onEnter);
		BaseEventCallBack.LEAVE.register(BaseInteractions::onLeave);
		BaseEventCallBack.PLAYER_TICK.register(BaseInteractions::onTickInZone);
		PlaceBlockCallback.EVENT.register(BaseInteractions::placeBlock);
	}

	private static void onTickInZone(ServerPlayer serverPlayerEntity, FactionGuild factionGuild) {
		var dt = serverPlayerEntity.getComponent(Components.PLAYER_DATA);
		dt.healthManager.addContaminationMitigated(-0.1f);
	}

	public static boolean canBreak(Level world, BlockPos pos, BlockState state) {

		return allowedListSynced.canBreakBlock(world, pos, state) || allowedListRecipe.canBreakBlock(world, pos, state);
	}

	public static boolean canPlace(Level world, BlockPos pos, BlockState state) {

		return allowedListSynced.canPlaceBlock(world, pos, state) || allowedListRecipe.canPlaceBlock(world, pos, state);
	}

	private static InteractionResult placeBlock(BlockPlaceContext ctx, BlockState state) {
		if(ctx.getPlayer() != null && ctx.getPlayer() instanceof ServerPlayer pl) {
			if(pl.gameMode.getGameModeForPlayer().equals(GameType.SURVIVAL)) {
				FactionList list = ctx.getLevel().getComponent(Components.BASE_LIST);
				if(list.isAllowedAt(ctx.getClickedPos(), new FactionMember(pl), Perms.PLACE)) {
					if(canPlace(ctx.getLevel(), ctx.getClickedPos(), state)) {
						ChunkSnapshot.getSnapshotFor(ctx.getLevel(), ctx.getClickedPos()).putBlockIfAbsent(ctx.getClickedPos(), ctx.getLevel().getBlockState(ctx.getClickedPos()), true);
						var sp = SpecialPlacement.REGISTRY.get(state.getBlock());
						if(sp != null) {
							var terr = list.getAreaAt(ctx.getClickedPos());
							if(terr.isPresent())
								return sp.onPlacement(ctx.getPlayer(), terr.get(), ctx.getClickedPos()) ? InteractionResult.PASS : InteractionResult.FAIL;
						}
						return InteractionResult.PASS;
					} else
						return InteractionResult.FAIL;
				} else
					return InteractionResult.FAIL;
			}
		}
		return InteractionResult.PASS;
	}

	public static void onEnter(ServerPlayer player, FactionGuild base) {
		player.displayClientMessage(Component.translatable("message.green_resurgence.guild.zone.enter", base.getName()), true);
		if(base.needSurvival(new FactionMember(player))) {
			if(player.gameMode.getGameModeForPlayer().equals(GameType.ADVENTURE))
				player.setGameMode(GameType.SURVIVAL);
			Channels.MAIN.serverHandle(player).send(CurrentZonePacket.from(base, player));
		}
		CurrentZonePacket.sendCreativeDebugZone(player);
	}

	public static boolean shouldOverlayBlock(Level world, BlockPos pos, BlockState state) {
		return canBreak(world, pos, state);
	}

	public static void onLeave(ServerPlayer player, FactionGuild base) {
		player.displayClientMessage(Component.translatable("message.green_resurgence.guild.zone.leave", base.getName()), true);
		if(player.gameMode.getGameModeForPlayer().equals(GameType.SURVIVAL))
			player.setGameMode(GameType.ADVENTURE);
	}

	public static InteractionResult destroyBlock(Player player, Level w, InteractionHand hand, BlockPos pos, Direction dir) {
		if(player instanceof ServerPlayer pl) {
			if(pl.gameMode.getGameModeForPlayer().equals(GameType.SURVIVAL)) {

				FactionList list = w.getComponent(Components.BASE_LIST);
				if(list.isAllowedAt(pos, new FactionMember(pl), Perms.BREAK)) {
					var st = w.getBlockState(pos);
					if(canBreak(w, pos, st)) {
						var g = ChunkSnapshot.getSnapshotFor(w, pos);
						g.putBlockIfAbsent(pos, st, true);
						var sp = SpecialPlacement.REGISTRY.get(st.getBlock());
						if(sp != null) {
							var terr = list.getAreaAt(pos);
							if(terr.isPresent())
								return sp.onBreak(player, terr.get(), pos) ? InteractionResult.PASS : InteractionResult.FAIL;
						}
						return InteractionResult.PASS;
					}
				}
				return InteractionResult.FAIL;
			}
		} else if(w.isClientSide && !player.isCreative()) {
			if(CurrentZonePacket.currentZone != null)
				for(FactionZone box : CurrentZonePacket.currentZone.zones) {
					if(box.getBounds().isInside(pos) && canBreak(w, pos, w.getBlockState(pos)))
						return InteractionResult.PASS;
				}
			return InteractionResult.FAIL;
		}
		return InteractionResult.PASS;
	}

	public static boolean canUseItemAt(Player player, BlockPos pos, InteractionHand hand) {
		var st = player.getItemInHand(hand);
		return allowedListSynced.canUseItem(player.level(), pos, st) || allowedListRecipe.canUseItem(player.level(), pos, st);
	}

	public static boolean canUseItem(Player player, InteractionHand hand) {
		return canUseItemAt(player, player.blockPosition(), hand);
	}
}
