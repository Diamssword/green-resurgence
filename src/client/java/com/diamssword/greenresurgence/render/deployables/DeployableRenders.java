package com.diamssword.greenresurgence.render.deployables;

import com.diamssword.greenresurgence.systems.deployable.AbstractDeployableInstance;
import com.diamssword.greenresurgence.systems.deployable.DeployableRegistry;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.phys.Vec3;

public class DeployableRenders {
	static Map<String, IDeployableRenderer> registry = new HashMap<>();

	public static void register(String id, IDeployableRenderer renderer) {
		registry.put(id, renderer);
	}

	public static IDeployableRenderer getRenderer(String id) {
		return registry.getOrDefault(id, new IDeployableRenderer() {
			@Override
			public void render(AbstractDeployableInstance instance, float yaw, float tickDeltas, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int light) {

			}
		});
	}

	public static void init() {
		register(DeployableRegistry.CAMPFIRE, new BlockstatesDeployableRenderer()
				.addBlock(Vec3.ZERO, Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, true)).addBlock(new Vec3(1.5, 0, 0), Blocks.ACACIA_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST)));
	}
}
