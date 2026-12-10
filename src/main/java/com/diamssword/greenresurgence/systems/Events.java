package com.diamssword.greenresurgence.systems;

import com.diamssword.greenresurgence.entities.BackpackEntity;
import com.diamssword.greenresurgence.events.PlayerJumpEvent;
import com.diamssword.greenresurgence.events.PlayerTickEvent;
import com.diamssword.greenresurgence.items.helpers.AbstractBackpackItem;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.CurrentZonePacket;
import com.diamssword.greenresurgence.network.DictionaryPackets;
import com.diamssword.greenresurgence.network.EnvironmentPacket;
import com.diamssword.greenresurgence.systems.armor.ArmorLoader;
import com.diamssword.greenresurgence.systems.character.PlayerEvents;
import com.diamssword.greenresurgence.systems.crafting.Recipes;
import com.diamssword.greenresurgence.systems.environment.EnvironementAreas;
import com.diamssword.greenresurgence.systems.faction.BaseInteractions;
import com.diamssword.greenresurgence.systems.lootables.LootableLogic;
import com.diamssword.greenresurgence.systems.lootables.Lootables;
import com.diamssword.greenresurgence.systems.lootables.LootedSystem;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.entity.EntityTypeTest;
import java.util.ArrayList;
import java.util.List;

public class Events {
	public static void init() {
		List<Player> scheluded = new ArrayList<>();
		ServerPlayConnectionEvents.JOIN.register((h, s, serv) -> {
			scheluded.add(h.player);
		});
		ServerPlayConnectionEvents.DISCONNECT.register((h, s) -> {
			EnvironementAreas.onPlayerDisconnect(h.player);
		});

		ServerTickEvents.END_SERVER_TICK.register(Lootables.loader::worldTick);
		ServerTickEvents.END_SERVER_TICK.register(Recipes.loader::worldTick);
		ServerTickEvents.END_SERVER_TICK.register(ArmorLoader.loader::worldTick);
		ServerTickEvents.START_WORLD_TICK.register(w -> {
			w.getEntities(EntityTypeTest.forClass(ItemEntity.class), i -> i.getItem().getItem() instanceof AbstractBackpackItem).forEach(v -> {

				if(!((AbstractBackpackItem) v.getItem().getItem()).isInventoryEmpty(v.getItem())) {
					w.addFreshEntity(new BackpackEntity(w, v.getX(), v.getY(), v.getZ(), v.getItem()));
					v.discard();
				}
			});
		});
		ServerTickEvents.END_SERVER_TICK.register((s) -> {
			if(s.overworld().getGameTime() % 80 == 0) {
				var ls = new ArrayList<>(scheluded);

				ls.forEach(l1 -> {//on laisse le temps a MC d'envoyer les tags et autres données avant
					Channels.sendToNonHost(l1, new DictionaryPackets.LootableList(Lootables.loader), new DictionaryPackets.RecipeList(Recipes.loader), new DictionaryPackets.ArmorList(ArmorLoader.loader));
					Channels.MAIN.serverHandle(l1).send(BaseInteractions.allowedListSynced.toPacket());
					CurrentZonePacket.sendCreativeDebugZone(l1);
					EnvironmentPacket.sendListFor(l1, l1.level());
					var g = l1.level().getComponent(Components.BASE_LIST).getForPlayer(l1.getUUID(), false);
					g.ifPresent(factionGuild -> Channels.MAIN.serverHandle(l1).send(new CurrentZonePacket.MyGuild(factionGuild.getId(), factionGuild.getName())));
					l1.refreshDimensions();
				});
				scheluded.clear();
			}


		});
		ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((p, from, to) -> {
			EnvironmentPacket.sendListFor(p, to);
		});
		ServerTickEvents.START_SERVER_TICK.register((s) -> {
			s.getPlayerList().getPlayers().forEach(pl -> {
				PlayerTickEvent.onTick.invoker().onTick(pl, false);
			});
		});
		ServerTickEvents.END_SERVER_TICK.register((s) -> {
			s.getPlayerList().getPlayers().forEach(pl -> {
				PlayerTickEvent.onTick.invoker().onTick(pl, true);
			});
		});
		UseBlockCallback.EVENT.register(LootableLogic::onRightClick);
		LootedSystem.init();
		PlayerEvents.init();
		PlayerJumpEvent.onJump.register((p) -> {
			p.getComponent(Components.PLAYER_DATA).healthManager.consumeEnergy(10f);
		});
	}
}
