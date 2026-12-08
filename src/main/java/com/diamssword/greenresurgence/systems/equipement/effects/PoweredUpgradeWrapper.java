package com.diamssword.greenresurgence.systems.equipement.effects;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.equipement.AdvEquipmentSlot;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentEffect;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentUpgrade;
import com.diamssword.greenresurgence.systems.equipement.UpgradeActionContext;
import com.google.common.collect.Multimap;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class PoweredUpgradeWrapper implements IEquipmentEffect {
	private final IEquipmentEffect wrapped;

	public PoweredUpgradeWrapper(IEquipmentEffect wrapped) {
		this.wrapped = wrapped;
	}

	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {
		if(ctx.isPowered() || slot == AdvEquipmentSlot.DISPLAY) {
			this.wrapped.getAttributeModifiers(map, slot, ctx);
		}
	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {
		if(ctx.isPowered()) {
			wrapped.onInteraction(ctx, slot, interaction);
		}
	}

	@Override
	public void addTooltips(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {
		var ls1 = new ArrayList<Component>();
		if(wrapped instanceof SimpleAttributeEffect atf && atf.attribute == Attributes.ATTACK_DAMAGE) {
			var ex = ctx.needShowExtra();
			ctx = new UpgradeActionContext(ctx.getLivingSource(), ctx.getTarget(), UpgradeActionContext.ItemContext.UPGRADE, ctx.isMainSlot()).setLevels(ctx.getLevels()).setPowered(ctx.isPowered());
			if(ex)
				ctx.setShowExtra();

		}
		UpgradeActionContext finalCtx = ctx;
		wrapped.addTooltips(finalCtx, slot, ls1);
		ls1.forEach(l -> {
			tooltip.add(Component.translatable("equipment." + GreenResurgence.ID + ".upgrade.tooltip.powered_wrapper").withStyle(finalCtx.isPowered() ? ChatFormatting.GREEN : ChatFormatting.RED).append(l));
		});
	}
}
