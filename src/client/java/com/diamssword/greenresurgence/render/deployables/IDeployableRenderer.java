package com.diamssword.greenresurgence.render.deployables;

import com.diamssword.greenresurgence.systems.deployable.AbstractDeployableInstance;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;

public interface IDeployableRenderer {
	public void render(AbstractDeployableInstance instance, float yaw, float tickDeltas, PoseStack matrixStack, MultiBufferSource vertexConsumerProvider, int light);
}
