package com.diamssword.greenresurgence.utils;

import org.joml.Vector3f;
import org.joml.Vector4f;

import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.AABB;

public class Utils {

	public static UUID parseUUID(String uuid) {
		if(uuid.contains("-")) {return UUID.fromString(uuid);}
		return UUID.fromString(uuid.replaceFirst("(\\p{XDigit}{8})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}{4})(\\p{XDigit}+)", "$1-$2-$3-$4-$5"));
	}

	public static String UUIDToString(UUID uuid) {
		return uuid.toString().replaceAll("-", "");
	}

	public static boolean arrayContains(String[] array, String text) {
		for(String s : array) {
			if(s.equals(text))
				return true;
		}
		return false;
	}

	public static <T> T selectRandomWeighted(List<T> items, java.util.function.Function<T, Float> weightFunction) {
		float totalWeight = 0f;

		for(T item : items) {
			totalWeight += weightFunction.apply(item);
		}

		if(totalWeight == 0) return null; // Handle case where all weights are zero

		float random = new Random().nextFloat() * totalWeight;

		float cumulativeWeight = 0f;
		for(T item : items) {
			cumulativeWeight += weightFunction.apply(item);
			if(random <= cumulativeWeight) {
				return item;
			}
		}

		return null; // Fallback, should not happen unless due to rounding
	}

	public static CompoundTag vecToNBT(Vector3f vec) {
		var tag = new CompoundTag();
		tag.putFloat("x", vec.x);
		tag.putFloat("y", vec.y);
		tag.putFloat("z", vec.z);
		return tag;
	}

	public static CompoundTag vec4ToNBT(Vector4f vec) {
		var tag = new CompoundTag();
		tag.putFloat("x", vec.x);
		tag.putFloat("y", vec.y);
		tag.putFloat("z", vec.z);
		tag.putFloat("w", vec.w);
		return tag;
	}

	public static Vector4f vec4FromNBT(CompoundTag tag) {
		return new Vector4f(tag.getFloat("x"), tag.getFloat("y"), tag.getFloat("z"), tag.getFloat("w"));
	}

	public static Vector3f vecFromNBT(CompoundTag tag) {
		return new Vector3f(tag.getFloat("x"), tag.getFloat("y"), tag.getFloat("z"));
	}

	public static CompoundTag boxToNBT(AABB box) {
		var tag = new CompoundTag();
		tag.putDouble("x1", box.minX);
		tag.putDouble("y1", box.minY);
		tag.putDouble("z1", box.minZ);
		tag.putDouble("x2", box.maxX);
		tag.putDouble("y2", box.maxY);
		tag.putDouble("z2", box.maxZ);
		return tag;
	}

	public static AABB boxFromNBT(CompoundTag box) {
		return new AABB(box.getDouble("x1"), box.getDouble("y1"), box.getDouble("z1"), box.getDouble("x2"), box.getDouble("y2"), box.getDouble("z2"));
	}

	/**
	 * return a float between [0,1), same string will always return same result.
	 */
	public static float StringToFloat(String value) {
		int hash = value.hashCode();

		// Convert to a deterministic value in [0, 1)
		return (hash & 0x7fffffff) / (float) Integer.MAX_VALUE;
	}
}
