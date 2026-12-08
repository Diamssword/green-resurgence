/*
 * Copyright © 2024 LambdAurora <email@lambdaurora.dev>, Ambre Bertucci <ambre@akarys.me>
 *
 * This file is part of Illuminated.
 *
 * Licensed under the Lambda License. For more information,
 * see the LICENSE file.
 */

package com.diamssword.greenresurgence.dynamicLight;


import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.Vec2f;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Range;
import org.joml.Matrix3d;
import org.joml.Vector3d;

import java.util.ArrayList;

// To have an easier time with computation, we use two euclidean spaces:
// - World space: the usual Minecraft world space
// - Entity space: space around the entity, where the eye direction is along the -y axis, and the light cone is centered around (0, 0)
// We are able to convert between the two with a simple translation and rotation matrix (no scaling is required).

@Environment(EnvType.CLIENT)
public class FlashlightLightBehavior implements DynamicLightBehavior {
	private static final double EDGE_SOFTNESS_RATIO = 0.45;
	private static final double MIN_EDGE_SOFTNESS = 1.5;
	private static final double MAX_EDGE_SOFTNESS = 4.0;
	// Clear the soft edge by one block. Keeping this tight avoids scheduling ss
	// unnecessary neighbouring chunk rebuilds every tick.
	private static final double BOUNDS_MARGIN = MAX_EDGE_SOFTNESS / 2.0 + 1.0;

	// 2x2x2 samples per block. Averaging over the block volume stops the cone
	// edge from snapping between neighbouring block centers on slopes and
	// jagged terrain.
	private static final double SAMPLE_RADIUS = 0.5;
	private static final int SAMPLES = 8;

	// Broad radial falloff from the beam center. The depth-only attenuation can
	// make a slope facing the light brighter toward the cone rim, which reads
	// as a bright ring just inside the soft edge.
	private static final double RADIAL_FALLOFF = 0.6;

	private final Entity entity;
	private final float RADIUS = 8F;
	private final float DEPTH = 20F;
	private final float DISTANCE_DELTA = 3F;

	private double prevX;
	private double prevEyeY;
	private double prevZ;
	private float prevYaw;
	private float prevPitch;
	private int prevChunkX = Integer.MIN_VALUE;
	private int prevChunkY = Integer.MIN_VALUE;
	private int prevChunkZ = Integer.MIN_VALUE;
	private Matrix3d rotationMatrix;
	private Vec2f offset;
	private Matrix3d inverseRotationMatrix;

	public FlashlightLightBehavior(Entity entity) {
		this.entity = entity;
		this.offset = new Vec2f(-1f, 0);
		this.computeMatrices();
	}

	public FlashlightLightBehavior(Entity entity, Vec2f offset) {
		this.entity = entity;
		this.computeMatrices();
		this.offset = offset;
	}

	@Override
	public @Range(from = 0L, to = 15L) double lightAtPos(BlockPos pos, double falloffRatio) {
		double x = pos.getX() + 0.5;
		double y = pos.getY() + 0.5 + offset.y;
		double z = pos.getZ() + 0.5;

		Vector3d coord = this.worldToEntitySpace(new Vector3d(x, y, z));
		double light = 0.0;

		for(int sx = -1; sx <= 1; sx += 2) {
			for(int sy = -1; sy <= 1; sy += 2) {
				for(int sz = -1; sz <= 1; sz += 2) {
					double sampleX = coord.x() + sx * SAMPLE_RADIUS;
					double sampleY = coord.y() + sy * SAMPLE_RADIUS;
					double sampleZ = coord.z() + sz * SAMPLE_RADIUS;

					// The back part of the SDF cone is behind the eye; the old s
					// negative intensity suppressed it.
					double distance = DEPTH / 2.F - sampleY - DISTANCE_DELTA;
					if(distance <= 0.0)
						continue;

					double coneRadius = RADIUS * (0.5F - sampleY / DEPTH);
					double sdf = Math.min(
							coneRadius - Math.sqrt(sampleX * sampleX + sampleZ * sampleZ),
							DEPTH * 0.5F - Math.abs(sampleY)
					);

					// The cone edge used to fade over a single block, which reads as a
					// hard halo while moving. Use a wider penumbra that scales with the
					// local cone radius, centered on the original cone surface.
					double softness = clamp(
							coneRadius * EDGE_SOFTNESS_RATIO,
							MIN_EDGE_SOFTNESS,
							MAX_EDGE_SOFTNESS
					);
					double edge = smoothstep(0.5 + sdf / softness);
					double radial = Math.sqrt(sampleX * sampleX + sampleZ * sampleZ);
					double normalizedRadius = clamp(radial / Math.max(coneRadius, 1.0e-4), 0.0, 1.0);
					double radialFalloff = 1.0 - RADIAL_FALLOFF * normalizedRadius * normalizedRadius;
					double intensity = DEPTH / (distance * Math.sqrt(distance));
					light += edge * radialFalloff * Math.min(intensity * 15.F, 15.0);
				}
			}
		}

		return clamp(light / SAMPLES, 0.0, 15.0);
	}

	public static double clamp(double value, double min, double max) {
		if(!(min < max)) {
			if(Double.isNaN(min)) {
				throw new IllegalArgumentException("min is NaN");
			}

			if(Double.isNaN(max)) {
				throw new IllegalArgumentException("max is NaN");
			}

			if(Double.compare(min, max) > 0) {
				throw new IllegalArgumentException(min + " > " + max);
			}
		}

		return Math.min(max, Math.max(value, min));
	}

	public static double smoothstep(double x) {
		// clamps between 0 and 1, then runs cubic interpolation
		if(x <= 0.0) return 0.0;
		if(x >= 1.0) return 1.0;
		return x * x * (3 - 2 * x);
	}

	@Override
	public @NotNull BoundingBox getBoundingBox() {
		// To calculate the bounding box, we create a cuboid in entity space encapsulating the entire source, then transform it to world space.
		// We then calculate the larger xyz aligned cuboid encapsulating the first one by taking the minimum and maximum of each x and y coordinate.
		var horizontalValues = new double[]{
				-RADIUS - BOUNDS_MARGIN,
				RADIUS + BOUNDS_MARGIN
		};
		var yValues = new double[]{
				-Math.ceil(DEPTH / 2) - BOUNDS_MARGIN,
				Math.floor(DEPTH / 2) + BOUNDS_MARGIN
		};
		var vectors = new ArrayList<Vector3d>();

		for(double x : horizontalValues) {
			for(double y : yValues) {
				for(double z : horizontalValues) {
					vectors.add(this.entityToWorldSpace(new Vector3d(x, y, z)));
				}
			}
		}

		double minX = Double.MAX_VALUE;
		double minY = Double.MAX_VALUE;
		double minZ = Double.MAX_VALUE;
		double maxX = -Double.MAX_VALUE;
		double maxY = -Double.MAX_VALUE;
		double maxZ = -Double.MAX_VALUE;

		for(var vector : vectors) {
			minX = Math.min(minX, vector.x());
			minY = Math.min(minY, vector.y());
			minZ = Math.min(minZ, vector.z());
			maxX = Math.max(maxX, vector.x());
			maxY = Math.max(maxY, vector.y());
			maxZ = Math.max(maxZ, vector.z());
		}

		// Keep the box tight around the actual light volume. A chunk-stable
		// box kept nine horizontal chunk columns dirty every tick; this is
		// roughly half to a quarter of that, giving the mesh builder less work
		// to do when crossing a chunk boundary.
		return new BoundingBox(
				MathHelper.floor(minX),
				MathHelper.floor(minY),
				MathHelper.floor(minZ),
				MathHelper.ceil(maxX),
				MathHelper.ceil(maxY),
				MathHelper.ceil(maxZ)
		);
	}

	@Override
	public boolean hasChanged() {
		// Use total movement (0.05 blocks) instead of per-axis movement, and
		// track eye height so crouching/swimming updates the cone origin.
		double dx = entity.getX() - this.prevX;
		double dy = entity.getEyeY() - this.prevEyeY;
		double dz = entity.getZ() - this.prevZ;
		float dyaw = Math.abs(entity.getYaw() - this.prevYaw);
		float dpitch = Math.abs(entity.getPitch() - this.prevPitch);
		int chunkX = entity.getBlockX() >> 4;
		int chunkY = entity.getBlockY() >> 4;
		int chunkZ = entity.getBlockZ() >> 4;

		if(dx * dx + dy * dy + dz * dz >= 0.0025
				|| dyaw >= 0.05F
				|| dpitch >= 0.05F
				|| chunkX != this.prevChunkX
				|| chunkY != this.prevChunkY
				|| chunkZ != this.prevChunkZ) {
			this.prevX = entity.getX();
			this.prevEyeY = entity.getEyeY();
			this.prevZ = entity.getZ();
			this.prevYaw = entity.getYaw();
			this.prevPitch = entity.getPitch();
			this.prevChunkX = chunkX;
			this.prevChunkY = chunkY;
			this.prevChunkZ = chunkZ;

			this.computeMatrices();

			return true;
		}

		return false;
	}

	private void computeMatrices() {
		var matrix = new Matrix3d();
		matrix.rotate(RotationAxis.POSITIVE_Z.rotationDegrees(entity.getPitch()));  // rotat
		matrix.rotate(RotationAxis.NEGATIVE_Z.rotation(MathHelper.HALF_PI));       // rotat but again
		matrix.rotate(RotationAxis.POSITIVE_Y.rotationDegrees(entity.getYaw()));  // rotat a third time
		matrix.rotate(RotationAxis.POSITIVE_Y.rotation(MathHelper.HALF_PI));       // THE ULTIMATE ROTAT
		this.rotationMatrix = matrix;
		this.inverseRotationMatrix = matrix.invert(new Matrix3d());
	}

	// ! mutates !
	private Vector3d worldToEntitySpace(Vector3d in) {
		in.sub(entity.getX(), entity.getEyeY(), entity.getZ());
		in.mul(this.rotationMatrix);
		in.y += offset.x + DEPTH / 2 - DISTANCE_DELTA;
		return in;
	}

	// ! mutates !
	private Vector3d entityToWorldSpace(Vector3d in) {
		in.y -= offset.x + DEPTH / 2 - DISTANCE_DELTA;
		in.mul(this.inverseRotationMatrix);
		in.add(entity.getX(), entity.getEyeY(), entity.getZ());

		return in;
	}
}