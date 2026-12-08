package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.entities.*;
import com.diamssword.greenresurgence.entities.deployable.DeployableEntity;
import com.diamssword.greenresurgence.entities.deployable.DeployableSubEntity;
import com.diamssword.greenresurgence.entities.vehicles.BikeEntity;
import com.diamssword.greenresurgence.entities.vehicles.CaddieEntity;
import io.wispforest.owo.registration.reflect.EntityRegistryContainer;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityTypeBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class MEntities implements EntityRegistryContainer {
	public static final ResourceKey<DamageType> THROWN_WEAPON_DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, GreenResurgence.asRessource("thrown_weapon"));

	public static final EntityType<Entity> CHAIR = FabricEntityTypeBuilder.create(MobCategory.MISC, ChairEntity::new).dimensions(EntityDimensions.fixed(0.1f, 0.1f)).build();
	public static final EntityType<BackpackEntity> BACKPACK = FabricEntityTypeBuilder.create(MobCategory.MISC, (EntityType.EntityFactory<BackpackEntity>) BackpackEntity::new).dimensions(EntityDimensions.fixed(0.8f, 0.4f)).build();
	public static final EntityType<BikeEntity> BIKE = FabricEntityTypeBuilder.create(MobCategory.MISC, (EntityType.EntityFactory<BikeEntity>) BikeEntity::new).forceTrackedVelocityUpdates(true).fireImmune().dimensions(EntityDimensions.fixed(1f, 1.2f)).build();
	public static final EntityType<CaddieEntity> CADDIE = FabricEntityTypeBuilder.create(MobCategory.MISC, (EntityType.EntityFactory<CaddieEntity>) CaddieEntity::new).forceTrackedVelocityUpdates(true).fireImmune().dimensions(EntityDimensions.fixed(1f, 1.2f)).build();
	public static final EntityType<ThrownWeaponEntity> THROWN_WEAPON = FabricEntityTypeBuilder.create(MobCategory.MISC, (EntityType.EntityFactory<ThrownWeaponEntity>) ThrownWeaponEntity::new).fireImmune().dimensions(EntityDimensions.fixed(0.5f, 0.5f)).trackedUpdateRate(20).trackRangeChunks(4).build();
	public static final EntityType<FlamePuddleEntity> FLAME_PUDDLE = FabricEntityTypeBuilder.create(MobCategory.MISC, (EntityType.EntityFactory<FlamePuddleEntity>) FlamePuddleEntity::new).fireImmune().trackedUpdateRate(20).trackRangeChunks(2).build();
	public static final EntityType<Entity> DEPLOYABLE_SUB_BOX = FabricEntityTypeBuilder.create(MobCategory.MISC, DeployableSubEntity::new).disableSaving().build();
	public static final EntityType<DeployableEntity> DEPLOYABLE = FabricEntityTypeBuilder.create(MobCategory.MISC, (EntityType.EntityFactory<DeployableEntity>) DeployableEntity::new).build();
	public static final EntityType<NPCEntity> NPC = FabricEntityTypeBuilder.create(MobCategory.MISC, (EntityType.EntityFactory<NPCEntity>) NPCEntity::new).dimensions(EntityDimensions.fixed(0.8f, 1.8f)).build();

	public static void addAttributes() {
		FabricDefaultAttributeRegistry.register(BIKE, BikeEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(CADDIE, CaddieEntity.createAttributes());
		FabricDefaultAttributeRegistry.register(NPC, NPCEntity.createAttributes());
	}


}
