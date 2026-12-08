package com.diamssword.greenresurgence.items.equipment.upgrades;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.systems.equipement.EquipmentSkins;
import com.diamssword.greenresurgence.systems.equipement.Equipments;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentDef;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class EquipmentSkinItem extends EquipmentUpgradeItem implements GeoItem {
	private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
	public static Function<Boolean, Object> ProviderFunction;
	private final Supplier<Object> renderProvider = GeoItem.makeRenderer(this);

	private static final BiConsumer<Item, CreativeModeTab.Output> generator = (i, e) -> {
		EquipmentSkins.skins.keySet().forEach(c -> {
			var st = new ItemStack(i, 1);
			st.getOrCreateTag().putString("skin", c);
			e.accept(st);
		});
	};

	@Override
	public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
		var skin = getSkin(stack);
		if(!skin.isBlank())
			return Optional.of(new EquipmentSkinTooltipData(skin));
		return super.getTooltipImage(stack);
	}

	public EquipmentSkinItem() {
		super(new OwoItemSettings().maxCount(8).group(MItems.GROUP).tab(2).stackGenerator(generator), "", Equipments.P_SKIN, 0, 0);
	}

	public static String getSkin(ItemStack stack) {
		if(stack.hasTag()) {
			return stack.getTag().getString("skin");
		}
		return "";
	}

	@Override
	public boolean canBeApplied(IEquipmentDef equipment, ItemStack stack) {
		var eq = EquipmentSkins.get(this.getSkin(stack), equipment.getEquipmentItem());
		return eq.isPresent();
	}

	@Override
	public Component getName(ItemStack stack) {
		String skin = getSkin(stack);
		if(skin.isEmpty()) {
			skin = "empty";
		}
		return Component.translatable(this.getDescriptionId(stack)).append(Component.literal(" (")).append(Component.translatable(Util.makeDescriptionId("skin", GreenResurgence.asRessource(skin)))).append(Component.literal(")"));
	}

	@Override
	public void createRenderer(Consumer<Object> consumer) {
		consumer.accept(ProviderFunction.apply(false));
	}

	@Override
	public Supplier<Object> getRenderProvider() {
		return renderProvider;
	}

	@Override
	public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

	}

	@Override
	public AnimatableInstanceCache getAnimatableInstanceCache() {
		return cache;
	}
}
