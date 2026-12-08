package com.diamssword.greenresurgence.systems.equipement.effects;

import com.diamssword.greenresurgence.systems.equipement.AdvEquipmentSlot;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentEffect;
import com.diamssword.greenresurgence.systems.equipement.IEquipmentUpgrade;
import com.diamssword.greenresurgence.systems.equipement.UpgradeActionContext;
import com.diamssword.greenresurgence.systems.equipement.utils.TooltipHelper;
import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;

public class RadiusEffect implements IEquipmentEffect {
	private final MobEffect effect;
	private final float radius;
	private final String id;
	private boolean mainOnly = false;

	public RadiusEffect(String id, MobEffect effect, float radius) {
		this.effect = effect;
		this.radius = radius;
		this.id = id;
	}

	public RadiusEffect workOnMainHandOnly() {
		mainOnly = true;
		return this;
	}

	@Override
	public boolean needTicking() {
		return true;
	}

	@Override
	public void getAttributeModifiers(Multimap<Attribute, AttributeModifier> map, AdvEquipmentSlot slot, UpgradeActionContext ctx) {

	}

	@Override
	public void onInteraction(UpgradeActionContext ctx, AdvEquipmentSlot slot, IEquipmentUpgrade.InteractType interaction) {
		if(interaction == IEquipmentUpgrade.InteractType.TICK && (!mainOnly || ctx.isMainSlot())) {
			var m = ctx.getLevel(id).getLevel();
			getPlayers(ctx.getPlayerSource(), radius).forEach(p -> {
				p.addEffect(new MobEffectInstance(effect, 80, (int) m, true, false));
			});
		}
	}

	public List<Player> getPlayers(Player source, float radius) {
		List<Player> list = Lists.<Player>newArrayList();

		for(Player playerEntity : source.level().players()) {
			if(playerEntity != source) {
				if(playerEntity.distanceTo(source) <= radius) {
					list.add(playerEntity);
				}
			}

		}
		return list;
	}

	@Override
	public void addTooltips(UpgradeActionContext ctx, AdvEquipmentSlot slot, List<Component> tooltip) {
		if(slot == AdvEquipmentSlot.MAINHAND || slot == AdvEquipmentSlot.DISPLAY) {
			if(ctx.getLevel(id).getLevel() > 0) {
				tooltip.add(TooltipHelper.tooltipEffectWithExtra("radius_effect." + id, ctx.needShowExtra(), TooltipHelper.formatlevel(ctx.getLevel(id).getLevel() + 1), TooltipHelper.formatlevel(ctx.getLevel(id).getLevel() + 1), TooltipHelper.formatlevel(radius)).withStyle(ChatFormatting.LIGHT_PURPLE));
			}
		}
	}
}
