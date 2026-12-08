package com.diamssword.greenresurgence.items.equipment;

import com.diamssword.greenresurgence.MSounds;
import com.diamssword.greenresurgence.items.helpers.ISecondaryDurabilityBar;
import com.diamssword.greenresurgence.items.helpers.ISimpleBatteryHolder;
import com.diamssword.greenresurgence.items.helpers.ISimpleEnergyItemTiered;
import com.diamssword.greenresurgence.items.materials.BatteryTiers;
import com.diamssword.greenresurgence.systems.equipement.EffectLevel;
import com.diamssword.greenresurgence.systems.equipement.ElectricStackBasedEquipment;
import com.diamssword.greenresurgence.systems.equipement.IUpgradableEquipment;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;

import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Tuple;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class EquipmentToolElectric extends EquipmentTool implements ISimpleEnergyItemTiered, ISecondaryDurabilityBar {
	public static final RawAnimation POWERED_ANIM = RawAnimation.begin().thenLoop("powered");
	public static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("idle");
	private final boolean emissive;

	public EquipmentToolElectric(String category, String subCategory, Map<String, EffectLevel> baseEffects, boolean emissive) {
		super(category, subCategory, baseEffects);
		this.emissive = emissive;
	}

	@Override
	public boolean isEmissive() {
		return emissive;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, world, entity, slot, selected);
		if(world instanceof ServerLevel sw) {
			GeoItem.getOrAssignId(stack, sw);
			if(isActivated(stack) && world.getGameTime() % 80 == 0) {
				var v = Math.max(this.getStoredEnergy(stack) - (BatteryTiers.BATTERY.recommendedDischargeRate() * 80L), 0);
				this.setStoredEnergy(stack, v);
				if(v <= 0)
					stack.getTag().putBoolean("activated", false);
			}
		}

	}

	public boolean isActivated(ItemStack stack) {
		return stack.hasTag() && stack.getTag().getBoolean("activated");
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {

		var st = user.getItemInHand(hand);
		if(this.getStoredEnergy(st) > 0) {
			var comp = st.getOrCreateTag();
			world.playSound(null, user.getX(), user.getY(), user.getZ(), MSounds.BUTTON_CLICK, SoundSource.PLAYERS, 1, 0.5f + world.random.nextFloat());
			comp.putBoolean("activated", !comp.getBoolean("activated"));
			st.setTag(comp);
			user.getCooldowns().addCooldown(this, 20);
			return InteractionResultHolder.consume(st);
		}
		return InteractionResultHolder.fail(st);
	}


	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		var cont = new AnimationController<>(this, 1, state -> {
			// Apply our generic idle animation.
			// Whether it plays or not is decided down below.
			var st = state.getData(DataTickets.ITEMSTACK);
			if(st != null && isActivated(st)) {
				state.getController().setAnimation(POWERED_ANIM);
			} else
				state.getController().setAnimation(IDLE_ANIM);

			return PlayState.CONTINUE;
		});
		cont.setParticleKeyframeHandler(event -> {
		});
		controllers.add(cont);
	}

	@Override
	public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
		return this.getBattery(stack).map(v -> v.getA().getBatteryStorage().onStackClicked(v.getB(), slot, clickType, player)).orElse(super.overrideStackedOnOther(stack, slot, clickType, player));
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
		return this.getBattery(stack).map(v -> v.getA().getBatteryStorage().getTooltipData(v.getB()));
	}

	@Override
	public boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}


	@Override
	public IUpgradableEquipment createEquipmentInstance(ItemStack stack) {
		return new ElectricStackBasedEquipment(category, subCategory, stack, getBaseUpgrades());
	}

	public ElectricStackBasedEquipment getEquipmentStack(ItemStack stack) {
		return (ElectricStackBasedEquipment) getEquipment(stack);
	}

	protected Optional<Tuple<ISimpleBatteryHolder, ItemStack>> getBattery(ItemStack stack) {
		return getEquipmentStack(stack).getBattery();
	}

	@Override
	public long getEnergyCapacity(ItemStack stack) {
		return getBattery(stack).map((pair) -> pair.getA().getEnergyCapacity(pair.getB())).orElse(0L);
	}

	@Override
	public long getEnergyMaxInput(ItemStack stack) {
		return getBattery(stack).map((pair) -> pair.getA().getEnergyMaxInput(pair.getB())).orElse(0L);
	}

	@Override
	public long getEnergyMaxOutput(ItemStack stack) {
		return getBattery(stack).map((pair) -> pair.getA().getEnergyMaxOutput(pair.getB())).orElse(0L);
	}

	@Override
	public BatteryTiers getBatteryTier(ItemStack stack) {
		return getBattery(stack).map((pair) -> pair.getA().getBatteryTier(pair.getB())).orElse(BatteryTiers.BATTERY);
	}

	/**
	 * @Override public int getItemBarColor(ItemStack stack) {
	 * return 0xff53ccea;
	 * }
	 **/
	@Override
	public long getStoredEnergy(ItemStack stack) {
		return getBattery(stack).map((pair) -> pair.getA().getStoredEnergy(pair.getB())).orElse(0L);
	}

	@Override
	public void setStoredEnergy(ItemStack stack, long newAmount) {
		getBattery(stack).ifPresent((pair) -> pair.getA().setStoredEnergy(pair.getB(), newAmount));
	}

	@Override
	public float getSecondDurabilityProgress(ItemStack stack) {
		return (this.getStoredEnergy(stack) / (float) this.getEnergyCapacity(stack));
	}

	@Override
	public int getSecondItemBarColor(ItemStack stack) {
		return 0xff53ccea;
	}
}
