package com.diamssword.greenresurgence.render.blockEntityRenderer;

import com.diamssword.greenresurgence.systems.lootables.IAdvancedLootableBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import javax.annotation.Nullable;

public final class LootableHover {
	/**
	 * The hovered advanced lootable block, or null. Uses the same crosshair pick as the outline.
	 */
	public static @Nullable BlockPos hoveredPos() {
		Minecraft mc = Minecraft.getInstance();
		if(mc.level == null || mc.player == null || mc.gameMode == null) return null;
		if(mc.screen != null || mc.options.hideGui) return null;
		if(mc.gameMode.getPlayerMode() != GameType.ADVENTURE) return null;
		if(mc.player.isSpectator()) return null;
		if(!(mc.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) return null;
		if(!(mc.level.getBlockEntity(hit.getBlockPos()) instanceof IAdvancedLootableBlock lootable)) return null;
		return lootable.canBeInteracted() ? hit.getBlockPos() : null;
	}

	public static boolean isHovered(BlockPos pos) {
		BlockPos pos1 = hoveredPos();
		return pos1 != null && pos1.equals(pos);
	}
}