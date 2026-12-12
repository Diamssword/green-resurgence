package com.diamssword.greenresurgence.gui.animation;

import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import net.minecraft.util.Mth;
import software.bernie.geckolib.core.animation.EasingType;

/**
 * Normalized curve used by the segments of an {@link ItemAnimation}.
 *
 * <p>The built-in curves are GeckoLib's {@link EasingType} (a required dependency already), so HUD
 * animations and keyframe animations share the same vocabulary. A custom curve is just a lambda:
 * {@code Easing custom = t -> t * t;}.
 *
 * <p>Arguments are clamped to {@code 0..1} before the curve is applied. Curves that need an
 * argument in GeckoLib (catmull-rom) are not supported here; build those with
 * {@link #of(Double2DoubleFunction)} instead.
 */
@FunctionalInterface
public interface Easing {
	Easing LINEAR = of(EasingType.LINEAR);
	Easing STEP = of(EasingType.STEP);

	Easing EASE_IN_SINE = of(EasingType.EASE_IN_SINE);
	Easing EASE_OUT_SINE = of(EasingType.EASE_OUT_SINE);
	Easing EASE_IN_OUT_SINE = of(EasingType.EASE_IN_OUT_SINE);

	Easing EASE_IN_QUAD = of(EasingType.EASE_IN_QUAD);
	Easing EASE_OUT_QUAD = of(EasingType.EASE_OUT_QUAD);
	Easing EASE_IN_OUT_QUAD = of(EasingType.EASE_IN_OUT_QUAD);

	Easing EASE_IN_CUBIC = of(EasingType.EASE_IN_CUBIC);
	Easing EASE_OUT_CUBIC = of(EasingType.EASE_OUT_CUBIC);
	Easing EASE_IN_OUT_CUBIC = of(EasingType.EASE_IN_OUT_CUBIC);

	Easing EASE_IN_QUART = of(EasingType.EASE_IN_QUART);
	Easing EASE_OUT_QUART = of(EasingType.EASE_OUT_QUART);
	Easing EASE_IN_OUT_QUART = of(EasingType.EASE_IN_OUT_QUART);

	Easing EASE_IN_QUINT = of(EasingType.EASE_IN_QUINT);
	Easing EASE_OUT_QUINT = of(EasingType.EASE_OUT_QUINT);
	Easing EASE_IN_OUT_QUINT = of(EasingType.EASE_IN_OUT_QUINT);

	Easing EASE_IN_EXPO = of(EasingType.EASE_IN_EXPO);
	Easing EASE_OUT_EXPO = of(EasingType.EASE_OUT_EXPO);
	Easing EASE_IN_OUT_EXPO = of(EasingType.EASE_IN_OUT_EXPO);

	Easing EASE_IN_CIRC = of(EasingType.EASE_IN_CIRC);
	Easing EASE_OUT_CIRC = of(EasingType.EASE_OUT_CIRC);
	Easing EASE_IN_OUT_CIRC = of(EasingType.EASE_IN_OUT_CIRC);

	Easing EASE_IN_BACK = of(EasingType.EASE_IN_BACK);
	Easing EASE_OUT_BACK = of(EasingType.EASE_OUT_BACK);
	Easing EASE_IN_OUT_BACK = of(EasingType.EASE_IN_OUT_BACK);

	Easing EASE_IN_ELASTIC = of(EasingType.EASE_IN_ELASTIC);
	Easing EASE_OUT_ELASTIC = of(EasingType.EASE_OUT_ELASTIC);
	Easing EASE_IN_OUT_ELASTIC = of(EasingType.EASE_IN_OUT_ELASTIC);

	Easing EASE_IN_BOUNCE = of(EasingType.EASE_IN_BOUNCE);
	Easing EASE_OUT_BOUNCE = of(EasingType.EASE_OUT_BOUNCE);
	Easing EASE_IN_OUT_BOUNCE = of(EasingType.EASE_IN_OUT_BOUNCE);
	Easing BELL = t -> (float) Math.sin(Math.PI * t);

	/**
	 * @param t progress through a segment, already clamped between {@code 0} and {@code 1}
	 */
	float apply(float t);

	static Easing of(EasingType type) {
		return of(type.buildTransformer(null));
	}

	static Easing of(Double2DoubleFunction curve) {
		return t -> (float) curve.get(Mth.clamp(t, 0f, 1f));
	}
}
