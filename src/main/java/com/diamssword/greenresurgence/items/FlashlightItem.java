package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.items.helpers.BatteryStorageHelper;
import com.diamssword.greenresurgence.items.helpers.ISimpleBatteryHolder;
import com.diamssword.greenresurgence.items.materials.BatteryTiers;
import com.diamssword.greenresurgence.systems.equipement.utils.IFlashLightProvider;
import software.bernie.geckolib.animatable.GeoItem;

import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;

public class FlashlightItem extends Item implements ISimpleBatteryHolder, IFlashLightProvider {
	public final BatteryStorageHelper battery = new BatteryStorageHelper(2, BatteryTiers.BATTERY);

	public FlashlightItem(Properties settings) {
		super(settings);
	}

	@Override
	public BatteryStorageHelper getBatteryStorage() {
		return battery;
	}


	@Override
	public boolean isLightOn(Entity owner, ItemStack stack) {
		return stack != null && stack.hasTag() && stack.hasTag() && stack.getTag().getBoolean("activated");
	}

	@Override
	public Vec2 lightOffset() {
		return new Vec2(-1f, 0f);
	}

	@Override
	public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, world, entity, slot, selected);
		if(world instanceof ServerLevel sw) {
			GeoItem.getOrAssignId(stack, sw);
			if(stack.getTag().getBoolean("activated") && world.getGameTime() % 20 == 0) {
				var v = Math.max(this.getStoredEnergy(stack) - (BatteryTiers.BATTERY.recommendedDischargeRate() * 10L), 0);
				this.setStoredEnergy(stack, v);
				if(v <= 0)
					stack.getTag().putBoolean("activated", false);
			}
		}

	}

	@Override
	public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
		if(battery.onStackClicked(stack, slot, clickType, player))
			return true;
		return super.overrideStackedOnOther(stack, slot, clickType, player);
	}

	@Override
	public boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
		return false;
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		/*if(hand == Hand.MAIN_HAND) {
			if(user.getOffHandStack().getItem() instanceof ISimpleEnergyItemTiered) {
				return TypedActionResult.pass(user.getMainHandStack());
			}
		}*/

		var st = user.getItemInHand(hand);
		if(this.getStoredEnergy(st) > 0) {
			var comp = st.getOrCreateTag();
			user.playSound(SoundEvents.LEVER_CLICK, 0.5f, (float) (1f + Math.random()));
			comp.putBoolean("activated", !comp.getBoolean("activated"));
			st.setTag(comp);
			user.getCooldowns().addCooldown(this, 5);
			return InteractionResultHolder.consume(st);
		}
		return InteractionResultHolder.fail(st);
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {

		return (int) ((this.getStoredEnergy(stack) / (float) this.getEnergyCapacity(stack)) * 13);
	}

	@Override
	public int getBarColor(ItemStack stack) {
		if(isLightOn(null, stack))
			return 0xff53ccea;
		else
			return 0xffC6C6C6;
	}

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
		return Optional.of(this.battery.getTooltipData(stack));
	}

	@Override
	public ItemStack getDefaultInstance() {
		ItemStack stack = new ItemStack(this);
		setStoredEnergy(stack, this.getEnergyCapacity(stack));
		return stack;
	}
}
