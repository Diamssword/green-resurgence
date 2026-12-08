package com.diamssword.greenresurgence.systems.character;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.effects.BleedingStatutEffect;
import com.diamssword.greenresurgence.systems.attributs.AttributeModifiers;
import com.diamssword.greenresurgence.systems.attributs.Attributes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;

public class HealthManager {
	public static final float shieldHealAmount = 1f;
	public static float passiveContaminationSpeed = 0.001f;
	private int shieldTickTimer;
	private int contaminationTickTimer;
	private int energyTickTimer;
	private boolean energyBurnout;
	private double shieldAmount = 20;
	private double energyAmount = 100;
	private double contaminationAmount = 0;
	public final Player player;
	private int refreshTicks = 5;
	private final ContaminationEffects contaminationEffectManager = new ContaminationEffects(this);

	public HealthManager(Player pl) {
		this.player = pl;
	}

	private void speedLogic() {
		if(player.isSprinting()) {
			this.energyTickTimer = 0;
			if(this.energyAmount > 0 && !energyBurnout) {
				energyAmount = Math.max(energyAmount - 1f, 0);
				markDirty();
			} else {
				player.setSprinting(false);
				this.energyBurnout = true;
			}
		} else {
			this.energyTickTimer++;
			if(this.energyTickTimer >= 5) {
				double f = 5.0 * getEnergyRateAmount();
				var old = this.energyAmount;
				if(player.isShiftKeyDown()) {f = f * 1.5;}
				this.energyAmount = Math.min(energyAmount + f, getMaxEnergyAmount());
				if(energyBurnout && energyAmount / getMaxEnergyAmount() >= 0.1) {energyBurnout = false;}
				if(old != this.energyAmount) {markDirty();}
				this.energyTickTimer = 0;
			}
		}
	}

	public boolean isEnergyBurnout() {
		return energyBurnout;
	}

	private void markDirty() {
		if(refreshTicks < 0) {refreshTicks = 20;}
	}

	public void update() {
		boolean bl = player.level().getGameRules().getBoolean(GameRules.RULE_NATURAL_REGENERATION);
		if(bl) {
			this.shieldTickTimer++;
			if(this.shieldTickTimer >= 10) {
				float f = Math.min(shieldHealAmount, 6.0F);
				var old = shieldAmount;
				healShield(f / 6.0F);
				if(old != shieldAmount) {markDirty();}
				this.shieldTickTimer = 0;
			}
		} else {
			this.shieldTickTimer = 0;
		}
		speedLogic();
		if(refreshTicks > -1) {refreshTicks--;}
		if(refreshTicks == 0 && !player.level().isClientSide) {PlayerData.syncHUD(player);}
		if(player instanceof ServerPlayer pl && pl.gameMode.getGameModeForPlayer().isSurvival()) {
			if(contaminationTickTimer > 200) {

				var val = Math.min(getMaxContaminationAmount(), Math.max(0, contaminationAmount + passiveContaminationSpeed));
				if(contaminationAmount != val) {
					contaminationAmount = val;
					markDirty();
				}
			} else
				contaminationTickTimer++;
		}
		if(!player.level().isClientSide)
			contaminationEffectManager.tick();
	}

	public void onRespawn(boolean wasAlive) {

		player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(10);
		player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED).addPermanentModifier(new AttributeModifier(AttributeModifiers.BASE_SPEED_ID, GreenResurgence.ID + ".base_speed_modifier", 0.2, AttributeModifier.Operation.MULTIPLY_BASE));
		if(!wasAlive) {
			player.setHealth(player.getMaxHealth());
			this.energyAmount = this.getMaxEnergyAmount();
			this.shieldAmount = this.getMaxShieldAmount();
			this.contaminationAmount = 0;
		}
	}

	public double attackShield(double amount, Player owner) {

		if(owner.level().isClientSide) {return 0;}
		var m = this.shieldAmount - amount;
		this.shieldAmount = Math.max(m, 0);
		this.shieldTickTimer = 0;
		PlayerData.syncHUD(owner);
		if(m < 0) {return m;}
		return 0;
	}

	public void readNbt(CompoundTag nbt) {
		this.shieldTickTimer = nbt.getInt("shieldTickTimer");
		this.shieldAmount = nbt.getDouble("shieldAmount");
		this.energyTickTimer = nbt.getInt("energyTickTimer");
		this.energyAmount = nbt.getDouble("energyAmount");
		this.contaminationAmount = nbt.getDouble("contaminationAmount");
		this.contaminationTickTimer = nbt.getInt("contaminationTickTimer");
	}

	public double getShieldAmount() {
		return shieldAmount;
	}

	public double getHealthAmount() {
		return player.getHealth();
	}

	public double getMaxHealthAmount() {
		return player.getMaxHealth();
	}

	public void addContaminationUnmitigated(double amount) {
		if(amount == 0)
			return;
		var res = contaminationAmount + amount;
		if(contaminationAmount < res) {
			contaminationAmount = Math.min(res, getMaxContaminationAmount());

		} else
			contaminationAmount = Math.max(0, res);
		markDirty();
		contaminationTickTimer = 0;
	}

	public void addContaminationMitigated(double amount) {
		var item = player.getItemBySlot(EquipmentSlot.HEAD);
		var val = 1f - (player.getAttributeValue(Attributes.CONTAMINATION_REDUCTION) / 100f);
		if(amount > 0)
			addContaminationUnmitigated(amount * val);
		else
			addContaminationUnmitigated(amount);
	}

	public ContaminationEffects getContaminationEffectManager() {
		return contaminationEffectManager;
	}

	public double getContaminationAmount() {
		return contaminationAmount;
	}

	public double getEnergyAmount() {
		return energyAmount;
	}

	public double getMaxContaminationAmount() {
		return player.getAttributeValue(Attributes.MAX_CONTAMINATION);
	}

	public double getMaxShieldAmount() {
		return player.getAttributeValue(Attributes.MAX_SHIELD);
	}

	public double getEnergyRateAmount() {
		return player.getAttributeValue(Attributes.ENERGY_RATE);
	}

	public double getMaxEnergyAmount() {
		return player.getAttributeValue(Attributes.MAX_ENERGY);
	}

	public void setShieldAmount(double shieldAmount) {
		this.shieldAmount = shieldAmount;
	}

	public void setEnergyAmount(double energyAmount) {
		this.energyAmount = energyAmount;
	}

	public void healShield(double amount) {
		this.shieldAmount = Math.min(shieldAmount + amount, getMaxShieldAmount());
	}

	public void consumeEnergy(float amount) {
		if(this.energyAmount > 0 && !energyBurnout) {
			energyAmount = Math.max(energyAmount - amount, 0);
			markDirty();
		} else {
			this.energyBurnout = true;
		}
	}

	public void writeNbt(CompoundTag nbt) {
		nbt.putInt("shieldTickTimer", this.shieldTickTimer);
		nbt.putDouble("shieldAmount", this.shieldAmount);
		nbt.putDouble("energyAmount", energyAmount);
		nbt.putDouble("energyTickTimer", this.energyTickTimer);
		nbt.putInt("contaminationTickTimer", this.contaminationTickTimer);
		nbt.putDouble("contaminationAmount", this.contaminationAmount);
	}

	public static boolean damageByPassShield(DamageSource source) {
		return source.is(BleedingStatutEffect.BLEEDING_DAMAGE) || source.is(DamageTypes.CACTUS) || source.is(DamageTypes.FREEZE) ||
				source.is(DamageTypes.BAD_RESPAWN_POINT) || source.is(DamageTypes.DROWN) ||
				source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.DRAGON_BREATH) ||
				source.is(DamageTypes.FALL) || source.is(DamageTypes.FLY_INTO_WALL) ||
				source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE) ||
				source.is(DamageTypes.LAVA) || source.is(DamageTypes.WITHER) || source.is(DamageTypes.WITHER_SKULL);
	}

	public void setcontaminationAmount(double contaminationAmount) {
		this.contaminationAmount = contaminationAmount;
	}
}
