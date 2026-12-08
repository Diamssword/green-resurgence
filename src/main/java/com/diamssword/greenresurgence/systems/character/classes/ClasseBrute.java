package com.diamssword.greenresurgence.systems.character.classes;

import com.diamssword.characters.api.ComponentManager;
import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.PosesPackets;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.attributs.Attributes;
import com.diamssword.greenresurgence.systems.character.PosesManager;
import com.google.gson.JsonObject;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

public class ClasseBrute extends com.diamssword.characters.api.stats.StatsRole {

	public ClasseBrute(String id, JsonObject data) {
		super(id, data);
	}


	@Override
	public void init() {
		create(2, (t) -> {
			t.addModifier(Attributes.PLAYER_KNOCKBACK, Attributes.modifier(Attributes.PLAYER_KNOCKBACK, 0.2f, AttributeModifier.Operation.ADDITION, "a24691b4-f566-47b3-9b5f-87f2a75e7d26"));
			t.addModifier(Attributes.ALCOOL_RESISTANCE, Attributes.modifier(Attributes.ALCOOL_RESISTANCE, 0.1f, AttributeModifier.Operation.ADDITION, "4b30e26f-7419-4804-8ebd-2774b8c05d16"));
		});
		create(4, (t) -> {
			t.addModifier(Attributes.PLAYER_KNOCKBACK, Attributes.modifier(Attributes.PLAYER_KNOCKBACK, 0.4f, AttributeModifier.Operation.ADDITION, "dac758b2-6ebc-4130-b3ba-bce338847fc3"));
		});
		//150% base health at level 100
		addGlobalModifier(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, (l) -> Attributes.modifier(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, l * 0.005f, AttributeModifier.Operation.MULTIPLY_BASE, "d74f136e-f21d-4655-87a6-356214a8695c"));
		addGlobalModifier(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, (l) -> Attributes.modifier(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, l * 0.005f, AttributeModifier.Operation.MULTIPLY_TOTAL, "647fadf7-a149-4f30-9a31-21f4f9b04379"));
		addGlobalModifier(Attributes.CRAFT_SPEED, (l) -> Attributes.modifier(Attributes.CRAFT_SPEED, l * 0.01f, AttributeModifier.Operation.ADDITION, "ece84c00-7a87-4d63-bb82-2e4af747904a"));
		eventsRegister();
	}

	@Override
	public void onLevelChange(Player pl, int level) {
		super.onLevelChange(pl, level);
	}

	private void eventsRegister() {
		UseBlockCallback.EVENT.register((p, w, h, r) -> {
			if(p.isVehicle()) {
				p.getFirstPassenger().removeVehicle();
				return InteractionResult.SUCCESS;
			} else if(!w.isClientSide) {
				var d = p.getComponent(Components.PLAYER_DATA);
				if(d.isCarryingEntity())
					d.placeCarriedEntity();
			}
			return InteractionResult.PASS;
		});
		ServerLivingEntityEvents.AFTER_DEATH.register((e, i) -> {
			if(e instanceof ServerPlayer player) {
				player.getComponent(Components.PLAYER_DATA).placeCarriedEntity();
			}

		});
		UseEntityCallback.EVENT.register((pl, world, hand, ent, hit) -> {

			if(!world.isClientSide && pl.isShiftKeyDown()) {
				var st = ComponentManager.getPlayerDatas(pl).getStats().getPalier(id);
				if(st >= 1) {
					if(ent instanceof Player pl1) {
						pl1.startRiding(pl, true);
						Channels.MAIN.serverHandle(pl).send(new PosesPackets.LiftOtherPlayer(pl1.getUUID(), false));
						Channels.MAIN.serverHandle(pl1).send(new PosesPackets.LiftOtherPlayer(pl.getUUID(), true));
						pl1.getComponent(Components.PLAYER_DATA).addCustomPose(PosesManager.CARRIED);
						return InteractionResult.SUCCESS;
					} else if(ent.getBbWidth() < 1f && ent instanceof LivingEntity li) {
						if(li.getMobType() == MobType.UNDEFINED || li.getMobType() == MobType.WATER) {
							var c = pl.getComponent(Components.PLAYER_DATA);
							c.setCarriedEntity(ent);
							c.addCustomPose(PosesManager.CARRYINGENTITY);
							return InteractionResult.SUCCESS;
						}
					}
				}
			}
			return InteractionResult.PASS;
		});
	}
}
