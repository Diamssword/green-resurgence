package com.diamssword.greenresurgence.render.deployables;

import net.minecraft.client.renderer.texture.OverlayTexture;

import com.mojang.math.Axis;
import net.minecraft.client.renderer.ItemBlockRenderTypes;

import com.diamssword.greenresurgence.systems.deployable.AbstractDeployableInstance;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class BlockstatesDeployableRenderer implements IDeployableRenderer {
	private Map<Vec3, Function<AbstractDeployableInstance, BlockState>> blocks = new HashMap<>();

	public BlockstatesDeployableRenderer addBlock(Vec3 offset, Function<AbstractDeployableInstance, BlockState> function) {
		blocks.put(offset, function);
		return this;
	}

	public BlockstatesDeployableRenderer addBlock(Vec3 offset, BlockState state) {
		Function<AbstractDeployableInstance, BlockState> fac = a -> state;
	/*	for(Property<?> p : state.getProperties()) {
			if(p.getType() == Direction.class) {
				fac = (a) -> state.with((Property<Direction>) p, a.getDirection());
				break;
			} else if(p.getType() == Direction.Axis.class) {

				fac = (a) -> state.with((Property<Direction.Axis>) p, a.getDirection().getAxis());
				break;
			}
		}*/
		blocks.put(offset, fac);
		return this;
	}

	@Override
	public void render(AbstractDeployableInstance instance, float yaw, float tickDeltas, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int light) {
		var blockRenderManager = Minecraft.getInstance().getBlockRenderer();
		Level world = instance.getEntity().level();
		RandomSource rand = world != null ? world.random : RandomSource.create();
		var pos = instance.getEntity().blockPosition();
		blocks.forEach((p, s) -> {
			var state = s.apply(instance);
			matrixStack.pushPose();
			matrixStack.mulPose(Axis.YP.rotationDegrees(yaw));
			matrixStack.translate(p.x - 0.5f, p.y, p.z - 0.5f);
			blockRenderManager.getModelRenderer().tesselateBlock(world, blockRenderManager.getBlockModel(state), state, pos.offset((int) p.x, (int) p.y, (int) p.z), matrixStack, vertexConsumerProvider.getBuffer(ItemBlockRenderTypes.getRenderType(state, false)), false, rand, state.getSeed(pos.offset((int) p.x, (int) p.y, (int) p.z)), OverlayTexture.NO_OVERLAY);
			matrixStack.popPose();
		});
	}
}
