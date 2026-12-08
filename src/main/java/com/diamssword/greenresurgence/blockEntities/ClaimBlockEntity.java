package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.blocks.ClaimBlock;
import com.diamssword.greenresurgence.network.GuiPackets;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionGuild;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionMember;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionZone;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.Perms;
import com.diamssword.greenresurgence.systems.multiblock.DeployingMachines;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

public class ClaimBlockEntity extends AreaAwareBlockEntity implements IGuiPacketReceiver {
	public final static int baseConsumption = 1;
	public final static double distanceMultiplier = 0.1;
	public final static int maxRangeT1 = 8;
	public final static int maxRangeT2 = 16;
	public final static int maxRangeT3 = 32;
	public final static int minRange = 4;
	private UUID factionID;
	private FactionGuild faction;
	private boolean isMain = false;
	private int tier = 0;
	private int range = minRange;
	private int consumption;

	public ClaimBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public int getConsumption(double distanceModifier) {
		if(this.isMain)
			return 0;
		var b = baseConsumption * range;
		return (int) Math.ceil(b * distanceModifier);

	}

	public double getDistanceModifier() {
		return getArea().map(v -> {
			if(v.getMainZone() != null) {
				var c = v.getMainZone().getCenter();
				var dt = Math.sqrt(c.distSqr(worldPosition));
				return Math.max(1, dt * distanceMultiplier);
			}
			return 1d;
		}).orElse(1d);
	}

	@Override
	public int getIO() {
		return -consumption;
	}

	@Override
	public long getCapacity() {

		return Math.max(100, consumption * 2L);
	}

	@Override
	protected void checkForArea(boolean force) {
		if(level != null && !level.isClientSide && (force || level.getGameTime() % 40 == 0)) {
			var fac = getFaction();
			if(fac != null) {
				fac.getAreaAt(this.worldPosition).ifPresent(this::setCachedArea);
			}
		}
	}

	public static void tick(Level world, BlockPos blockPos, BlockState blockState, ClaimBlockEntity claimBlockEntity) {
		claimBlockEntity.checkForArea(false);
		if(!world.isClientSide) {
			if(world.getGameTime() % 50 == 0) {
				claimBlockEntity.consumption = claimBlockEntity.getConsumption(claimBlockEntity.getDistanceModifier());
				claimBlockEntity.updateGrid();
			}
		}
	}

	@Override
	public void receiveGuiPacket(Player player, GuiPackets.GuiTileValue msg) {
		if(msg.key().equals("askEnergy")) {
			var d = getDistanceModifier();
			var v = getArea().map(a -> a.getEnergyStorage().getRateLastSecond()).orElse(0);
			msg.replyTo(player, "power", String.format(Locale.ROOT, "%.1f", d) + ";" + getConsumption(1) + ";" + getConsumption(d) + ";" + v);
		} else {
			var fac = getFaction();
			if(fac != null && fac.getPermsOf(new FactionMember(player)).isAllowed(Perms.ADMIN)) {
				if(msg.key().equals("remove") && msg.asBool()) {
					var guilds = level.getComponent(Components.BASE_LIST);
					guilds.getForPlayer(player.getUUID(), false).flatMap(g -> getRelatedZone()).ifPresent(t -> {
						String mid = DeployingMachines.GENERATOR_T1;
						if(tier == 1)
							mid = DeployingMachines.GENERATOR_T2;
						else if(tier == 2)
							mid = DeployingMachines.GENERATOR_T3;
						var placer = DeployingMachines.instantiate(mid, tier == 2 ? worldPosition.below() : worldPosition, getBlockState().getValue(ClaimBlock.FACING));
						placer.ifPresent(p -> {
							p.setDeconstructing(true);
							fac.deprecateTerrain(t, level);
							DeployingMachines.placeMachine(level, tier == 2 ? worldPosition.below() : worldPosition, p);

						});

					});

				} else if(msg.key().equals("upgrade") && msg.asBool() && tier < 2) {
					var guilds = level.getComponent(Components.BASE_LIST);
					guilds.getForPlayer(player.getUUID(), false).ifPresent(g -> {
						getRelatedZone().ifPresent(t -> {
							if(g.getPermsOf(new FactionMember(player)).isAllowed(Perms.ADMIN)) {
								if(Components.PLAYER_INVENTORY.get(player).getInventory().consumeItems(new ItemStack(Items.DIAMOND, 1))) {
									String mid = tier == 0 ? DeployingMachines.GENERATOR_T1 : DeployingMachines.GENERATOR_T2;
									var placer = DeployingMachines.instantiate(mid, worldPosition, getBlockState().getValue(ClaimBlock.FACING));

									placer.ifPresent(p -> {
										p.setDeconstructing(true);
										var placer1 = DeployingMachines.instantiate(tier == 0 ? DeployingMachines.GENERATOR_T2 : DeployingMachines.GENERATOR_T3, worldPosition, getBlockState().getValue(ClaimBlock.FACING));
										placer1.ifPresent(p1 -> {
											if(!p1.canPlace(level)) {
												player.sendSystemMessage(Component.translatable("tooltip.green_resurgence.multiblock_deployer.no_space"));
												player.addItem(new ItemStack(Items.DIAMOND, 1));
												return;
											}
											p1.getExtraDatas().putUUID("faction", this.factionID);
											p1.getExtraDatas().putInt("level", this.tier + 1);
											DeployingMachines.placeMachine(level, worldPosition, p).setNextMachine(p1);
										});

									});
								}
							}
						});
					});
				} else if(msg.key().equals("resize")) {
					changeSize(player, msg.asInt());
				}
			}
		}
	}

	public Optional<FactionZone> getRelatedZone() {
		var currentArea = getArea();
		if(currentArea.isPresent()) {
			var ls = new ArrayList<FactionZone>();
			currentArea.get().getTerrainsAt(worldPosition, ls);
			if(ls.size() == 1)
				return Optional.of(ls.get(0));
			else if(!ls.isEmpty()) {
				for(FactionZone z : ls) {
					if(z.getBounds().getCenter().equals(worldPosition))
						return Optional.of(z);
				}
				var smallest = ls.get(0);
				for(FactionZone z : ls) {
					if(z != smallest && z.fullyContainsBox(smallest.getBounds()))
						smallest = z;
				}
				return Optional.of(smallest);
			}

		}
		return Optional.empty();
	}

	public int getMaxRange() {
		return this.tier < 2 ? (this.tier == 0 ? maxRangeT1 : maxRangeT2) : maxRangeT3;

	}

	@Nullable
	public UUID getFactionID() {
		return factionID;
	}

	public FactionGuild getFaction() {
		if(faction == null && level != null && factionID != null) {
			var guilds = level.getComponent(Components.BASE_LIST);
			guilds.get(factionID).ifPresent(f -> faction = f);
		}
		return faction;
	}

	public void setTier(int tier) {
		this.tier = tier;
		this.setChanged();
	}

	public void setMain(boolean isMain) {
		this.isMain = isMain;
		this.saveAndUpdate();
	}

	public boolean isMain() {
		return isMain;
	}

	public int getTier() {
		return tier;
	}

	public void setFaction(UUID factionId) {
		this.factionID = factionId;
		this.faction = null;
		this.setChanged();
	}

	public void setFaction(FactionGuild faction) {
		this.factionID = faction.getId();
		this.faction = faction;
		this.setChanged();
	}

	public void changeSize(Player player, int newSize) {
		if(newSize < range) {
			if(newSize < minRange)
				newSize = minRange;
			if(newSize != range) {
				this.range = newSize;
				var t = getRelatedZone();
				t.ifPresent(t1 -> getFaction().deprecateTerrain(t1, level));
				getFaction().addTerrain(worldPosition, range, level);
			}
		} else if(newSize > range) {

			if(Components.BASE_LIST.get(level).doBoxIntersectWithOtherFaction(getFaction().getOwner().getId(), new BoundingBox(worldPosition).inflatedBy(newSize))) {
				player.sendSystemMessage(Component.translatable("gui.green_resurgence.claim_antenna.resize.fail"));
			} else {
				this.range = newSize;
				var t = getRelatedZone();
				t.ifPresent(t1 -> getFaction().removeTerrain(t1, level));
				getFaction().addTerrain(worldPosition, range, level);
			}
		}
		this.saveAndUpdate();
	}

	protected void saveAndUpdate() {
		this.setChanged();
		if(this.level instanceof ServerLevel sw) {sw.getChunkSource().blockChanged(worldPosition);}
	}

	public int getSize() {
		return range;
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
		if(nbt.hasUUID("faction"))
			factionID = nbt.getUUID("faction");
		this.tier = nbt.getInt("generator_level");
		this.range = nbt.getInt("range");
		if(range < minRange)
			range = minRange;
	}

	@Override
	protected void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
		if(factionID != null)
			nbt.putUUID("faction", this.factionID);
		nbt.putInt("generator_level", this.tier);
		nbt.putInt("range", range);
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

}
