package com.diamssword.greenresurgence.render.cosmetics;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterables;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

@Environment(EnvType.CLIENT)
public class ClothingModel<T extends LivingEntity> extends HumanoidModel<T> {
    private final boolean thinArms;

    public ClothingModel( boolean thinArms,int layer,boolean altTexture) {
        super(getTexturedModelData(new CubeDeformation(0.04f+(layer*0.04f)),thinArms,altTexture).bakeRoot(), RenderType::entityTranslucent);
        this.thinArms = thinArms;

        this.hat.visible=false;
    }

    public static LayerDefinition getTexturedModelData(CubeDeformation dilation, boolean slim,boolean altTexture) {
        MeshDefinition modelData = new MeshDefinition();
        PartDefinition modelPartData = modelData.getRoot();
        modelPartData.addOrReplaceChild("head", CubeListBuilder.create().texOffs(altTexture?32:0, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, dilation), PartPose.offset(0.0F, 0.0F , 0.0F));
        modelPartData.addOrReplaceChild("hat", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F, dilation.extend(0.5F)), PartPose.offset(0.0F, 0.0F, 0.0F));
        modelPartData.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, altTexture?32:16).addBox(-4.0F, 0.0F, -2.0F, 8.0F, 12.0F, 4.0F, dilation), PartPose.offset(0.0F, 0.0F, 0.0F));
        modelPartData.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(0, altTexture?32:16).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation), PartPose.offset(-1.9F, 12.0F, 0.0F));
        modelPartData.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(altTexture?0:16, 48).addBox(-2.0F, 0.0F, -2.0F, 4.0F, 12.0F, 4.0F, dilation), PartPose.offset(1.9F, 12.0F, 0.0F));
        var dil=dilation;
            dil=dil.extend(slim?-0.25f:0.15f,0,0);
            modelPartData.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(altTexture?48:32, 48).addBox(-1.0f+(slim?-0.2f:0), -2.0F, -2.0F, 3.5F, 12.0F, 4.0F, dil), PartPose.offset(5.0F, 2.5F, 0.0F));
            modelPartData.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, altTexture?32:16).addBox(-2.5f-(slim?-0.2f:0.15f), -2.0F, -2.0F, 3.5F, 12.0F, 4.0F, dil), PartPose.offset(-5.0F, 2.5F, 0.0F));

        return LayerDefinition.create(modelData,64,64);
    }

    protected Iterable<ModelPart> bodyParts() {
        return Iterables.concat(super.bodyParts());
    }
    public void setupAnim(T livingEntity, float f, float g, float h, float i, float j) {
        super.setupAnim(livingEntity, f, g, h, i, j);
    }

    public void setAllVisible(boolean visible) {
        super.setAllVisible(visible);
        this.hat.visible=false;
    }

    public void translateToHand(HumanoidArm arm, PoseStack matrices) {
        ModelPart modelPart = this.getArm(arm);
        if (this.thinArms) {
            float f = 0.5F * (float)(arm == HumanoidArm.RIGHT ? 1 : -1);
            modelPart.x += f;
            modelPart.translateAndRotate(matrices);
            modelPart.x -= f;
        } else {
            modelPart.translateAndRotate(matrices);
        }

    }

}
