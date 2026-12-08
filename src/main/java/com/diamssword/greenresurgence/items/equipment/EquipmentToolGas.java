package com.diamssword.greenresurgence.items.equipment;

import com.diamssword.greenresurgence.MSounds;
import com.diamssword.greenresurgence.items.helpers.ISecondaryDurabilityBar;
import com.diamssword.greenresurgence.items.helpers.ISimpleGasCanisterHolder;
import com.diamssword.greenresurgence.systems.equipement.EffectLevel;
import com.diamssword.greenresurgence.systems.equipement.GasStackBasedEquipment;
import com.diamssword.greenresurgence.systems.equipement.IUpgradableEquipment;
import software.bernie.geckolib.animatable.GeoItem;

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

public class EquipmentToolGas extends EquipmentTool implements ISecondaryDurabilityBar {
	private final boolean emissive;

	public EquipmentToolGas(String category, String subCategory, Map<String, EffectLevel> baseEffects, boolean emissive) {
		super(category, subCategory, baseEffects);
		this.emissive = emissive;
	}

	@Override
	public boolean isEmissive() {
		return emissive;
	}

	public long gasPassiveConsumption() {
		return 1;
	}

	@Override
	public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, world, entity, slot, selected);
		if(world instanceof ServerLevel sw) {
			GeoItem.getOrAssignId(stack, sw);
			if(isActivated(stack) && world.getGameTime() % 80 == 0) {
				if(!this.tryUseGas(stack, gasPassiveConsumption() * 80L)) {
					stack.getTag().putBoolean("activated", false);
				}
			}
		}

	}

	public boolean isActivated(ItemStack stack) {
		return stack.hasTag() && stack.getTag().getBoolean("activated");
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {

		var st = user.getItemInHand(hand);
		if(this.getStoredGas(st) > 0) {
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
	public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
		return this.getBattery(stack).map(v -> v.getA().getGasStorage().onStackClicked(v.getB(), slot, clickType, player)).orElse(super.overrideStackedOnOther(stack, slot, clickType, player));
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
		return this.getBattery(stack).map(v -> v.getA().getGasStorage().getTooltipData(v.getB()));
	}

	@Override
	public boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}


	@Override
	public IUpgradableEquipment createEquipmentInstance(ItemStack stack) {
		return new GasStackBasedEquipment(category, subCategory, stack, getBaseUpgrades());
	}

	public GasStackBasedEquipment getEquipmentStack(ItemStack stack) {
		return (GasStackBasedEquipment) getEquipment(stack);
	}

	protected Optional<Tuple<ISimpleGasCanisterHolder, ItemStack>> getBattery(ItemStack stack) {
		return getEquipmentStack(stack).getCanister();
	}

	public long getGasCapacity(ItemStack stack) {
		return getBattery(stack).map((pair) -> pair.getA().getGasCapacity(pair.getB())).orElse(0L);
	}

	public long getStoredGas(ItemStack stack) {
		return getBattery(stack).map((pair) -> pair.getA().getStoredGasAmount(pair.getB())).orElse(0L);
	}

	public boolean tryUseGas(ItemStack stack, long newAmount) {
		return getBattery(stack).map((pair) -> pair.getA().tryUseGas(pair.getB(), newAmount)).orElse(false);
	}

	@Override
	public float getSecondDurabilityProgress(ItemStack stack) {
		return (this.getStoredGas(stack) / (float) this.getGasCapacity(stack));
	}

	@Override
	public int getSecondItemBarColor(ItemStack stack) {
		return this.getBattery(stack).map(b -> b.getA().getStoredGas(b.getB()).color()).orElse(0xff53ccea);
	}
}
