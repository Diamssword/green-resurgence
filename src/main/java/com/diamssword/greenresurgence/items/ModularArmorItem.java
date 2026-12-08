package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.systems.equipement.*;
import com.google.common.collect.Multimap;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Equipable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.Nullable;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class ModularArmorItem extends Item implements Equipable, FabricItem, GeoItem, IEquipementItem {
	public static final RawAnimation IDLE = RawAnimation.begin().thenLoop("idle");
	public static final RawAnimation FULL = RawAnimation.begin().thenLoop("full");
	public static final DispenseItemBehavior DISPENSER_BEHAVIOR = new DefaultDispenseItemBehavior() {
		protected ItemStack execute(BlockSource pointer, ItemStack stack) {
			return ArmorItem.dispenseArmor(pointer, stack) ? stack : super.execute(pointer, stack);
		}
	};
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	private final Supplier<Object> renderProvider = GeoItem.makeRenderer(this);
	public static Supplier<Object> ProviderFunction;

	protected final ArmorItem.Type type;
	public final String category;
	public final String subCategory;
	protected Map<String, EffectLevel> baseUpgrades = new HashMap<>();
	private static final BiConsumer<Item, CreativeModeTab.Output> generator = (i, e) -> {

		var st = i.getDefaultInstance();
		var skin = EquipmentSkins.getDefault(i);
		skin.ifPresent(s -> st.getOrCreateTag().putString("skin", s));
		e.accept(st);
	};

	public ModularArmorItem(String category, String subCategory, ArmorItem.Type type) {
		super(new OwoItemSettings().maxCount(1).group(MItems.GROUP).tab(2).stackGenerator(generator));
		this.type = type;
		this.category = category;
		this.subCategory = subCategory;
		DispenserBlock.registerBehavior(this, DISPENSER_BEHAVIOR);
	}

	public ModularArmorItem(String category, String subCategory, ArmorItem.Type type, Map<String, EffectLevel> baseEffects) {
		super(new OwoItemSettings().maxCount(1).group(MItems.GROUP).tab(2).stackGenerator(generator));
		;
		this.type = type;
		this.category = category;
		this.subCategory = subCategory;
		this.baseUpgrades = baseEffects;
		DispenserBlock.registerBehavior(this, DISPENSER_BEHAVIOR);
	}


	/*	public ModularArmorItem(ArmorMaterial material, ArmorItem.Type type, Item.Settings settings) {
			super(settings.maxDamageIfAbsent(material.getDurability(type)));
			this.material = material;
			this.type = type;
			this.protection = material.getProtection(type);
			this.toughness = material.getToughness();
			this.knockbackResistance = material.getKnockbackResistance();
			DispenserBlock.registerBehavior(this, DISPENSER_BEHAVIOR);
			ImmutableMultimap.Builder<EntityAttribute, EntityAttributeModifier> builder = ImmutableMultimap.builder();
			UUID uUID = (UUID) MODIFIERS.get(type);
			builder.put(EntityAttributes.GENERIC_ARMOR, new EntityAttributeModifier(uUID, "Armor modifier", (double) this.protection, EntityAttributeModifier.Operation.ADDITION));
			builder.put(EntityAttributes.GENERIC_ARMOR_TOUGHNESS, new EntityAttributeModifier(uUID, "Armor toughness", (double) this.toughness, EntityAttributeModifier.Operation.ADDITION));
			if(material == ArmorMaterials.NETHERITE) {
				builder.put(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, new EntityAttributeModifier(uUID, "Armor knockback resistance", (double) this.knockbackResistance, EntityAttributeModifier.Operation.ADDITION));
			}

			this.attributeModifiers = builder.build();
		}
	*/
	public ArmorItem.Type getType() {
		return this.type;
	}

	public boolean isValidRepairItem(ItemStack stack, ItemStack ingredient) {
		return false;//this.material.getRepairIngredient().test(ingredient) || super.canRepair(stack, ingredient);
	}

	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		return this.swapWithEquipmentSlot(this, world, user, hand);
	}

	public EquipmentSlot getEquipmentSlot() {
		return this.type.getSlot();
	}

	public SoundEvent getEquipSound() {
		return SoundEvents.ARMOR_EQUIP_IRON;
	}

	@Override
	public Multimap<Attribute, AttributeModifier> getAttributeModifiers(ItemStack stack, EquipmentSlot slot) {
		return getEquipmentStack(stack).getAttributeModifiers(AdvEquipmentSlot.fromVanilla(slot), null);
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		getEquipmentStack(stack).appendTooltip(tooltip);

		if(context.isAdvanced()) {
			var pair = getEquipmentStack(stack).getDurabilityAndMax();
			tooltip.add(Component.translatable("item.durability", pair.getB() - pair.getA(), pair.getB()));

		}
	}

	public Map<String, EffectLevel> getBaseUpgrades() {
		return baseUpgrades;
	}


	@Override
	public IUpgradableEquipment createEquipmentInstance(ItemStack stack) {
		return new StackBasedEquipment(category, subCategory, stack, getBaseUpgrades());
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
	public void createRenderer(Consumer<Object> consumer) {
		consumer.accept(ProviderFunction.get());
	}

	@Override
	public Supplier<Object> getRenderProvider() {
		return this.renderProvider;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
		controllers.add(new AnimationController<>(this, 20, state -> {
			// Apply our generic idle animation.
			// Whether it plays or not is decided down below.
			state.getController().setAnimation(IDLE);

			// Let's gather some data from the state to use below
			// This is the entity that is currently wearing/holding the item
			Entity entity = state.getData(DataTickets.ENTITY);
			if(entity == null)
				return PlayState.STOP;
			// We'll just have ArmorStands always animate, so we can return here
			if(entity instanceof ArmorStand)
				return PlayState.CONTINUE;

			var count = 0;
			for(ItemStack stack : entity.getArmorSlots()) {
				// We can stop immediately if any of the slots are empty
				if(!stack.isEmpty() && (stack.getItem() instanceof ModularArmorItem))
					count++;
			}
			if(count > 3)
				state.getController().setAnimation(FULL);

			// Play the animation if the full set is being worn, otherwise stop
			return PlayState.CONTINUE;
		}));
	}

	public void onWearerDamaged(ItemStack stack, LivingEntity owner, DamageSource source, float amount) {
		var equipment = getEquipmentStack(stack);
		var sl = AdvEquipmentSlot.fromVanilla(this.getEquipmentSlot());
		if(owner instanceof Player pl)
			equipment.onInteraction(pl, sl, IEquipmentUpgrade.InteractType.ATTACKED, source.getEntity() != null ? new EntityHitResult(source.getEntity()) : null);
		var broken = equipment.onToolDamage(owner, sl, amount);
		if(broken) {
			owner.broadcastBreakEvent(EquipmentSlot.MAINHAND);
			Item item = stack.getItem();
			stack.shrink(1);
			if(owner instanceof Player) {
				((Player) owner).awardStat(Stats.ITEM_BROKEN.get(item));
			}
			stack.setDamageValue(0);
		} else
			equipment.save();
	}

	@Override
	public ItemStack getDefaultInstance() {
		ItemStack stack = new ItemStack(this);
		stack.hideTooltipPart(ItemStack.TooltipPart.MODIFIERS);
		return stack;
	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return this.cache;
	}

}
