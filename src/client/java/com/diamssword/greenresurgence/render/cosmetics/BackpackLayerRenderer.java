package com.diamssword.greenresurgence.render.cosmetics;

import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.character.PlayerInventoryData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.rendering.v1.ArmorRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.GeckoLibException;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.RenderProvider;

public class BackpackLayerRenderer <T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {


    public BackpackLayerRenderer(RenderLayerParent<T, M> context) {
        super(context);
    }

    @Override
    public void render(PoseStack matrices, MultiBufferSource vertexConsumers, int light, LivingEntity entity, float limbAngle, float limbDistance, float tickDelta, float animationProgress, float headYaw, float headPitch) {
        if(entity instanceof Player pl)
        {
            var inventory=pl.getComponent(Components.PLAYER_INVENTORY);

            var stack=inventory.getBackpackStack();
            if(!stack.isEmpty() && stack.getItem() instanceof GeoItem) {
                var model1 = RenderProvider.of(stack).getHumanoidArmorModel(entity, stack, EquipmentSlot.CHEST, (HumanoidModel<LivingEntity>) this.getParentModel());

                try {
                    if (model1 != null) {

                        VertexConsumer vertexConsumer = ItemRenderer.getArmorFoilBuffer(vertexConsumers, RenderType.cutout(), false, false);

                        model1.renderToBuffer(matrices, vertexConsumer, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
                    }

                } catch (GeckoLibException ex) {
                    ex.printStackTrace();

                }
        }
        }
    }
}