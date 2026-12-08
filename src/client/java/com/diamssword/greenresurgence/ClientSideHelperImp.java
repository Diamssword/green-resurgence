package com.diamssword.greenresurgence;

import com.diamssword.greenresurgence.structure.StructureInfos;
import com.diamssword.greenresurgence.utils.ClientSideHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

public class ClientSideHelperImp extends ClientSideHelper {
	@Override
	public boolean isShiftPressed() {
		return Screen.hasShiftDown();
	}

	@Override
	public boolean isClient() {
		return true;
	}

	@Override
	public Player getPlayer() {
		return Minecraft.getInstance().player;
	}

	@Override
	public @Nullable Level getMainWorld() {
		return Minecraft.getInstance().level;
	}

	@Override
	public void clearCaches() {
		StructureInfos.clearCache();
	}
}