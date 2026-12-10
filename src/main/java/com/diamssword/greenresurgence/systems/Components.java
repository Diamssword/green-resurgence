package com.diamssword.greenresurgence.systems;

import com.diamssword.greenresurgence.systems.character.PlayerData;
import com.diamssword.greenresurgence.systems.character.PlayerInventoryData;
import com.diamssword.greenresurgence.systems.environment.EnvironementAreas;
import com.diamssword.greenresurgence.systems.faction.perimeter.FactionList;
import com.diamssword.greenresurgence.systems.faction.worldSnapshot.ChunkSnapshot;
import com.diamssword.greenresurgence.systems.lootables.LootedChunkData;
import dev.onyxstudios.cca.api.v3.chunk.ChunkComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.chunk.ChunkComponentInitializer;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistryV3;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import dev.onyxstudios.cca.api.v3.entity.RespawnCopyStrategy;
import dev.onyxstudios.cca.api.v3.world.WorldComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.world.WorldComponentInitializer;
import net.minecraft.resources.ResourceLocation;

public class Components implements EntityComponentInitializer, WorldComponentInitializer, ChunkComponentInitializer {
	public static final ComponentKey<FactionList> BASE_LIST = ComponentRegistryV3.INSTANCE.getOrCreate(new ResourceLocation("green_resurgence:base_list"), FactionList.class);
	public static final ComponentKey<EnvironementAreas> ENVIRONMENT_AREAS = ComponentRegistryV3.INSTANCE.getOrCreate(new ResourceLocation("green_resurgence:environment_areas"), EnvironementAreas.class);
	public static final ComponentKey<PlayerData> PLAYER_DATA = ComponentRegistryV3.INSTANCE.getOrCreate(new ResourceLocation("green_resurgence:player_data"), PlayerData.class);
	public static final ComponentKey<PlayerInventoryData> PLAYER_INVENTORY = ComponentRegistryV3.INSTANCE.getOrCreate(new ResourceLocation("green_resurgence:player_inventory"), PlayerInventoryData.class);
	public static final ComponentKey<ChunkSnapshot> CHUNK_SNAPSHOT = ComponentRegistryV3.INSTANCE.getOrCreate(new ResourceLocation("green_resurgence:chunk_snapshot"), ChunkSnapshot.class);
	public static final ComponentKey<LootedChunkData> LOOTED_CHUNK = ComponentRegistryV3.INSTANCE.getOrCreate(new ResourceLocation("green_resurgence:looted_chunk"), LootedChunkData.class);

	@Override
	public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
		registry.registerForPlayers(PLAYER_DATA, PlayerData::new, RespawnCopyStrategy.ALWAYS_COPY);
		registry.registerForPlayers(PLAYER_INVENTORY, PlayerInventoryData::new, RespawnCopyStrategy.ALWAYS_COPY);

	}

	@Override
	public void registerWorldComponentFactories(WorldComponentFactoryRegistry registry) {
		registry.register(BASE_LIST, FactionList::new);
		registry.register(ENVIRONMENT_AREAS, EnvironementAreas::new);
	}

	@Override
	public void registerChunkComponentFactories(ChunkComponentFactoryRegistry registry) {
		registry.register(CHUNK_SNAPSHOT, ChunkSnapshot::new);
		registry.register(LOOTED_CHUNK, LootedChunkData::new);
	}
}
