package com.diamssword.greenresurgence.network;

import com.diamssword.greenresurgence.blockEntities.ArmorTinkererBlockEntity;
import com.diamssword.greenresurgence.systems.armor.ArmorLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;

public class ModularArmorPackets {
	public static final EquipmentSlot[] EQUIPMENT_SLOT_ORDER = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

	public record ChangeModel(BlockPos pos, int slot, String model) {
	}

	public record RequestGui(BlockPos pos) {
	}

	public static void init() {
		Channels.MAIN.registerServerbound(RequestGui.class, (msg, ctx) -> {
			if (msg.pos.closerToCenterThan(ctx.player().position(), 8)) {
				var te = ctx.player().level().getBlockEntity(msg.pos);
				if (te instanceof ArmorTinkererBlockEntity at) {
					at.openInventory(ctx.player());
				}
			}
		});
		Channels.MAIN.registerServerbound(ChangeModel.class, (msg, ctx) -> {

			if (msg.pos.closerToCenterThan(ctx.player().position(), 8)) {
				var te = ctx.player().level().getBlockEntity(msg.pos);
				if (te instanceof ArmorTinkererBlockEntity at) {
					if (msg.slot >= 0 && msg.slot < 4) {
						var mod = ArmorLoader.loader.getModel(msg.model);

						if (mod.isPresent() && ArmorLoader.isSLotValidFor(mod.get(), EQUIPMENT_SLOT_ORDER[msg.slot])) {
							at.getInventory().getItem(msg.slot).getOrCreateTag().putString("model", msg.model);
							((ServerLevel) at.getLevel()).getChunkSource().blockChanged(at.getBlockPos());
							at.openInventory(ctx.player());
						}
					}
				}
			}
		});
	}
}
