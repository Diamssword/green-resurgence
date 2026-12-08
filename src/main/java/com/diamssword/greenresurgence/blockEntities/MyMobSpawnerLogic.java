package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.MItems;
import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.world.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.SpawnData;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.Optional;

public abstract class MyMobSpawnerLogic {
	private static final Logger LOGGER = LogUtils.getLogger();
	private SimpleWeightedRandomList<SpawnData> spawnPotentials = SimpleWeightedRandomList.<SpawnData>empty();
	private int cooldown = 10000;
	private long lastSpawn = -1;
	private int spawnCount = 4;
	private int maxNearbyEntities = 6;
	private int nearbyEntitiesRadius = 16;
	private int requiredPlayerRange = 16;
	private int spawnRange = 4;
	private int spawnHeight = 1;
	private boolean floorCheck = true;

	public void setEntityId(EntityType<?> type, @Nullable Level world, RandomSource random, BlockPos pos) {
		this.getSpawnEntry(world, random, pos).getEntityToSpawn().putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
	}

	public int getCooldown() {
		return cooldown;
	}

	public void setCooldown(int cooldown) {
		this.cooldown = cooldown;
	}

	public long getLastSpawn() {
		return lastSpawn;
	}

	public void setLastSpawn(long lastSpawn) {
		this.lastSpawn = lastSpawn;
	}

	public int getSpawnCount() {
		return spawnCount;
	}

	public void setSpawnCount(int spawnCount) {
		this.spawnCount = spawnCount;
	}

	public int getSpawnRange() {
		return spawnRange;
	}

	public void setSpawnRange(int spawnRange) {
		this.spawnRange = spawnRange;
	}

	public int getSpawnHeight() {
		return spawnHeight;
	}

	public void setSpawnHeight(int height) {
		this.spawnHeight = height;
	}

	public int getRequiredPlayerRange() {
		return requiredPlayerRange;
	}

	public void setRequiredPlayerRange(int requiredPlayerRange) {
		this.requiredPlayerRange = requiredPlayerRange;
	}

	public int getMaxNearbyEntities() {
		return maxNearbyEntities;
	}

	public void setMaxNearbyEntities(int maxNearbyEntities) {
		this.maxNearbyEntities = maxNearbyEntities;
	}

	public int getNearbyEntitiesRadius() {
		return nearbyEntitiesRadius;
	}

	public void setNearbyEntitiesRadius(int nearbyEntitiesRadius) {
		this.nearbyEntitiesRadius = nearbyEntitiesRadius;
	}

	public boolean isFloorCheck() {
		return floorCheck;
	}

	public void setFloorCheck(boolean floorCheck) {
		this.floorCheck = floorCheck;
	}

	private boolean isPlayerInRange(Level world, BlockPos pos) {
		return world.hasNearbyAlivePlayer(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, this.requiredPlayerRange);
	}

	public void setEntries(SimpleWeightedRandomList<SpawnData> mobs) {
		this.spawnPotentials = mobs;
	}

	private boolean closeToGround(Level w, BlockPos pos) {

		if(w.isEmptyBlock(pos)) {
			return !w.isEmptyBlock(pos.below(2)) || !w.isEmptyBlock(pos.below(1));
		} else return !w.getFluidState(pos).isEmpty();
	}

	public int findGround(double x, double y, double z, Level world) {
		var bp = BlockPos.containing(x, y, z);
		if(closeToGround(world, bp))
			return 0;
		for(var i = 1; i < 10; i += 2) {
			if(closeToGround(world, bp.above(i))) {
				return i;
			} else if(closeToGround(world, bp.below(i))) {
				return -i;
			}
		}
		return -100;
	}

	public void serverTick(ServerLevel world, BlockPos pos) {
		if(this.isPlayerInRange(world, pos)) {
			if(this.lastSpawn == -1) {
				this.updateSpawns(world, pos);
			}
			if(this.lastSpawn + this.cooldown < System.currentTimeMillis()) {
				boolean bl = false;
				RandomSource random = world.getRandom();
				int spawned = 0;
				for(int i = 0; i < this.spawnCount * 10; i++) {
					SpawnData mobSpawnerEntry = this.getSpawnEntry(world, random, pos);
					CompoundTag nbtCompound = mobSpawnerEntry.getEntityToSpawn();
					Optional<EntityType<?>> optional = EntityType.by(nbtCompound);

					if(optional.isEmpty()) {
						this.updateSpawns(world, pos);
						return;
					}
					ListTag nbtList = nbtCompound.getList("Pos", Tag.TAG_DOUBLE);
					int j = nbtList.size();
					double d = j >= 1 ? nbtList.getDouble(0) : pos.getX() + ((random.nextDouble() - random.nextDouble()) * this.spawnRange) + 0.5;
					double e1 = j >= 2 ? nbtList.getDouble(1) : pos.getY() + ((random.nextDouble() - random.nextDouble()) * this.spawnHeight) + 0.5;
					double f = j >= 3 ? nbtList.getDouble(2) : pos.getZ() + ((random.nextDouble() - random.nextDouble()) * this.spawnRange) + 0.5;
					double e;
					if(this.floorCheck) {
						double e2 = findGround(d, e1, f, world);

						if(e2 == -100)
							continue;
						e = e1 + e2;
					} else {e = e1;}
					if(world.noCollision(((EntityType<?>) optional.get()).getAABB(d, e, f))) {
						BlockPos blockPos = BlockPos.containing(d, e, f);
						if(mobSpawnerEntry.getCustomSpawnRules().isPresent()) {
							if(!((EntityType<?>) optional.get()).getCategory().isFriendly() && world.getDifficulty() == Difficulty.PEACEFUL) {

								continue;
							}
							SpawnData.CustomSpawnRules customSpawnRules = (SpawnData.CustomSpawnRules) mobSpawnerEntry.getCustomSpawnRules().get();
							if(!customSpawnRules.blockLightLimit().isValueInRange(world.getBrightness(LightLayer.BLOCK, blockPos))
									|| !customSpawnRules.skyLightLimit().isValueInRange(world.getBrightness(LightLayer.SKY, blockPos))) {
								continue;
							}
						}/* else if(!SpawnRestriction.canSpawn((EntityType) optional.get(), world, SpawnReason.SPAWNER, blockPos, world.getRandom())) {
							//NO RESTRICTIONS! MWUAHAHAH
									continue;
						}*/

						Entity entity = EntityType.loadEntityRecursive(nbtCompound, world, entityx -> {
							entityx.moveTo(d, e, f, entityx.getYRot(), entityx.getXRot());
							return entityx;
						});
						if(nbtCompound.contains("EntityTag") && nbtCompound.getCompound("EntityTag").getBoolean("customEgg")) {
							MItems.CUSTOM_SPAWN_EGG.setEntityCustomData(entity, nbtCompound.getCompound("EntityTag"));
						}
						if(entity == null) {
							this.updateSpawns(world, pos);
							return;
						}

						int k = world.getEntitiesOfClass(entity.getClass(), new AABB(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1).inflate(this.nearbyEntitiesRadius, this.nearbyEntitiesRadius, this.nearbyEntitiesRadius)).size();
						if(k >= this.maxNearbyEntities) {
							continue;
						}
						entity.moveTo(entity.getX(), entity.getY(), entity.getZ(), random.nextFloat() * 360.0F, 0.0F);
						if(entity instanceof Mob mobEntity) {
							/*if(mobSpawnerEntry.getCustomSpawnRules().isEmpty() && !mobEntity.canSpawn(world, SpawnReason.SPAWNER) || !mobEntity.canSpawn(world)) {

								continue;
							}*/

							if(mobSpawnerEntry.getEntityToSpawn().size() == 1 && mobSpawnerEntry.getEntityToSpawn().contains("id", Tag.TAG_STRING)) {
								((Mob) entity).finalizeSpawn(world, world.getCurrentDifficultyAt(entity.blockPosition()), MobSpawnType.SPAWNER, null, null);
							}
						}

						if(!world.tryAddFreshEntityWithPassengers(entity)) {
							continue;
						}

						world.levelEvent(LevelEvent.PARTICLES_MOBBLOCK_SPAWN, pos, 0);
						world.gameEvent(entity, GameEvent.ENTITY_PLACE, blockPos);
						if(entity instanceof Mob) {
							((Mob) entity).spawnAnim();
						}
						spawned++;
						if(spawned >= this.spawnCount) {
							this.updateSpawns(world, pos);
							return;
						}
						bl = true;
					}
				}

				if(bl) {
					this.updateSpawns(world, pos);
				}
			}
		}
	}

	private void updateSpawns(Level world, BlockPos pos) {
		this.lastSpawn = System.currentTimeMillis();
		this.sendStatus(world, pos, 1);
	}

	public void readNbt(@Nullable Level world, BlockPos pos, CompoundTag nbt) {
		this.lastSpawn = nbt.getLong("LastSpawn");
		if(nbt.contains("Cooldown", Tag.TAG_ANY_NUMERIC)) {
			this.cooldown = nbt.getInt("Cooldown");
			this.spawnCount = nbt.getInt("SpawnCount");
		}

		if(nbt.contains("MaxNearbyEntities", Tag.TAG_ANY_NUMERIC)) {
			this.maxNearbyEntities = nbt.getInt("MaxNearbyEntities");
			this.requiredPlayerRange = nbt.getInt("RequiredPlayerRange");
		}
		if(nbt.contains("NearbyEntitiesRadius", Tag.TAG_ANY_NUMERIC)) {
			this.nearbyEntitiesRadius = nbt.getInt("NearbyEntitiesRadius");
		}
		if(nbt.contains("SpawnRange", Tag.TAG_ANY_NUMERIC)) {
			this.spawnRange = nbt.getInt("SpawnRange");
		}
		if(nbt.contains("SpawnHeight", Tag.TAG_ANY_NUMERIC)) {
			this.spawnHeight = nbt.getInt("SpawnHeight");
		}
		this.floorCheck = nbt.getBoolean("FloorCheck");
	}

	public CompoundTag writeNbt(CompoundTag nbt) {
		nbt.putInt("Cooldown", this.cooldown);
		nbt.putLong("lastSpawn", this.lastSpawn);
		nbt.putInt("SpawnCount", this.spawnCount);
		nbt.putInt("MaxNearbyEntities", this.maxNearbyEntities);
		nbt.putInt("RequiredPlayerRange", this.requiredPlayerRange);
		nbt.putInt("SpawnRange", this.spawnRange);
		nbt.putInt("SpawnHeight", this.spawnHeight);
		nbt.putInt("NearbyEntitiesRadius", this.nearbyEntitiesRadius);
		nbt.putBoolean("FloorCheck", this.floorCheck);

		//nbt.put("SpawnPotentials", (NbtElement) MobSpawnerEntry.DATA_POOL_CODEC.encodeStart(NbtOps.INSTANCE, this.spawnPotentials).result().orElseThrow());
		return nbt;
	}


	public boolean handleStatus(Level world, int status) {
		if(status == 1) {
			if(world.isClientSide) {
				//	this.spawnDelay = this.minSpawnDelay;
			}

			return true;
		} else {
			return false;
		}
	}

	private SpawnData getSpawnEntry(@Nullable Level world, RandomSource random, BlockPos pos) {
		return this.spawnPotentials.getRandom(random).map(WeightedEntry.Wrapper::getData).orElseGet(SpawnData::new);
	}

	public abstract void sendStatus(Level world, BlockPos pos, int status);

}
