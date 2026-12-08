package com.diamssword.greenresurgence.items.materials;

import com.diamssword.greenresurgence.GreenResurgence;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class MaterialItem extends Item {
	public final int tier;
	public final String id;
	public final String material;
	private static ChatFormatting[] tiersClrs = new ChatFormatting[]{
			ChatFormatting.GRAY,
			ChatFormatting.DARK_GREEN,
			ChatFormatting.BLUE,
			ChatFormatting.GOLD,
			ChatFormatting.DARK_RED
	};

	public MaterialItem(Properties settings, int tier, String id, String material) {
		super(settings);
		this.tier = tier;
		this.id = id;
		this.material = material;

	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.translatable(this.getDescriptionId(stack)).withStyle(tiersClrs[Math.max(1, Math.min(tier, tiersClrs.length)) - 1]);
	}

	@Override
	public Component getDescription() {
		return Component.translatable(this.getDescriptionId()).withStyle(tiersClrs[Math.max(1, Math.min(tier, tiersClrs.length)) - 1]);
	}

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		MutableComponent tierL = Component.translatable("materials.tier." + tier).withStyle(ChatFormatting.BOLD, tiersClrs[Math.max(1, Math.min(tier, tiersClrs.length)) - 1]);
		// tierL.append(" (").append(Text.translatable("desc."+ GreenResurgence.ID+".materials.tier."+tier+"."+material)).append(")");
		//tooltip.add(tierL);

		tooltip.add(Component.translatable("desc." + GreenResurgence.ID + ".material_" + material + "_" + id).withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));
	}
}
