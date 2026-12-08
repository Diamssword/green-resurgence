package com.diamssword.greenresurgence.entities;

import com.diamssword.greenresurgence.MEntities;
import com.google.common.collect.Maps;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.List;
import java.util.Map;

public class FlamePuddleEntity extends AreaEffectCloud {
	private final Map<Entity, Integer> affectedEntities = Maps.<Entity, Integer>newHashMap();

	public FlamePuddleEntity(EntityType<? extends AreaEffectCloud> entityType, Level world) {
		super(entityType, world);
	}

	public FlamePuddleEntity(Level world, double x, double y, double z) {
		this(MEntities.FLAME_PUDDLE, world);
		this.setPos(x, y, z);
		this.setParticle(ParticleTypes.SMALL_FLAME);
		this.setRadius(0.8f);
		this.setRadiusPerTick(0.005f);
		this.setDuration(200);
		this.verticalCollisionBelow = true;
		this.noPhysics = false;
	}

	@Override
	public void tick() {
		super.tick();
		if(!level().isClientSide) {
			if(!isNoGravity()) {
				move(MoverType.SELF, new Vec3(0, -0.3f, 0));
			}
			if(this.tickCount >= this.getWaitTime() + (this.getDuration() / 2) && getRadiusPerTick() > 0)
				this.setRadiusPerTick(-getRadiusPerTick());
			if(this.tickCount % 5 == 0) {
				this.affectedEntities.entrySet().removeIf(entry -> this.tickCount >= (Integer) entry.getValue());

				List<LivingEntity> list2 = this.level().getEntitiesOfClass(LivingEntity.class, this.getBoundingBox());
				if(!list2.isEmpty()) {
					for(LivingEntity livingEntity : list2) {
						if(!this.affectedEntities.containsKey(livingEntity) && livingEntity.isAffectedByPotions()) {
							double q = livingEntity.getX() - this.getX();
							double r = livingEntity.getZ() - this.getZ();
							double s = q * q + r * r;
							var f = getRadius();
							if(s <= f * f) {
								this.affectedEntities.put(livingEntity, this.tickCount + 20);

								livingEntity.setSecondsOnFire(2);
								if(this.getRadiusOnUse() != 0.0F) {
									f += this.getRadiusOnUse();
									if(f < 0.5F) {
										this.discard();
										return;
									}

									this.setRadius(f);
								}

								if(this.getDurationOnUse() != 0) {
									this.setDuration(this.getDuration() + this.getDurationOnUse());
									if(this.getDuration() <= 0) {
										this.discard();
										return;
									}
								}
							}
						}
					}
				}
			}
		}
	}
}
