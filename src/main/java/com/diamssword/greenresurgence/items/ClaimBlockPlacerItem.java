package com.diamssword.greenresurgence.items;


import com.diamssword.greenresurgence.blockEntities.ClaimBlockEntity;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.faction.perimeter.components.FactionGuild;
import com.diamssword.greenresurgence.systems.multiblock.DeployingMachineInstance;
import com.diamssword.greenresurgence.systems.multiblock.DeployingMachines;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.BoundingBox;


public class ClaimBlockPlacerItem extends MutliBlockDeployerPlacerItem {

	public ClaimBlockPlacerItem(Properties properties) {
		super(properties);
	}

	@Override
	public String getMachineId(Level world, BlockPos at, @Nullable Player playerEntity) {
		return DeployingMachines.GENERATOR_T1;
	}


	@Override
	public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
		tooltip.add(Component.nullToEmpty("Permet de creer un campement autour de l'emplacement du générateur"));
	}


	@Override
	public boolean canPlace(DeployingMachineInstance instance, Level world, Player player, BlockPos at, Direction dir) {
		var guilds = world.getComponent(Components.BASE_LIST);
		if(!guilds.doBoxIntersectWithOtherFaction(player.getUUID(), new BoundingBox(at).inflatedBy(4))) {
			var currg = guilds.getForPlayer(player.getUUID(), false);
			if(currg.isEmpty()) {
				return true;
			} else if(currg.get().getTerrainAt(at).isEmpty())
				return true;
			else
				player.sendSystemMessage(Component.translatable("tooltip.green_resurgence.claim_placer.already_protected"));

		} else
			player.sendSystemMessage(Component.translatable("tooltip.green_resurgence.claim_placer.interference"));
		return false;
	}

	@Override
	public void onPlace(DeployingMachineInstance instance, Level world, Player player, BlockPos at, Direction dir) {
		var guilds = world.getComponent(Components.BASE_LIST);
		var currg = guilds.getForPlayer(player.getUUID(), false);
		if(currg.isEmpty()) {
			var cr = FactionGuild.createForPlayer(player, at, ClaimBlockEntity.minRange);
			guilds.addGuild(cr);
			instance.getExtraDatas().putUUID("faction", cr.getId());

		} else if(currg.get().getTerrainAt(at).isEmpty()) {
			currg.get().addTerrain(at, ClaimBlockEntity.minRange, world);
			instance.getExtraDatas().putUUID("faction", currg.get().getId());
		}
	}


}