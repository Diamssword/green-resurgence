package com.diamssword.greenresurgence.items.cosmetics;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.containers.player.HoloStyle;
import com.diamssword.greenresurgence.datagen.LangGenerator;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class HoloStyleFloppy extends Item {

	private static final BiConsumer<Item, CreativeModeTab.Output> generator = (i, e) -> {
		if(i instanceof HoloStyleEditableFloppy) {
			e.accept(new ItemStack(i));
		} else {
			HoloStyles.getKeys().forEach(c -> {
				var st = new ItemStack(i, 1);
				st.getOrCreateTag().putString("style", c);
				e.accept(st);
			});
		}
	};

	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		var style = getHoloStyle(stack);
		for(String key : HoloStyle.KEYS) {
			var st = LangGenerator.autoLocalizeString(key.replace("Color", ""));
			tooltip.add(Component.literal(st + ": ").append(Component.literal("#" + String.format("%08X", style.getFromKey(key).solid())).setStyle(Style.EMPTY.withColor(style.getFromKey(key).solid()))));
		}
		super.appendHoverText(stack, world, tooltip, context);
	}

	public HoloStyleFloppy() {
		super(new OwoItemSettings().group(MItems.GROUP).tab(1).stackGenerator(generator).maxCount(1));
	}

	public HoloStyle getHoloStyle(ItemStack stack) {
		var nbt = stack.getTag();
		if(nbt != null && nbt.contains("style")) {
			return HoloStyles.get(nbt.getString("style"));
		}
		return HoloStyles.DEFAULT;
	}

	@Override
	public ItemStack getDefaultInstance() {
		var st = super.getDefaultInstance();
		var ls = HoloStyles.getKeys().stream().toList();
		st.getOrCreateTag().putString("style", ls.get((int) (Math.random() * ls.size())));
		return st;
	}

	@Override
	public Component getName(ItemStack stack) {
		var n = super.getDescriptionId(stack);
		var nbt = stack.getTag();
		if(nbt != null && nbt.contains("style")) {
			return Component.translatable(n, LangGenerator.autoLocalizeString(nbt.getString("style")));
		}
		return Component.translatable(n, "");

	}

	public int getColor(ItemStack stack, int i) {
		if(i < 1 || i > 3)
			return 0xffffffff;
		var style = getHoloStyle(stack);
		if(style != null) {
			return switch(i) {

				case 2 -> style.getSecondaryColor().solid();
				case 3 -> style.getHightlightColor().solid();
				default -> style.getMainColor().solid();
			};
		}
		return 0;
	}
}
