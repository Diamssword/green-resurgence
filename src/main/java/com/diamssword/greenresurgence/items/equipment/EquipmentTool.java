package com.diamssword.greenresurgence.items.equipment;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.entities.ThrownWeaponEntity;
import com.diamssword.greenresurgence.items.StackBasedGeckoItem;
import com.diamssword.greenresurgence.items.equipment.upgrades.EquipmentHidenSlotUpgrade;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.diamssword.greenresurgence.systems.equipement.effects.ThrowableEffectUpgrade;
import com.google.common.collect.Multimap;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;

public class EquipmentTool extends StackBasedGeckoItem implements Equipable, FabricItem, IEquipementItem {

	public final String category;
	public final String subCategory;
	protected Map<String, EffectLevel> baseUpgrades = new HashMap<>();
	private static final BiConsumer<Item, CreativeModeTab.Output> generator = (i, e) -> {

		var st = i.getDefaultInstance();
		var skin = EquipmentSkins.getDefault(i);
		skin.ifPresent(s -> st.getOrCreateTag().putString("skin", s));
		e.accept(st);
	};

	public EquipmentTool(String category, String subCategory) {
		super(new OwoItemSettings().maxCount(1).group(MItems.GROUP).tab(2).stackGenerator(generator));
		this.category = category;
		this.subCategory = subCategory;
	}

	public EquipmentTool(String category, String subCategory, Map<String, EffectLevel> baseEffects) {
		super(new OwoItemSettings().maxCount(1).group(MItems.GROUP).tab(2).stackGenerator(generator));
		this.category = category;
		this.subCategory = subCategory;
		this.baseUpgrades = baseEffects;
	}

	@Override
	public boolean canAttackBlock(BlockState state, Level world, BlockPos pos, Player miner) {
		return !miner.isCreative();
	}

	private float getEffectLevel(ItemStack stack, String effect) {
		var lvl = getEquipmentStack(stack).getEffects().get(effect);
		if(lvl != null)
			return lvl.getLevel();
		return 0;
	}

	@Override
	public UseAnim getUseAnimation(ItemStack stack) {
		if(getEffectLevel(stack, EquipmentEffects.THROWABLE) > 0)
			return UseAnim.SPEAR;
		return super.getUseAnimation(stack);
	}

	@Override
	public int getUseDuration(ItemStack stack) {
		return getEffectLevel(stack, EquipmentEffects.THROWABLE) > 0 ? 72000 : super.getUseDuration(stack);
	}

	@Override
	public void releaseUsing(ItemStack stack, Level world, LivingEntity user, int remainingUseTicks) {
		var effl = getEquipmentStack(stack).getEffects().get(EquipmentEffects.THROWABLE);

		if(user instanceof Player playerEntity && effl.getLevel() > 0) {
			var loy = effl.getLevel(ThrowableEffectUpgrade.MAGNETISM, 0f);
			int i = this.getUseDuration(stack) - remainingUseTicks;
			if(i >= 10) {
				int speedBoost = 1;
				if(!world.isClientSide) {
					stack.hurtAndBreak(1, playerEntity, p -> p.broadcastBreakEvent(user.getUsedItemHand()));

					ThrownWeaponEntity tridentEntity = new ThrownWeaponEntity(world, playerEntity, stack, (int) loy);
					tridentEntity.shootFromRotation(playerEntity, playerEntity.getXRot(), playerEntity.getYRot(), 0.0F, 2.5F + speedBoost * 0.5F, 1.0F);
					if(playerEntity.getAbilities().instabuild) {
						tridentEntity.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
					}

					world.addFreshEntity(tridentEntity);
					world.playSound(null, tridentEntity, SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.0F, 1.0F);
					if(!playerEntity.getAbilities().instabuild) {
						playerEntity.getInventory().removeItem(stack);
					}
				}
				playerEntity.awardStat(Stats.ITEM_USED.get(this));
			}
		}
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {

		ItemStack itemStack = user.getItemInHand(hand);
		if(getEffectLevel(itemStack, EquipmentEffects.THROWABLE) == 0)
			return super.use(world, user, hand);
		else {


			user.startUsingItem(hand);
			return InteractionResultHolder.consume(itemStack);
		}
	}

	@Override
	public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
		super.inventoryTick(stack, world, entity, slot, selected);
		if(!world.isClientSide && entity.tickCount % 10 == 0) {
			var eslot = AdvEquipmentSlot.UNKNOWN;
			if(entity instanceof LivingEntity pl) {
				if(pl.getMainHandItem() == stack)
					eslot = AdvEquipmentSlot.MAINHAND;
				else if(pl.getOffhandItem() == stack)
					eslot = AdvEquipmentSlot.OFFHAND;

			}
			if(eslot != AdvEquipmentSlot.UNKNOWN)
				this.getEquipment(stack).onTick(entity, eslot);
		}
	}

	@Override
	public boolean overrideStackedOnOther(ItemStack stack, Slot slot, ClickAction clickType, Player player) {
		var binding = getEquipmentStack(stack).getUpgradeItem(Equipments.P_BINDING_EXTRA);
		if(binding.getItem() instanceof EquipmentHidenSlotUpgrade ids) {
			return ids.overrideStackedOnOther(binding, slot, clickType, player);
		} else
			return super.overrideStackedOnOther(stack, slot, clickType, player);
	}

	@Override
	public ItemStack getDefaultInstance() {
		ItemStack stack = new ItemStack(this);
		stack.hideTooltipPart(ItemStack.TooltipPart.MODIFIERS);
		return stack;
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(ItemStack stack, EquipmentSlot slot) {
		return getEquipmentStack(stack).getAttributeModifiers(AdvEquipmentSlot.fromVanilla(slot), null);
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		getEquipmentStack(stack).appendTooltip(tooltip);
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
		var equipment = getEquipmentStack(stack);
		if(attacker instanceof Player pl)
			equipment.onInteraction(pl, AdvEquipmentSlot.MAINHAND, IEquipmentUpgrade.InteractType.POST_ATTACK, new EntityHitResult(target));
		var broken = equipment.onToolDamage(attacker, AdvEquipmentSlot.MAINHAND, 1f);
		if(broken) {
			attacker.broadcastBreakEvent(EquipmentSlot.MAINHAND);
			Item item = stack.getItem();
			stack.shrink(1);
			if(attacker instanceof Player) {
				((Player) attacker).awardStat(Stats.ITEM_BROKEN.get(item));
			}
			stack.setDamageValue(0);
		} else
			equipment.save();

		return true;
	}

	@Override
	public boolean mineBlock(ItemStack stack, Level world, BlockState state, BlockPos pos, LivingEntity miner) {
		var equipment = getEquipmentStack(stack);
		if(miner instanceof Player pl)
			equipment.onInteraction(pl, AdvEquipmentSlot.MAINHAND, IEquipmentUpgrade.InteractType.INTERACT, new BlockHitResult(pos.getCenter(), Direction.UP, pos, true));
		var broken = equipment.onToolDamage(miner, AdvEquipmentSlot.MAINHAND, 1f);
		if(broken) {
			miner.broadcastBreakEvent(EquipmentSlot.MAINHAND);
			Item item = stack.getItem();
			stack.shrink(1);
			if(miner instanceof Player) {
				((Player) miner).awardStat(Stats.ITEM_BROKEN.get(item));
			}
			stack.setDamageValue(0);
		} else
			equipment.save();

		return true;
	}

	public Map<String, EffectLevel> getBaseUpgrades() {
		return baseUpgrades;
	}

	@Override
	public IUpgradableEquipment createEquipmentInstance(ItemStack stack) {
		return new StackBasedEquipment(category, subCategory, stack, baseUpgrades);
	}

	public StackBasedEquipment getEquipmentStack(ItemStack stack) {
		return (StackBasedEquipment) getEquipment(stack);
	}

	@Override
	public boolean isBarVisible(ItemStack stack) {
		return true;
	}

	@Override
	public int getBarWidth(ItemStack stack) {
		return Math.round(getDurabilityProgress(stack) * 13f);
	}

	public float getDurabilityProgress(ItemStack stack) {
		return getEquipmentStack(stack).getDurabilityProgress();
	}

	@Override
	public int getBarColor(ItemStack stack) {
		return Mth.hsvToRgb(getDurabilityProgress(stack) / 3.0F, 1.0F, 1.0F);
	}

	@Override
	public EquipmentSlot getEquipmentSlot() {
		return EquipmentSlot.MAINHAND;
	}
}
