package com.diamssword.greenresurgence.systems.character;

import com.diamssword.characters.api.ComponentManager;
import java.util.Random;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;

public class ContaminationEffects {
	private int effectCooldown = 200;
	private final Random rand = new Random();
	private final HealthManager manager;

	public ContaminationEffects(HealthManager parent) {
		this.manager = parent;
	}

	public void tick() {
		if(((ServerPlayer) manager.player).gameMode.getGameModeForPlayer().isSurvival()) {
			double perc = manager.getContaminationAmount() / manager.getMaxContaminationAmount();
			if(perc > 0.2) {
				if(effectCooldown <= 0) {
					triggerEffect(manager.player, (float) perc);
					effectCooldown = 1000 + rand.nextInt((int) (Math.max(1, (1f - perc) * 3000f)));
				} else
					effectCooldown--;
			}
		}
	}

	public void triggerEffect(Player player, float percent) {
		var r1 = rand.nextFloat();
		if(percent > 0.2 && percent < 0.4 && ComponentManager.getPlayerDatas(player).getStats().getLevel("fermier") < 20) {
			if(r1 < 0.8)
				player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 10 + rand.nextInt(80), 0));
			else
				player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200 + rand.nextInt(300), 0));
		} else if(percent >= 0.4 && percent < 0.7) {
			if(r1 < 0.8)
				player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 10 + rand.nextInt(80), 0));
			else
				player.addEffect(new MobEffectInstance(MobEffects.POISON, 50 + rand.nextInt(200), rand.nextInt(3)));
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200 + rand.nextInt(500), rand.nextInt(2)));
			if(r1 <= 0.25)
				player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 10 + rand.nextInt(100), rand.nextInt(5)));
		} else if(percent >= 0.8) {
			player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 100 + rand.nextInt(300), 1));
			if(r1 > 0.5)
				player.addEffect(new MobEffectInstance(MobEffects.POISON, 50 + rand.nextInt(200), rand.nextInt(3)));
			else
				player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 10 + rand.nextInt(100), rand.nextInt(5)));
			player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200 + rand.nextInt(500), rand.nextInt(2)));

		}
		if(percent > 0.95) {
			if(r1 < 0.2)
				player.addEffect(new MobEffectInstance(MobEffects.POISON, 50 + rand.nextInt(200), rand.nextInt(3)));
			else
				player.addEffect(new MobEffectInstance(MobEffects.WITHER, (int) ((percent * 600f) + rand.nextInt(1000)), (int) (percent * rand.nextInt(5))));
		}
	}
}
