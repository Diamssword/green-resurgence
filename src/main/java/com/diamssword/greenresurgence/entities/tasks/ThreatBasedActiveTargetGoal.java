package com.diamssword.greenresurgence.entities.tasks;

import com.diamssword.greenresurgence.systems.attributs.Attributes;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

public class ThreatBasedActiveTargetGoal extends NearestAttackableTargetGoal<Player> {


	public ThreatBasedActiveTargetGoal(Mob mob, Class<Player> targetClass, boolean checkVisibility) {
		super(mob, targetClass, checkVisibility);
	}

	public ThreatBasedActiveTargetGoal(Mob mob, Class<Player> targetClass, boolean checkVisibility, Predicate<LivingEntity> targetPredicate) {
		super(mob, targetClass, checkVisibility, targetPredicate);
	}

	public ThreatBasedActiveTargetGoal(Mob mob, Class<Player> targetClass, boolean checkVisibility, boolean checkCanNavigate) {
		super(mob, targetClass, checkVisibility, checkCanNavigate);
	}

	public ThreatBasedActiveTargetGoal(Mob mob, Class<Player> targetClass, int reciprocalChance, boolean checkVisibility, boolean checkCanNavigate, @Nullable Predicate<LivingEntity> targetPredicate) {
		super(mob, targetClass, reciprocalChance, checkVisibility, checkCanNavigate, targetPredicate);
	}

	@Override
	public void tick() {
		super.tick();
	}

	@Override
	public boolean canContinueToUse() {
		return super.canContinueToUse();
	}

	@Override
	protected void findTarget() {
		var ls = this.mob.level().getNearbyPlayers(this.targetConditions, this.mob, this.getTargetSearchArea(this.getFollowDistance()));
		double d = -1.0;
		double score = 0f;
		Player livingEntity = null;
		for(Player pl : ls) {
			var tr = pl.getAttributeValue(Attributes.THREAT_MULTIPLIER);
			if(livingEntity == null || tr > score) {
				livingEntity = pl;
				score = tr;
			} else {
				double e = pl.distanceToSqr(this.mob);
				if(d == -1.0 || e < d) {
					d = e;
					livingEntity = pl;
					score = tr;
				}
			}
		}
		this.target = livingEntity;
	}
}