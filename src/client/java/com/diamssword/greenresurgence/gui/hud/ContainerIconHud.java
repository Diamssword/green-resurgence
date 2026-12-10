package com.diamssword.greenresurgence.gui.hud;

import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.systems.lootables.Lootable;
import com.diamssword.greenresurgence.systems.lootables.LootableLogic;
import com.diamssword.greenresurgence.systems.lootables.Lootables;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Minimal white chest outline next to the crosshair when an adventure-mode container is focused.
 */
@Environment(EnvType.CLIENT)
public final class ContainerIconHud {
	private static final ResourceLocation CHEST_ICON =
			GreenResurgence.asRessource("textures/gui/hud/container_chest.png");
	private static final int SIZE = 16;

	private ContainerIconHud() {
	}

	public static void render(GuiGraphics context, float tickDelta) {
		Minecraft minecraft = Minecraft.getInstance();
		if(minecraft.level == null || minecraft.player == null || minecraft.screen != null
				|| minecraft.options.hideGui || !minecraft.options.getCameraType().isFirstPerson())
			return;
		if(minecraft.gameMode == null || minecraft.gameMode.getPlayerMode() != GameType.ADVENTURE)
			return;
		if(minecraft.player.isScoping())
			return;

		HitResult hit = minecraft.hitResult;
		if(!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK)
			return;

		BlockPos pos = blockHit.getBlockPos();
		BlockState state = minecraft.level.getBlockState(pos);
		if(!LootableLogic.isContainer(state) || isEmptyVisual(state))
			return;

		int x = minecraft.getWindow().getGuiScaledWidth() / 2 - 22;
		int y = minecraft.getWindow().getGuiScaledHeight() / 2 - SIZE / 2;

		float[] previous = RenderSystem.getShaderColor().clone();
		context.pose().pushPose();
		context.pose().translate(0.0F, 0.0F, 200.0F);
		context.setColor(1.0F, 1.0F, 1.0F, 1.0F);
		context.blit(CHEST_ICON, x, y, SIZE, SIZE, 0.0F, 0.0F, 32, 32, 32, 32);
		context.setColor(previous[0], previous[1], previous[2], previous[3]);
		context.pose().popPose();
	}

	private static boolean isEmptyVisual(BlockState state) {
		Block block = state.getBlock();
		for(Lootable lootable : Lootables.loader.getTables()) {
			if(lootable.getBlock() != lootable.getEmptyBlock() && block == lootable.getEmptyBlock())
				return true;
		}
		return false;
	}
}
