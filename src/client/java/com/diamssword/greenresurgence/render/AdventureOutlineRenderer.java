package com.diamssword.greenresurgence.render;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.*;

/**
 * Draws a glowing line outline over a block's baked model instead of around its bounding box.
 *
 * <p>The edges are extracted from the model quads, so stairs, slabs, fences, crates and other
 * non-cube shapes keep their real silhouette. Only silhouette edges and actual model creases are
 * drawn; seams between coplanar quads are skipped.
 */
@Environment(EnvType.CLIENT)
public final class AdventureOutlineRenderer {
	private static final double EDGE_OFFSET = 0.0005;
	private static final float COPLANAR_DOT = 0.999f;
	private static final double KEY_SCALE = 10000.0;
	private static final long KEY_MASK = 0x1FFFFFL;
	private static final float BASE_ALPHA = 0.2f;
	private static final float PULSE_AMPLITUDE = 0.35f;

	private static final RenderType OUTLINE = RenderType.create(
			"green_resurgence_adventure_outline",
			DefaultVertexFormat.POSITION_COLOR_NORMAL,
			VertexFormat.Mode.LINES,
			1536,
			false,
			false,
			RenderType.CompositeState.builder()
					.setShaderState(RenderStateShard.RENDERTYPE_LINES_SHADER)
					.setLineState(new RenderStateShard.LineStateShard(OptionalDouble.of(2.0)))
					.setTextureState(RenderStateShard.NO_TEXTURE)
					.setTransparencyState(RenderStateShard.LIGHTNING_TRANSPARENCY)
					.setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST)
					.setCullState(RenderStateShard.NO_CULL)
					.setWriteMaskState(RenderStateShard.COLOR_WRITE)
					.setLightmapState(RenderStateShard.NO_LIGHTMAP)
					.setOverlayState(RenderStateShard.NO_OVERLAY)
					.setLayeringState(RenderStateShard.NO_LAYERING)
					.setOutputState(RenderStateShard.MAIN_TARGET)
					.setTexturingState(RenderStateShard.DEFAULT_TEXTURING)
					.createCompositeState(false)
	);

	private AdventureOutlineRenderer() {
	}

	public static void draw(BlockPos pos, WorldRenderContext ctx, float red, float green, float blue) {
		Minecraft minecraft = Minecraft.getInstance();
		Level level = ctx.world();
		BlockState trueState = level.getBlockState(pos);
		BlockState modelState = trueState.getAppearance(level, pos, Direction.UP, trueState, pos);
		if(trueState.getRenderShape() != RenderShape.MODEL) {
			drawShapeFallback(pos, ctx, modelState, red, green, blue);
			return;
		}

		Map<EdgeKey, EdgeInfo> edges = collectEdges(minecraft.getBlockRenderer(), modelState, pos);
		if(edges.isEmpty()) {
			drawShapeFallback(pos, ctx, modelState, red, green, blue);
			return;
		}

		PoseStack matrices = ctx.matrixStack();
		matrices.pushPose();
		Vec3 camera = ctx.camera().getPosition();
		matrices.translate(-camera.x, -camera.y, -camera.z);
		matrices.translate(pos.getX(), pos.getY(), pos.getZ());

		float alpha = 0.5f;//BASE_ALPHA + pulse(level.getGameTime());
		VertexConsumer consumer = ctx.consumers().getBuffer(OUTLINE);
		PoseStack.Pose pose = matrices.last();
		Matrix4f positionMatrix = pose.pose();
		Matrix3f normalMatrix = pose.normal();

		for(EdgeInfo edge : edges.values()) {
			if(!edge.shouldDraw())
				continue;
			float lineAlpha = alpha / Math.max(1, edge.normals.size());
			for(FaceNormal normal : edge.normals) {
				double offsetX = normal.x * EDGE_OFFSET;
				double offsetY = normal.y * EDGE_OFFSET;
				double offsetZ = normal.z * EDGE_OFFSET;

				float dirX = (float) (edge.bx - edge.ax);
				float dirY = (float) (edge.by - edge.ay);
				float dirZ = (float) (edge.bz - edge.az);
				float length = (float) Math.sqrt(dirX * dirX + dirY * dirY + dirZ * dirZ);
				if(length < 1.0E-6f)
					continue;
				dirX /= length;
				dirY /= length;
				dirZ /= length;

				consumer.vertex(positionMatrix,
								(float) (edge.ax + offsetX),
								(float) (edge.ay + offsetY),
								(float) (edge.az + offsetZ))
						.color(red, green, blue, alpha)
						.normal(normalMatrix, dirX, dirY, dirZ)
						.endVertex();
				consumer.vertex(positionMatrix,
								(float) (edge.bx + offsetX),
								(float) (edge.by + offsetY),
								(float) (edge.bz + offsetZ))
						.color(red, green, blue, alpha)
						.normal(normalMatrix, dirX, dirY, dirZ)
						.endVertex();
			}
		}

		matrices.popPose();
	}

	private static Map<EdgeKey, EdgeInfo> collectEdges(BlockRenderDispatcher dispatcher, BlockState state, BlockPos pos) {
		BakedModel model = dispatcher.getBlockModel(state);
		Map<EdgeKey, EdgeInfo> edges = new HashMap<>();
		Set<FaceKey> faces = new HashSet<>();
		RandomSource random = RandomSource.create(state.getSeed(pos));

		for(Direction direction : Direction.values()) {addQuads(model.getQuads(state, direction, random), edges, faces);}
		addQuads(model.getQuads(state, null, random), edges, faces);

		return edges;
	}

	private static void addQuads(List<BakedQuad> quads, Map<EdgeKey, EdgeInfo> edges, Set<FaceKey> faces) {
		int stride = DefaultVertexFormat.BLOCK.getIntegerSize();
		for(BakedQuad quad : quads) {
			int[] data = quad.getVertices();
			if(data.length < stride * 4)
				continue;

			Vec3[] positions = new Vec3[4];
			long[] vertexKeys = new long[4];
			boolean valid = true;
			for(int i = 0; i < 4; i++) {
				float x = Float.intBitsToFloat(data[i * stride]);
				float y = Float.intBitsToFloat(data[i * stride + 1]);
				float z = Float.intBitsToFloat(data[i * stride + 2]);
				if(!Float.isFinite(x) || !Float.isFinite(y) || !Float.isFinite(z)) {
					valid = false;
					break;
				}
				positions[i] = new Vec3(x, y, z);
				vertexKeys[i] = vertexKey(x, y, z);
			}
			if(!valid)
				continue;

			long[] sortedKeys = vertexKeys.clone();
			Arrays.sort(sortedKeys);
			if(!faces.add(new FaceKey(sortedKeys[0], sortedKeys[1], sortedKeys[2], sortedKeys[3])))
				continue;

			Vec3 normal = faceNormal(positions);
			if(normal == null)
				continue;

			FaceNormal faceNormal = new FaceNormal((float) normal.x, (float) normal.y, (float) normal.z);
			for(int i = 0; i < 4; i++) {addEdge(positions[i], positions[(i + 1) % 4], faceNormal, edges);}
		}
	}

	private static Vec3 faceNormal(Vec3[] positions) {
		Vec3 normal = positions[1].subtract(positions[0]).cross(positions[2].subtract(positions[0]));
		if(normal.lengthSqr() < 1.0E-8)
			normal = positions[1].subtract(positions[0]).cross(positions[3].subtract(positions[0]));
		if(normal.lengthSqr() < 1.0E-8)
			return null;
		return normal.normalize();
	}

	private static void addEdge(Vec3 a, Vec3 b, FaceNormal normal, Map<EdgeKey, EdgeInfo> edges) {
		long aKey = vertexKey(a.x, a.y, a.z);
		long bKey = vertexKey(b.x, b.y, b.z);
		EdgeKey key = aKey <= bKey ? new EdgeKey(aKey, bKey) : new EdgeKey(bKey, aKey);
		edges.computeIfAbsent(key, ignored -> new EdgeInfo(a, b)).add(normal);
	}

	private static long vertexKey(double x, double y, double z) {
		long keyX = Math.round(x * KEY_SCALE) & KEY_MASK;
		long keyY = Math.round(y * KEY_SCALE) & KEY_MASK;
		long keyZ = Math.round(z * KEY_SCALE) & KEY_MASK;
		return (keyX << 42) | (keyY << 21) | keyZ;
	}

	private static float pulse(long ticks) {
		return (float) (Math.sin(2.0 * Math.PI * ticks / 40.0) * PULSE_AMPLITUDE + PULSE_AMPLITUDE);
	}

	private static void drawShapeFallback(BlockPos pos, WorldRenderContext ctx, BlockState state, float red, float green, float blue) {
		Minecraft minecraft = Minecraft.getInstance();
		VoxelShape shape = state.getShape(ctx.world(), pos, CollisionContext.of(minecraft.player));
		if(shape == null || shape.isEmpty())
			return;

		shape = shape.move(pos.getX(), pos.getY(), pos.getZ());
		AABB box = shape.bounds().inflate(0.005);

		PoseStack matrices = ctx.matrixStack();
		matrices.pushPose();
		Vec3 camera = ctx.camera().getPosition();
		matrices.translate(-camera.x, -camera.y, -camera.z);
		LevelRenderer.renderLineBox(matrices, ctx.consumers().getBuffer(RenderType.LINES),
				box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
				red, green, blue, BASE_ALPHA + pulse(ctx.world().getGameTime()));
		matrices.popPose();
	}

	private record FaceKey(long a, long b, long c, long d) {
	}

	private record EdgeKey(long a, long b) {
	}

	private record FaceNormal(float x, float y, float z) {
		float dot(FaceNormal other) {
			return x * other.x + y * other.y + z * other.z;
		}
	}

	private static final class EdgeInfo {
		private final double ax, ay, az;
		private final double bx, by, bz;
		private final List<FaceNormal> normals = new ArrayList<>(2);
		private int faces;

		private EdgeInfo(Vec3 a, Vec3 b) {
			this.ax = a.x;
			this.ay = a.y;
			this.az = a.z;
			this.bx = b.x;
			this.by = b.y;
			this.bz = b.z;
		}

		private void add(FaceNormal normal) {
			faces++;
			for(FaceNormal existing : normals) {
				if(existing.dot(normal) >= COPLANAR_DOT)
					return;
			}
			normals.add(normal);
		}

		private boolean shouldDraw() {
			// A single face means a silhouette/boundary edge. Multiple faces sharing the edge
			// are only interesting when their normals differ (a real crease).
			return faces == 1 || normals.size() > 1;
		}
	}
}
