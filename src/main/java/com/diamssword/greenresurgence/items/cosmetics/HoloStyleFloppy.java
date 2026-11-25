package com.diamssword.greenresurgence.items.cosmetics;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.containers.player.HoloStyle;
import com.diamssword.greenresurgence.datagen.LangGenerator;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.minecraft.client.item.TooltipContext;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.BiConsumer;

public class HoloStyleFloppy extends Item {

	private static final BiConsumer<Item, ItemGroup.Entries> generator = (i, e) -> {
		if(i instanceof HoloStyleEditableFloppy) {
			e.add(new ItemStack(i));
		} else {
			HoloStyles.getKeys().forEach(c -> {
				var st = new ItemStack(i, 1);
				st.getOrCreateNbt().putString("style", c);
				e.add(st);
			});
		}
	};

	@Override
	public void appendTooltip(ItemStack stack, @Nullable World world, List<Text> tooltip, TooltipContext context) {
		var style = getHoloStyle(stack);
		for(String key : HoloStyle.KEYS) {
			var st = LangGenerator.autoLocalizeString(key.replace("Color", ""));
			tooltip.add(Text.literal(st + ": ").append(Text.literal("#" + String.format("%08X", style.getFromKey(key).solid())).setStyle(Style.EMPTY.withColor(style.getFromKey(key).solid()))));
		}
		super.appendTooltip(stack, world, tooltip, context);
	}

	public HoloStyleFloppy() {
		super(new OwoItemSettings().group(MItems.GROUP).tab(1).stackGenerator(generator).maxCount(1));
	}

	public HoloStyle getHoloStyle(ItemStack stack) {
		var nbt = stack.getNbt();
		if(nbt != null && nbt.contains("style")) {
			return HoloStyles.get(nbt.getString("style"));
		}
		return HoloStyles.DEFAULT;
	}

	@Override
	public ItemStack getDefaultStack() {
		var st = super.getDefaultStack();
		var ls = HoloStyles.getKeys().stream().toList();
		st.getOrCreateNbt().putString("style", ls.get((int) (Math.random() * ls.size())));
		return st;
	}

	@Override
	public Text getName(ItemStack stack) {
		var n = super.getTranslationKey(stack);
		var nbt = stack.getNbt();
		if(nbt != null && nbt.contains("style")) {
			return Text.translatable(n, LangGenerator.autoLocalizeString(nbt.getString("style")));
		}
		return Text.translatable(n, "");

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
