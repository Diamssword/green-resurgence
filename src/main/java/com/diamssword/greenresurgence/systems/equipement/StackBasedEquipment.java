package com.diamssword.greenresurgence.systems.equipement;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.items.equipment.upgrades.EquipmentUpgradeItem;
import com.diamssword.greenresurgence.systems.equipement.utils.ExtraEntityHitResult;
import com.diamssword.greenresurgence.systems.equipement.utils.IOnUpgradeBreak;
import com.diamssword.greenresurgence.systems.equipement.utils.StackEquipmentHolder;
import com.diamssword.greenresurgence.systems.equipement.utils.TooltipHelper;
import com.diamssword.greenresurgence.utils.Utils;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

public class StackBasedEquipment implements IUpgradableEquipment {

	private final String subcategory;
	private final String category;
	private final Map<String, ItemStack> content = new HashMap<>();
	private final Map<String, Item> broken = new HashMap<>();
	private String skin;
	public final ItemStack stack;
	private final IEquipmentDef equipment;
	private Map<String, EffectLevel> baseUpgrades = new HashMap<>();
	private final Map<IEquipmentEffect, EffectLevel> combinedEffects = new HashMap<>();
	private final Map<String, EffectLevel> combinedEffectsString = new HashMap<>();
	private boolean isComputed = false;
	private boolean needTicking = false;

	public StackBasedEquipment(String category, String subcategory, ItemStack stack) {
		this.category = category;
		this.subcategory = subcategory;
		this.stack = stack;
		this.equipment = Equipments.getEquipment(category, subcategory).get();
		fromNBT(stack.getOrCreateTag());
	}

	public StackBasedEquipment(IEquipmentDef def, ItemStack stack) {
		this.category = def.getEquipmentType();
		this.subcategory = def.getEquipmentSubtype();
		this.stack = stack;
		this.equipment = def;
		fromNBT(stack.getOrCreateTag());
	}

	public StackBasedEquipment(String category, String subcategory, ItemStack stack, Map<String, EffectLevel> upgrades) {
		this.category = category;
		this.subcategory = subcategory;
		this.stack = stack;
		this.equipment = Equipments.getEquipment(category, subcategory).get();
		this.baseUpgrades = upgrades;
		fromNBT(stack.getOrCreateTag());
	}

	public StackBasedEquipment(IEquipmentDef def, ItemStack stack, Map<String, EffectLevel> upgrades) {
		this.category = def.getEquipmentType();
		this.subcategory = def.getEquipmentSubtype();
		this.stack = stack;
		this.equipment = def;
		this.baseUpgrades = upgrades;
		fromNBT(stack.getOrCreateTag());
	}

	public StackBasedEquipment setBaseToolUpgrades(Map<String, EffectLevel> upgrades) {
		this.baseUpgrades = upgrades;
		return this;
	}

	protected void fromNBT(CompoundTag tag) {
		content.clear();
		broken.clear();
		if(tag.contains("upgrades")) {
			var ut = tag.getCompound("upgrades");
			for(var k : ut.getAllKeys()) {
				var st = ut.getCompound(k);
				content.put(k, ItemStack.of(st));
			}
		}
		if(tag.contains("broken")) {
			var ut = tag.getCompound("broken");
			for(var k : ut.getAllKeys()) {
				var st = ut.getString(k);
				broken.put(k, BuiltInRegistries.ITEM.get(new ResourceLocation(st)));
			}
		}
		if(tag.contains("skin"))
			skin = tag.getString("skin");
		else
			this.skin = EquipmentSkins.getDefault(this.stack.getItem()).orElse("");
	}

	public ItemStack getUpgradeItem(String slot) {
		return content.getOrDefault(slot, ItemStack.EMPTY);
	}


	public IEquipmentDef getEquipment() {
		return equipment;
	}

	@Override
	public List<TagKey<Item>> getTags() {
		if(!isComputed)
			computeEffects();
		var ctx = new UpgradeActionContext(null, null, UpgradeActionContext.ItemContext.TOOL, false).setLevels(combinedEffectsString);
		var res = new ArrayList<TagKey<Item>>();
		combinedEffects.forEach((k, v) -> {
			res.addAll(k.getTags(ctx));
		});
		return res;
	}

	public void setUpgrade(ItemStack upgradeItem, String slot) {
		if(upgradeItem.isEmpty())
			clearUpgrade(slot);
		else if(upgradeItem.getItem() instanceof EquipmentUpgradeItem up && equipment != null && up.canBeApplied(equipment, upgradeItem)) {
			this.content.put(slot, upgradeItem);
			this.broken.remove(slot);
			if(slot.equals(Equipments.P_SKIN)) {
				skin = upgradeItem.getOrCreateTag().getString("skin");
			}
			computeEffects();
		}
	}

	public boolean isMinimalUpgradesSet() {
		for(String requiredSlot : this.equipment.getRequiredSlots()) {
			if(!this.content.containsKey(requiredSlot))
				return false;
		}
		return true;
	}

	public void clearUpgrade(String slot) {
		this.content.remove(slot);
		if(slot.equals(Equipments.P_SKIN))
			skin = EquipmentSkins.getDefault(this.stack.getItem()).orElse("");
		computeEffects();
	}

	public void save() {
		var nbt = stack.getOrCreateTag();
		var ups = new CompoundTag();
		content.forEach((k, v) -> {
			ups.put(k, v.save(new CompoundTag()));
		});
		nbt.put("upgrades", ups);
		if(skin != null)
			nbt.putString("skin", skin);
		var brokens = new CompoundTag();
		broken.forEach((k, v) -> {
			brokens.putString(k, BuiltInRegistries.ITEM.getKey(v).toString());
		});
		nbt.put("broken", brokens);
		((StackEquipmentHolder) (Object) stack).green_resurgence$invalidateEquipment();
	}

	@Override
	public String getEquipmentType() {
		return category;
	}

	@Override
	public String getEquipmentSubtype() {
		return subcategory;
	}

	@Override
	public String getSkin() {

		return skin;
	}

	protected UpgradeActionContext createContext(@Nullable LivingEntity player, @Nullable LivingEntity target, UpgradeActionContext.ItemContext context, AdvEquipmentSlot slot) {
		return new UpgradeActionContext(player, target, context, slot == equipment.getMainSlot()).setLevels(combinedEffectsString);
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(AdvEquipmentSlot slot, @Nullable LivingEntity player) {
		if(!isComputed)
			computeEffects();

		Multimap<Attribute, AttributeModifier> map = ArrayListMultimap.create();
		var ctx = createContext(player, null, UpgradeActionContext.ItemContext.TOOL, slot);
		ctx.setWeapon(stack);
		combinedEffects.forEach((k, v) -> {
			k.getAttributeModifiers(map, slot, ctx);
		});
		return map;
	}

	/**
	 * Compute all bases tools upgrades and itemstack inserted upgrades for upgrades effects cumulation
	 * We try to call this function only when necessary, so it is only called when changing upgrades or in the related functions IF not already computed
	 */
	protected void computeEffects() {
		isComputed = true;
		combinedEffects.clear();
		combinedEffectsString.clear();
		content.keySet().forEach(v -> {
			var eq = getAsEquipment(v);
			eq.ifPresent(equipmentUpgradeItem ->
			{
				equipmentUpgradeItem.getEffects().forEach((k1, v1) -> {
					if(v1.needTicking())
						needTicking = true;
				});
				equipmentUpgradeItem.getEffectsLevels().forEach((k1, v1) -> EquipmentEffects.get(k1).ifPresent(a -> {
					if(!combinedEffects.containsKey(a))
						combinedEffects.put(a, v1.copy());
					else
						combinedEffects.get(a).add(v1.copy());
					combinedEffectsString.put(k1, combinedEffects.get(a));
				}));
			});
		});
		baseUpgrades.forEach((k, v) -> {
			EquipmentEffects.get(k).ifPresent(a -> {
				if(!combinedEffects.containsKey(a))
					combinedEffects.put(a, v.copy());
				else
					combinedEffects.get(a).add(v.copy());
				combinedEffectsString.put(k, combinedEffects.get(a));
			});
		});

	}

	protected Optional<EquipmentUpgradeItem> getAsEquipment(String slot) {
		if(getUpgradeItem(slot).getItem() instanceof EquipmentUpgradeItem up) {
			return Optional.of(up);
		}
		return Optional.empty();
	}

	public Map<String, EffectLevel> getEffects() {
		if(!isComputed)
			computeEffects();
		return combinedEffectsString;
	}

	@Override
	public float onInteraction(LivingEntity wearer, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction, HitResult context) {
		if(!isComputed)
			computeEffects();
		if(context instanceof EntityHitResult res && res.getEntity() instanceof LivingEntity li) {

			var ctx = createContext(wearer, li, UpgradeActionContext.ItemContext.TOOL, slot);
			if(res instanceof ExtraEntityHitResult ex) {
				ctx.setWeapon(ex.weapon).setContextValue(ex.damage).setReturnValue(ex.damage);
			}
			combinedEffects.forEach((k, v) -> {
				k.onInteraction(ctx, slot, interaction);
			});
			return ctx.getReturnValue();
		}
		return 0f;
	}

	public boolean onToolDamage(LivingEntity owner, AdvEquipmentSlot slot, float amount) {
		if(content.isEmpty()) return true;
		var keys = this.content.keySet().stream().filter(v -> getAsEquipment(v).map(EquipmentUpgradeItem::canBeDepleted).orElse(false));
		var picked = Utils.selectRandomWeighted(keys.toList(), k -> getAsEquipment(k).map((e) -> e.damageWeight() + this.equipment.getDamageChance(k)).orElse(0f));
		var dura = this.content.get(picked).getDamageValue() + Math.max(1, amount);
		var eq = getAsEquipment(picked).get();
		if(dura >= eq.maxDurability()) {
			if(owner instanceof Player) {
				((Player) owner).awardStat(Stats.ITEM_BROKEN.get(eq));
			}
			if(eq instanceof IOnUpgradeBreak ub)
				ub.onUpgradeBreak(owner, this.stack, getUpgradeItem(picked));
			this.broken.put(picked, this.content.remove(picked).getItem());
			if(this.content.isEmpty()) {
				return true;
			} else {
				var vsl = slot.getParent();
				if(vsl != null) {owner.broadcastBreakEvent(vsl);}
			}
		} else {
			this.content.get(picked).setDamageValue((int) dura);
		}
		return false;
	}

	public void appendTooltip(List<Component> tooltip) {
		if(!isComputed)
			computeEffects();
		var ctx = createContext(null, null, UpgradeActionContext.ItemContext.TOOL, AdvEquipmentSlot.DISPLAY);
		if(GreenResurgence.clientHelper.isShiftPressed())
			ctx.setShowExtra();
		ctx.setWeapon(stack);
		List<Component> subList = new ArrayList<>();
		combinedEffectsString.forEach((k, v) -> {
			var eff = EquipmentEffects.get(k);
			eff.ifPresent(p -> {
				p.addTooltips(ctx, AdvEquipmentSlot.DISPLAY, subList);
			});
		});
		if(!subList.isEmpty()) {
			TooltipHelper.appendUpgradeHeader(stack.getItem(), AdvEquipmentSlot.DISPLAY, ctx.context, tooltip);
			tooltip.addAll(subList);
		}
		if(!GreenResurgence.clientHelper.isShiftPressed()) {
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.press_shift").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
		} else {
			if(!broken.isEmpty()) {
				tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".tooltip.broken_parts").withStyle(ChatFormatting.RED));
				for(String s : broken.keySet()) {

					tooltip.add(Component.literal(" - ").append(Component.translatable("equipment.green_resurgence.gui." + s)).withStyle(ChatFormatting.LIGHT_PURPLE));
				}
			}
		}
	}

	@Override
	public void onTick(Entity parent, AdvEquipmentSlot slot) {
		if(!isComputed)
			computeEffects();
		if(needTicking) {
			UpgradeActionContext ctx;
			if(parent instanceof Player pl) {
				ctx = createContext(pl, null, UpgradeActionContext.ItemContext.TOOL, slot);
			} else {
				ctx = new UpgradeGroundActionContext(parent, UpgradeActionContext.ItemContext.TOOL).setLevels(combinedEffectsString);
			}
			combinedEffects.forEach((k, v) -> {
				k.onInteraction(ctx, slot, IEquipmentUpgrade.InteractType.TICK);
			});
		}
	}

	public Tuple<Integer, Integer> getDurabilityAndMax() {
		var ls = this.content.keySet().stream().filter(v -> getAsEquipment(v).map(EquipmentUpgradeItem::canBeDepleted).orElse(false)).toList();
		var act = 0;
		var max = 0;
		for(var k : ls) {
			max += getAsEquipment(k).get().maxDurability();
			act += content.get(k).getDamageValue();
		}
		for(var k : this.broken.keySet()) {
			var v = this.broken.get(k);
			if(v instanceof EquipmentUpgradeItem up) {
				max += up.maxDurability();
				act += up.maxDurability();
			}
		}
		return new Tuple<>(act, max);
	}

	public float getDurabilityProgress() {
		var p = getDurabilityAndMax();
		if(p.getB() == 0)
			return 1;
		return 1f - ((float) p.getA() / (float) p.getB());
	}

}
