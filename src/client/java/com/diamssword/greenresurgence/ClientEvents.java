package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.blockEntities.ConnectorBlockEntity;
import com.diamssword.greenresurgence.blockEntities.LootedBlockEntity;
import com.diamssword.greenresurgence.compat.DiegesisState;
import com.diamssword.greenresurgence.entities.NPCEntity;
import com.diamssword.greenresurgence.event.AttackBlockCallback;
import com.diamssword.greenresurgence.events.PlaceBlockCallback;
import com.diamssword.greenresurgence.gui.components.panels.HoloPanels;
import com.diamssword.greenresurgence.gui.playerContainers.survivalInventory.PlayerInventoryGui;
import com.diamssword.greenresurgence.network.AdventureInteract;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.CurrentZonePacket;
import com.diamssword.greenresurgence.network.GuiPackets;
import com.diamssword.greenresurgence.particles.FogRenderer;
import com.diamssword.greenresurgence.render.AdventureBlockHighlight;
import com.diamssword.greenresurgence.render.BoxRenderers;
import com.diamssword.greenresurgence.render.WireRenderer;
import com.diamssword.greenresurgence.render.entities.NPCEntityRenderer;
import com.diamssword.greenresurgence.render.images.TextureCache;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.BaseInteractions;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionZone;
import com.diamssword.greenresurgence.systems.lootables.IAdvancedLootableBlock;
import com.diamssword.greenresurgence.systems.lootables.LootableLogic;
import com.diamssword.greenresurgence.systems.lootables.Lootables;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import static com.diamssword.greenresurgence.render.BoxRenderers.*;

public class ClientEvents {
	static PlayerInfo playerListEntry;
	static long cooldown = 0;

	public static void initialize() {

		ClientPlayConnectionEvents.INIT.register((a, b) -> GreenResurgence.onPostInit());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			TextureCache.instance().clear();
			DiegesisState.setInStation(false);
		});
		ClientPlayConnectionEvents.JOIN.register((a, b, c) -> {
			if(c.level != null) {
				NPCEntityRenderer rend = (NPCEntityRenderer) c.getEntityRenderDispatcher().getRenderer(new NPCEntity(MEntities.NPC, c.level));
				rend.initClothLayers();

			}
			if(c.player != null)
				HoloPanels.inventory = Components.PLAYER_INVENTORY.get(c.player);
		});
		ClientTickEvents.START_CLIENT_TICK.register(mc -> {

			if(mc.player != null && !mc.player.isCreative() && !mc.player.isSpectator() && !(mc.screen instanceof PlayerInventoryGui) && mc.options.keyInventory.consumeClick()) {
				Channels.MAIN.clientHandle().send(new GuiPackets.KeyPress(GuiPackets.KEY.PInventory));

			}
		});
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			Keybinds.tick();


		});
		ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((te, w) -> {
			if(te instanceof ConnectorBlockEntity) {
				((ConnectorBlockEntity) te).unloadClientCables();
			}
		});
		WorldRenderEvents.AFTER_ENTITIES.register((ctx) -> {
			MultiBufferSource.BufferSource consumers = Minecraft.getInstance().renderBuffers().bufferSource();
			drawStructureItemOverlay(ctx, consumers);
			drawBaseOverlays(ctx, consumers);
			drawEnvironmentOverlays(ctx, consumers);
			WireRenderer.render(ctx, consumers);
			consumers.endBatch();
		});

		AttackBlockCallback.EVENT.register(ClientEvents::attackBlock);
		WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register(ClientEvents::beforeBlockOutline);
		PlaceBlockCallback.EVENT.register(ClientEvents::placeBlock);
		ClientTickEvents.END_CLIENT_TICK.register(ClientEvents::vehicleControl);
		ClientTickEvents.END_WORLD_TICK.register(FogRenderer::updateFog);
		WorldRenderEvents.AFTER_TRANSLUCENT.register(FogRenderer::render);
	}

	private static boolean beforeBlockOutline(WorldRenderContext ctx, @Nullable HitResult hit) {
		if(hit != null && hit.getType() == HitResult.Type.BLOCK) {
			if(hit instanceof BlockHitResult hitB) {
				if(playerListEntry == null || ctx.world().getGameTime() % 20 == 0)
					playerListEntry = Minecraft.getInstance().getConnection().getPlayerInfo(Minecraft.getInstance().player.getUUID());
				if(playerListEntry != null && playerListEntry.getGameMode() == GameType.SURVIVAL) {
					BlockState state = ctx.world().getBlockState((hitB).getBlockPos());
					if(CurrentZonePacket.currentZone != null) {
						for(FactionZone box : CurrentZonePacket.currentZone.zones) {
							if(box.getBounds().isInside(hitB.getBlockPos())) {
								return BaseInteractions.shouldOverlayBlock(Minecraft.getInstance().level, hitB.getBlockPos(), state);
							}
						}
					}
					return false;
				} else if(playerListEntry != null && playerListEntry.getGameMode() == GameType.ADVENTURE) {
					ItemStack st = Minecraft.getInstance().player.getMainHandItem();
					BlockState state = ctx.world().getBlockState((hitB).getBlockPos());
					if(state.getBlock() == MBlocks.LOOTED_BLOCK) {
						LootedBlockEntity ent = MBlocks.LOOTED_BLOCK.getBlockEntity((hitB).getBlockPos(), ctx.world());
						if(st != null) {
							var tool = LootableLogic.getGoodTool(st, ent.getDisplayBlock(), 2);
							if(tool != null) {
								var col = tool == Lootables.CONTAINER.location() ? 0.5f : 1;
								BoxRenderers.drawAdventureOutline((hitB).getBlockPos(), ctx, col, col, 1);
								return false;
							}
						}

					} else if(state.hasBlockEntity() && ctx.world().getBlockEntity(hitB.getBlockPos()) instanceof IAdvancedLootableBlock res) {
						if(res.canBeInteracted()) {
							BoxRenderers.drawAdventureOutline((hitB).getBlockPos(), ctx);
							return false;
						}
					} else if(AdventureBlockHighlight.blocks.containsKey(state.getBlock())) {
						if(AdventureBlockHighlight.blocks.get(state.getBlock()).shouldHighlight(state, ctx.world(), (hitB).getBlockPos())) {
							BoxRenderers.drawAdventureOutline((hitB).getBlockPos(), ctx);
							return false;
						}
					} else if(st != null) {
						var tool = LootableLogic.getGoodTool(st, state, 2);
						if(tool != null) {
							var col = tool == Lootables.CONTAINER.location() ? 0.5f : 1;
							BoxRenderers.drawAdventureOutline((hitB).getBlockPos(), ctx, col, col, 1);
							return false;
						}
					}
					return false;
				}

			}
		}
		return true;
	}

	private static InteractionResult attackBlock(BlockPos pos, Direction dir) {
		
		if(System.currentTimeMillis() < cooldown + 600) {
			return InteractionResult.FAIL;
		}
		if(playerListEntry != null && playerListEntry.getGameMode().isSurvival()) {
			Player player = Minecraft.getInstance().player;
			ItemStack st = player.getMainHandItem();
			BlockState state = player.level().getBlockState(pos);
			if(state.getBlock() == MBlocks.LOOTED_BLOCK) {
				LootedBlockEntity ent = MBlocks.LOOTED_BLOCK.getBlockEntity(pos, player.level());
				if(st != null && LootableLogic.isGoodTool(st, ent.getDisplayBlock(), 0)) {
					sendInteract(pos, player);
					return InteractionResult.SUCCESS;
				}
			} else if(state.hasBlockEntity() && player.level().getBlockEntity(pos) instanceof IAdvancedLootableBlock res) {
				if(res.canBeInteracted()) {
					sendInteract(pos, player);
					return InteractionResult.SUCCESS;
				}
			} else if(st != null && LootableLogic.isGoodTool(st, Minecraft.getInstance().level.getBlockState(pos), 0)) {
				sendInteract(pos, player);
				return InteractionResult.SUCCESS;
			}
		}
		return InteractionResult.PASS;
	}

	private static void vehicleControl(Minecraft client) {
		/*if(client.player != null) {
			var p = client.player;
			if(p.getControllingVehicle() instanceof TwoPassengerVehicle boatEntity) {
				boatEntity.setInputs(p.input.pressingLeft, p.input.pressingRight, p.input.pressingForward, p.input.pressingBack);
				((ClientPlayerAccessor) p).setRiding(p.isRiding() | (p.input.pressingLeft || p.input.pressingRight || p.input.pressingForward || p.input.pressingBack));
			}

		}
		 */
	}

	private static void sendInteract(BlockPos pos, Player pl) {
		cooldown = System.currentTimeMillis();
		Channels.MAIN.clientHandle().send(new AdventureInteract.BlockInteract(pos));
		if(pl.swingingArm != null)
			pl.swing(pl.swingingArm);
	}

	private static InteractionResult placeBlock(BlockPlaceContext ctx, BlockState state) {
		GameType mode = Minecraft.getInstance().getConnection().getPlayerInfo(ctx.getPlayer().getUUID()).getGameMode();
		if(mode.equals(GameType.SURVIVAL)) {
			if(CurrentZonePacket.currentZone != null) {
				for(FactionZone box : CurrentZonePacket.currentZone.zones) {
					if(box.getBounds().isInside(ctx.getClickedPos()) && BaseInteractions.canPlace(ctx.getLevel(), ctx.getClickedPos(), state))
						return InteractionResult.PASS;
				}
			}
			return InteractionResult.FAIL;
		}
		return InteractionResult.PASS;
	}

}
