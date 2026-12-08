package com.diamssword.greenresurgence.containers.player;

import com.diamssword.greenresurgence.utils.ColorUtils;
import net.minecraft.nbt.CompoundTag;

public class HoloStyle {
	private final int bgAlpha;
	private final int baseAlpha;
	private final int mainColor;
	private final int secondaryColor;
	private final int highlightColor;
	private final int textColor;
	public static final String KEY_MAIN = "mainColor";
	public static final String KEY_SECONDARY = "secondaryColor";
	public static final String KEY_HIGHTLIGHT = "highlightColor";
	public static final String KEY_TEXT = "textColor";
	public static final String[] KEYS = new String[]{KEY_MAIN, KEY_SECONDARY, KEY_HIGHTLIGHT, KEY_TEXT};

	public HoloStyle(int mainColor, int secondaryColor, int highlightColor, int textColor, int baseAlpha, int bgAlpha) {
		this.baseAlpha = baseAlpha;
		this.bgAlpha = bgAlpha;
		this.mainColor = mainColor;
		this.secondaryColor = secondaryColor;
		this.highlightColor = highlightColor;
		this.textColor = textColor;
	}

	public HoloStyle copyWithAlphas(int baseAlpha, int bgAlpha) {

		return new HoloStyle(this.mainColor, this.secondaryColor, this.highlightColor, this.textColor, baseAlpha, bgAlpha);
	}

	public HoloStyle copy() {
		return new HoloStyle(mainColor, secondaryColor, highlightColor, textColor, baseAlpha, bgAlpha);
	}

	public HoloStyle copyWith(String changeKey, int color) {
		var cols = new int[]{mainColor, secondaryColor, highlightColor, textColor};

		for(int i = 0; i < KEYS.length; i++) {
			if(KEYS[i].equals(changeKey))
				cols[i] = color;

		}
		return new HoloStyle(cols[0], cols[1], cols[2], cols[3], baseAlpha, bgAlpha);
	}

	public HoloColor getFromKey(String key) {
		var col = switch(key) {
			case KEY_SECONDARY -> this.secondaryColor;
			case KEY_HIGHTLIGHT -> this.highlightColor;
			case KEY_TEXT -> this.textColor;
			default -> this.mainColor;
		};
		return new HoloColor(this, col);
	}

	public CompoundTag toNBT() {
		var t = new CompoundTag();
		t.putInt("bgAlpha", bgAlpha);
		t.putInt("baseAlpha", baseAlpha);
		t.putInt(KEY_MAIN, mainColor);
		t.putInt(KEY_SECONDARY, secondaryColor);
		t.putInt(KEY_HIGHTLIGHT, highlightColor);
		t.putInt(KEY_TEXT, textColor);
		return t;
	}

	private static int getNbtColorOr(CompoundTag tag, String key, int defaut) {
		if(tag.contains(key)) {
			var v = tag.getInt(key);

			return v;
		}
		return defaut;
	}

	public static HoloStyle fromNBT(CompoundTag tag) {
		var bgAlpha = getNbtColorOr(tag, "bgAlpha", 0x70);
		var baseAlpha = getNbtColorOr(tag, "baseAlpha", 0xA0);
		var mainColor = getNbtColorOr(tag, KEY_MAIN, ColorUtils.GREEN);
		var secondaryColor = getNbtColorOr(tag, KEY_SECONDARY, ColorUtils.GRAY_GREEN);
		var highlightColor = getNbtColorOr(tag, KEY_HIGHTLIGHT, ColorUtils.ORANGE);
		var textColor = getNbtColorOr(tag, KEY_TEXT, ColorUtils.WHITE);
		return new HoloStyle(mainColor, secondaryColor, highlightColor, textColor, baseAlpha, bgAlpha);
	}

	public static HoloStyle fromString(String stringified) {
		var parts = stringified.split(";");
		var style = fromNBT(new CompoundTag());
		for(String part : parts) {
			try {
				var kv = part.split(":");
				if(kv.length >= 2) {
					if(!kv[0].endsWith("Alpha")) {
						style = style.copyWith(kv[0], (int) Long.parseLong(kv[1], 16));
					} else {
						if(kv[0].startsWith("base"))
							style.copyWithAlphas(Integer.parseInt(kv[1]), style.getBackgroundAlpha());
						else
							style.copyWithAlphas(style.getBaseAlphaAlpha(), Integer.parseInt(kv[1]));
					}
				}
			} catch(Exception e) {
				e.printStackTrace();
			}
		}
		return style;
	}

	public String toString() {
		var builder = new StringBuilder();
		for(String key : HoloStyle.KEYS) {
			builder.append(key).append(":").append(String.format("%08X", this.getFromKey(key).solid())).append(";");
		}
		builder.append("baseAlpha:").append(this.getBaseAlphaAlpha()).append(";bgAlpha:").append(this.getBackgroundAlpha());
		return builder.toString();
	}

	public int getBaseAlphaAlpha() {
		return baseAlpha;
	}

	public int getBackgroundAlpha() {
		return bgAlpha;
	}

	public HoloColor getSecondaryColor() {
		return new HoloColor(this, secondaryColor);
	}

	public HoloColor getHightlightColor() {
		return new HoloColor(this, highlightColor);
	}

	public HoloColor getTextColor() {
		return new HoloColor(this, textColor);
	}

	public HoloColor getMainColor() {
		return new HoloColor(this, mainColor);
	}

	public static class HoloColor {
		private final int solid;
		private final int border;
		private final int bg;

		public HoloColor(HoloStyle style, int color) {
			this.solid = ColorUtils.whithAlpha(color, 0xFF);
			this.bg = ColorUtils.whithAlpha(color, style.bgAlpha);
			this.border = ColorUtils.whithAlpha(color, style.baseAlpha);
		}

		public int border() {
			return border;
		}

		public int solid() {
			return solid;
		}

		public int background() {
			return bg;
		}

	}

}
