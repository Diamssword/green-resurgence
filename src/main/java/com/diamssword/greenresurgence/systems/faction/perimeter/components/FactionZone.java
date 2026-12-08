package com.diamssword.greenresurgence.systems.faction.perimeter.components;

import com.diamssword.greenresurgence.systems.faction.perimeter.FactionArea;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import org.jetbrains.annotations.Nullable;

public class FactionZone {
	private final FactionGuild owner;
	private final BoundingBox bounds;
	private boolean isMainZone = false;
	private @Nullable FactionArea area;

	public FactionZone(FactionGuild owner, BoundingBox bounds) {
		this.bounds = bounds;
		this.owner = owner;

	}

	public FactionZone(FactionGuild owner, BlockPos pos, int size) {
		this.bounds = new BoundingBox(pos).inflatedBy(size);
		this.owner = owner;

	}

	public FactionZone(FactionGuild owner, CompoundTag tag) {
		this.bounds = BoundFromArray(tag.getIntArray("bounds"));
		this.isMainZone = tag.getBoolean("isMainZone");
		this.owner = owner;

	}

	public FactionZone setArea(FactionArea area) {
		this.area = area;
		return this;
	}

	public boolean isMainZone() {
		return isMainZone;
	}

	public void setMainZone(boolean mainZone) {
		isMainZone = mainZone;
	}

	public boolean isIn(Vec3i pos) {
		return bounds.isInside(pos);
	}

	public void writeNbt(CompoundTag tag) {
		tag.putIntArray("bounds", this.boundsToArray());
		tag.putBoolean("isMainZone", isMainZone);
	}

	public BoundingBox getBounds() {
		return bounds;
	}

	public BlockPos getCenter() {
		return bounds.getCenter();
	}

	public boolean fullyContainsBox(BoundingBox other) {
		var b = getBounds();
		return b.minX() <= other.minX() && b.minY() <= other.minY() && b.minZ() <= other.minZ() &&
				b.maxX() >= other.maxX() && b.maxY() >= other.maxY() && b.maxZ() >= other.maxZ();
	}

	public int[] boundsToArray() {
		return new int[]{bounds.minX(), bounds.minY(), bounds.minZ(), bounds.maxX(), bounds.maxY(), bounds.maxZ()};
	}

	public FactionGuild getOwner() {
		return owner;
	}

	@Nullable
	public FactionArea getArea() {
		return area;
	}

	public static BoundingBox BoundFromArray(int[] arr) {
		return new BoundingBox(arr[0], arr[1], arr[2], arr[3], arr[4], arr[5]);
	}
}
