package com.diamssword.greenresurgence.systems.character;

import com.diamssword.greenresurgence.items.equipment.IOffHandAttack;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.character.customPoses.IPlayerCustomPose;
import dev.onyxstudios.cca.api.v3.component.ComponentV3;
import dev.onyxstudios.cca.api.v3.component.sync.AutoSyncedComponent;
import dev.onyxstudios.cca.api.v3.component.tick.ClientTickingComponent;
import dev.onyxstudios.cca.api.v3.component.tick.ServerTickingComponent;
import java.util.*;
import java.util.stream.Collectors;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;

public class PlayerData implements ComponentV3, ServerTickingComponent, ClientTickingComponent, AutoSyncedComponent {
	public static int SYNC_MODE_FULL = 0;
	public static int SYNC_MODE_HUD = 1;
	public static int SYNC_MODE_CLOTH = 2;
	private Pose forcedPose;
	private Map<String, IPlayerCustomPose> customPoses = new HashMap<>();
	public final Player player;
	private CompoundTag carriedEntity;
	public final HealthManager healthManager;
	public float lastCooldownProgress;
	public InteractionHand nextHandSwing = InteractionHand.OFF_HAND;

	public PlayerData(Player e) {
		this.player = e;
		this.healthManager = new HealthManager(e);
	}

	public boolean isForcedPose() {
		return forcedPose != null && forcedPose != Pose.STANDING;
	}

	public Pose getPose() {
		return forcedPose;
	}

	public void setForcedPose(Pose pose) {
		forcedPose = pose;
		player.setPose(pose);
		PlayerData.syncApparence(player);
	}

	public void placeCarriedEntity() {
		if(this.carriedEntity != null) {
			getCarriedEntity().ifPresent(et -> player.level().addFreshEntity(et));
			this.carriedEntity = null;
		}
	}

	public boolean isCarryingEntity() {
		return this.carriedEntity != null;
	}

	public Optional<Entity> getCarriedEntity() {
		if(this.carriedEntity != null) {
			return EntityType.create(this.carriedEntity, player.level()).map(e -> {
				e.absMoveTo(player.getX(), player.getY(), player.getZ());
				return e;
			});
		}
		return Optional.empty();
	}

	public void setCarriedEntity(Entity e) {

		placeCarriedEntity();
		var tag = new CompoundTag();
		e.saveAsPassenger(tag);
		this.carriedEntity = tag;
		e.remove(Entity.RemovalReason.DISCARDED);
		PlayerData.syncApparence(player);
	}

	public Collection<IPlayerCustomPose> getCustomPoses() {
		return customPoses.values();
	}

	public Map<String, IPlayerCustomPose> getCustomPosesMap() {
		return customPoses;
	}

	public boolean removeCustomPose(String id) {
		var c = customPoses.remove(id) != null;
		player.refreshDimensions();
		PlayerData.syncApparence(player);
		return c;
	}

	public boolean addCustomPose(String id, boolean resetIfPresent) {
		if(resetIfPresent)
			customPoses.remove(id);
		return addCustomPose(id);
	}

	public boolean addCustomPose(String id) {

		if(!customPoses.containsKey(id)) {

			var n = PosesManager.createPose(id, player);
			if(n != null) {
				List<String> toRemove = new ArrayList<>();
				for(Map.Entry<String, IPlayerCustomPose> pair : customPoses.entrySet()) {
					if(!pair.getValue().canStillPlayWith(n)) {

						if(pair.getValue().priority() <= n.priority()) {
							toRemove.add(pair.getKey());
						} else {
							return false;
						}
					}
				}
				toRemove.forEach(r -> {
					customPoses.remove(r);
				});
				customPoses.put(id, n);

				customPoses = customPoses.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.comparingInt(IPlayerCustomPose::priority))).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
				player.refreshDimensions();
				PlayerData.syncApparence(player);
				return true;

			}
		}
		return false;
	}


	@Override
	public void serverTick() {
		healthManager.update();
		List<String> toRemove = new ArrayList<>();
		customPoses.forEach((k, v) -> {
			if(v.shouldExitPose()) {
				toRemove.add(k);
			} else
				v.tick();
		});
		toRemove.forEach(this::removeCustomPose);
	}

	private void recreatePosesMap(List<String> positions) {
		Map<String, IPlayerCustomPose> res = new HashMap<>();
		positions.forEach(p -> {
			var n = PosesManager.createPose(p, this.player);
			if(n != null)
				res.put(p, n);
		});
		customPoses = res.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.comparingInt(IPlayerCustomPose::priority))).collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));
		player.refreshDimensions();
	}

	@Override
	public void readFromNbt(CompoundTag tag) {
		if(tag.contains("health"))
			healthManager.readNbt(tag.getCompound("health"));
		nextHandSwing = tag.getBoolean("offHandNext") ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
		if(tag.contains("pose"))
			forcedPose = Pose.valueOf(tag.getString("pose"));
		if(tag.contains("carriedEntity"))
			this.carriedEntity = tag.getCompound("carriedEntity");
		if(tag.contains("customPoses")) {
			var ls = tag.getList("customPoses", Tag.TAG_STRING);
			List<String> poses = new ArrayList<>();
			ls.forEach(k -> {
				poses.add(k.getAsString());
			});
			recreatePosesMap(poses);

		}
		if(tag.contains("shieldAmount"))
			healthManager.setShieldAmount(tag.getDouble("shieldAmount"));
		if(tag.contains("energyAmount"))
			healthManager.setEnergyAmount(tag.getDouble("energyAmount"));
		if(tag.contains("radiationAmount"))
			healthManager.setcontaminationAmount(tag.getDouble("radiationAmount"));
	}

	@Override
	public void writeSyncPacket(FriendlyByteBuf buf, ServerPlayer player) {
		this.writeSyncPacket(buf, player, SYNC_MODE_FULL);
	}

	public void writeSyncPacket(FriendlyByteBuf buf, ServerPlayer recipient, int mode) {

		CompoundTag tag = new CompoundTag();
		if(mode == SYNC_MODE_FULL || mode == SYNC_MODE_CLOTH) {
			tag.putBoolean("offHandNext", nextHandSwing == InteractionHand.OFF_HAND);
			if(forcedPose != null)
				tag.putString("pose", forcedPose.toString());
			if(carriedEntity != null)
				tag.put("carriedEntity", carriedEntity);
			var ls = new ListTag();
			customPoses.keySet().forEach(k -> ls.add(StringTag.valueOf(k)));
			tag.put("customPoses", ls);

		}
		if(mode == SYNC_MODE_FULL || mode == SYNC_MODE_HUD) {
			tag.putDouble("shieldAmount", healthManager.getShieldAmount());
			tag.putDouble("energyAmount", healthManager.getEnergyAmount());
			tag.putDouble("radiationAmount", healthManager.getContaminationAmount());
		}
		buf.writeNbt(tag);

	}

	@Override
	public void applySyncPacket(FriendlyByteBuf buf) {
		CompoundTag tag = buf.readNbt();
		if(tag != null) {
			this.readFromNbt(tag);
		}
	}

	@Override
	public void writeToNbt(CompoundTag tag) {
		if(forcedPose != null)
			tag.putString("pose", forcedPose.toString());
		var ls = new ListTag();
		customPoses.keySet().forEach(k -> ls.add(StringTag.valueOf(k)));
		tag.put("customPoses", ls);
		if(carriedEntity != null)
			tag.put("carriedEntity", carriedEntity);
		var t1 = new CompoundTag();
		healthManager.writeNbt(t1);
		tag.put("health", t1);
	}

	@Override
	public void clientTick() {
		healthManager.update();
		customPoses.values().forEach(IPlayerCustomPose::tick);
		if(player.getOffhandItem().getItem() instanceof IOffHandAttack)
			player.swingingArm = nextHandSwing;
	}

	public static void syncFull(Player player) {
		var dt = player.getComponent(Components.PLAYER_DATA);
		Components.PLAYER_DATA.sync(player, (b, p) -> dt.writeSyncPacket(b, p, SYNC_MODE_FULL), (p) -> p == dt.player);
	}

	public static void syncHUD(Player player) {
		var dt = player.getComponent(Components.PLAYER_DATA);
		Components.PLAYER_DATA.sync(player, (b, p) -> dt.writeSyncPacket(b, p, SYNC_MODE_HUD), (p) -> p == dt.player);
	}

	public static void syncApparence(Player player) {
		var dt = player.getComponent(Components.PLAYER_DATA);
		Components.PLAYER_DATA.sync(player, (b, p) -> dt.writeSyncPacket(b, p, SYNC_MODE_CLOTH));
	}
}
