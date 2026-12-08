package com.diamssword.greenresurgence.render.blockEntityRenderer;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.ArmorTinkererBlockEntity;
import com.diamssword.greenresurgence.blocks.ArmorTinkererBlock;
import com.diamssword.greenresurgence.items.ModularArmorItem;
import com.diamssword.greenresurgence.items.equipment.EquipmentBlueprintItem;
import com.diamssword.greenresurgence.systems.equipement.EquipmentSkins;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.animatable.client.RenderProvider;

@Environment(EnvType.CLIENT)
public class ArmorTinkererBlockEntityRenderer implements BlockEntityRenderer<ArmorTinkererBlockEntity> {

	private final BlockRenderDispatcher blockRenderManager;
	private final HumanoidModel<LivingEntity> fakeModel = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.ARMOR_STAND));
	private final RenderType fakeTexture = RenderType.armorCutoutNoCull(GreenResurgence.asRessource("textures/modular/armor/default.png"));

	public ArmorTinkererBlockEntityRenderer(BlockEntityRendererProvider.Context ctx) {
		this.blockRenderManager = ctx.getBlockRenderDispatcher();
	}

	@Override
	public void render(ArmorTinkererBlockEntity blockEntity, float tickDelta, PoseStack matrices, MultiBufferSource vertexConsumers, int light, int overlay) {
		var bstate = blockEntity.getLevel().getBlockState(blockEntity.getBlockPos());
		if(bstate.getBlock() instanceof ArmorTinkererBlock) {
			if(bstate.getValue(ArmorTinkererBlock.BOTTOM)) {
				matrices.pushPose();
				var entity = new ArmorStand(blockEntity.getLevel(), 0, 0, 0);
				var scale = 1.65f;
				matrices.translate(0.5f, 0.5f, 0.5f);
				matrices.scale(scale, scale, scale);
				var vert = vertexConsumers.getBuffer(fakeTexture);
				var dir = bstate.getValue(ArmorTinkererBlock.FACING);
				renderPiece(blockEntity, EquipmentSlot.HEAD, dir, -1.66f, entity, matrices, vert, light, overlay);
				renderPiece(blockEntity, EquipmentSlot.CHEST, dir, -1.35f, entity, matrices, vert, light, overlay);
				renderPiece(blockEntity, EquipmentSlot.LEGS, dir, -1.34f, entity, matrices, vert, light, overlay);
				renderPiece(blockEntity, EquipmentSlot.FEET, dir, -1.33f, entity, matrices, vert, light, overlay);
				matrices.popPose();

			}
		}


	}

	private void renderPiece(ArmorTinkererBlockEntity blockEntity, EquipmentSlot slot, Direction facing, float offset, ArmorStand fakeEntity, PoseStack matrices, VertexConsumer vertexConsumers, int light, int overlay) {
		var item1 = blockEntity.getArmorStack(slot);
		if(item1.getItem() instanceof ModularArmorItem eq) {
			if(eq.getEquipmentSlot() != slot)
				return;
		} else if(item1.getItem() instanceof EquipmentBlueprintItem bp) {
			item1 = new ItemStack(bp.getEquipment().getEquipmentItem());
			var v = EquipmentSkins.getDefault(item1.getItem());
			if(v.isPresent())
				item1.getOrCreateTag().putString("skin", v.get());


		} else return;

		RenderProvider rend = RenderProvider.of(item1);
		var model = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.ARMOR_STAND));
		if(rend != null) {
			matrices.pushPose();
			if(slot == EquipmentSlot.HEAD)
				matrices.scale(0.7f, 0.7f, 0.78f);
			matrices.mulPose(Axis.XP.rotationDegrees(180));
			matrices.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
			var hum = rend.getHumanoidArmorModel(fakeEntity, item1, slot, model);
			matrices.translate(0, offset, 0);
			hum.renderToBuffer(matrices, vertexConsumers, light, overlay, 1, 1, 1, 1);
			matrices.popPose();
		}
	}
}