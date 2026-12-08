package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.blockEntities.ClaimBlockEntity;
import com.diamssword.greenresurgence.blockEntities.IGuiPacketReceiver;
import com.diamssword.greenresurgence.blockEntities.ImageBlockEntity;
import com.diamssword.greenresurgence.gui.ClothBagEditGui;
import com.diamssword.greenresurgence.gui.HoloStyleFloppyGui;
import com.diamssword.greenresurgence.gui.ImageBlockGui;
import com.diamssword.greenresurgence.gui.PlayerStatsGui;
import com.diamssword.greenresurgence.gui.faction.ClaimAntennaGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;

public class ClientGuiPacket {
	public static void init() {

		Channels.MAIN.registerClientbound(GuiPackets.GuiPacket.class, (message, access) -> {
			switch(message.gui()) {

				case ImageBlock -> {
					openGui(new ImageBlockGui(getTile(ImageBlockEntity.class, message.pos())));
				}
				case Stats -> {
					openGui(new PlayerStatsGui());
				}
				case FactionClaimAntenna -> {
					openGui(new ClaimAntennaGui(getTile(ClaimBlockEntity.class, message.pos()), message.extras()[0]));
				}
				case ClothBagEditGui -> {
					openGui(new ClothBagEditGui());
				}
				case HoloStyleFloppy -> {
					openGui(new HoloStyleFloppyGui());
				}
			}
		});
		Channels.MAIN.registerClientbound(GuiPackets.GuiTileValue.class, (msg, ctx) -> {
			if(Minecraft.getInstance().screen instanceof IGuiPacketReceiver pr) {
				pr.receiveGuiPacket(ctx.player(), msg);
			}
		});
	}

	public static <T extends BlockEntity> T getTile(Class<T> clazz, BlockPos pos) {
		BlockEntity te = Minecraft.getInstance().level.getBlockEntity(pos);
		if(clazz.isInstance(te))
			return (T) te;
		return null;
	}

	private static void openGui(Screen screen) {
		Minecraft.getInstance().setScreen(screen);
	}
}
