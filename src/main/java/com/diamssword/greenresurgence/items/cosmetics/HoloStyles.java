package com.diamssword.greenresurgence.items.cosmetics;

import com.diamssword.greenresurgence.containers.player.HoloStyle;
import com.diamssword.greenresurgence.utils.ColorUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class HoloStyles {
	private static Map<String, HoloStyle> styles = new HashMap<>();
	public static HoloStyle DEFAULT = new HoloStyle(ColorUtils.GREEN, ColorUtils.GRAY_GREEN, ColorUtils.ORANGE, ColorUtils.WHITE, 0xA0, 0x70);
	//public static String DEFAULT_ID = make("default", DEFAULT);
	public static String RED_WINE = make("red_wine", "mainColor:FF5C1025;secondaryColor:FF351521;highlightColor:FFF2C879;textColor:FFF0DDE2;baseAlpha:160;bgAlpha:112");
	public static String WHALE = make("whale", "mainColor:FF183B50;secondaryColor:FF243C46;highlightColor:FF65D6C5;textColor:FFE5E5E5;baseAlpha:200;bgAlpha:150");
	public static String MATRICE = make("matrice", "mainColor:FF102B19;secondaryColor:FF1B3824;highlightColor:FF39FF14;textColor:FFE0F5E5;baseAlpha:200;bgAlpha:150");
	public static String VESUVE = make("vesuve", "mainColor:FF351713;secondaryColor:FF54251B;highlightColor:FFBB7D25;textColor:FFFFE8D6;baseAlpha:200;bgAlpha:150");
	public static String CHALK = make("chalk", "mainColor:FFFAFAF8;secondaryColor:FFD7D7D7;highlightColor:FF757575;textColor:FF718C80;baseAlpha:200;bgAlpha:160");
	public static String PINK_PASTEL = make("pink_pastel", "mainColor:FFD0B8D0;secondaryColor:FFB49CBF;highlightColor:FF8F526F;textColor:FF302033;baseAlpha:200;bgAlpha:150");
	public static String SOMBRE_ORANGE = make("sombre_orange", "mainColor:FF151515;secondaryColor:FF242424;highlightColor:FFFFC247;textColor:FFDB7130;baseAlpha:240;bgAlpha:200");
	//public static String  = make("", "");


	public static Set<String> getKeys() {
		return styles.keySet();
	}

	public static HoloStyle get(String styleId) {
		return styles.getOrDefault(styleId, DEFAULT);
	}

	private static String make(String id, HoloStyle style) {
		styles.put(id, style);
		return id;
	}

	private static String make(String id, int main, int secondary, int highlight, int text) {
		return make(id, new HoloStyle(main, secondary, highlight, text, DEFAULT.getBaseAlphaAlpha(), DEFAULT.getBaseAlphaAlpha()));
	}

	private static String make(String id, String stringified) {

		styles.put(id, HoloStyle.fromString(stringified));
		return id;
	}
}
