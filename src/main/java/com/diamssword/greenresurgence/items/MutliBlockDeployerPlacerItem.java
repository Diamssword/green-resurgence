package com.diamssword.greenresurgence.items;


import com.diamssword.greenresurgence.MBlocks;
import com.diamssword.greenresurgence.blockEntities.DeployableMachineBlockEntity;
import com.diamssword.greenresurgence.systems.multiblock.DeployingMachineInstance;
import com.diamssword.greenresurgence.systems.multiblock.DeployingMachines;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;


public abstract class MutliBlockDeployerPlacerItem extends Item {
	public MutliBlockDeployerPlacerItem(Properties properties) {
		super(properties);
	}

	public abstract String getMachineId(Level world, BlockPos at, @Nullable Player playerEntity);

	public Optional<DeployingMachineInstance> getMachineInstance(Level world, BlockPos at, Direction dir, @Nullable Player playerEntity) {
		return DeployingMachines.instantiate(getMachineId(world, at, playerEntity), at, dir);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack itemStack = user.getItemInHand(hand);
		BlockHitResult hitResult = getPlayerPOVHitResult(world, user, ClipContext.Fluid.ANY);
		if(hitResult.getType() == HitResult.Type.MISS) {
			return InteractionResultHolder.pass(itemStack);
		} else {
			if(hitResult.getType() == HitResult.Type.BLOCK) {
				useOn(new UseOnContext(user, hand, hitResult));
			} else {
				return InteractionResultHolder.pass(itemStack);
			}
		}
		return InteractionResultHolder.pass(itemStack);
	}

	public abstract boolean canPlace(DeployingMachineInstance instance, Level world, Player player, BlockPos at, Direction dir);

	public abstract void onPlace(DeployingMachineInstance instance, Level world, Player player, BlockPos at, Direction dir);

	@Override
	public InteractionResult useOn(UseOnContext context) {
		var pos = context.getClickedPos().relative(context.getClickedFace());

		if(isBlockReplacable(context.getLevel(), context.getClickedPos()))
			pos = context.getClickedPos();
		var dir = context.getHorizontalDirection().getOpposite();
		var machine = getMachineInstance(context.getLevel(), pos, dir, context.getPlayer());
		if(machine.isPresent() && !context.getLevel().isClientSide && canPlace(machine.get(), context.getLevel(), context.getPlayer(), context.getClickedPos(), dir)) {
			if(machine.get().canPlace(context.getLevel())) {

				context.getLevel().setBlockAndUpdate(pos, MBlocks.DEPLOYABLE_MACHINE_BLOCK.defaultBlockState());
				var ent = context.getLevel().getBlockEntity(pos);
				if(ent instanceof DeployableMachineBlockEntity be) {
					onPlace(machine.get(), context.getLevel(), context.getPlayer(), pos, dir);
					be.setMachine(machine.get());
				}
				context.getLevel().playSound(null, pos.getX(), pos.getY(), pos.getZ(), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.5f, 0.2f + context.getLevel().random.nextFloat() * 0.4f);
				context.getItemInHand().shrink(1);
				return InteractionResult.CONSUME;
			} else
				context.getPlayer().sendSystemMessage(Component.translatable("tooltip.green_resurgence.multiblock_deployer.no_space"));
		}

		return InteractionResult.FAIL;
	}

	private boolean isBlockReplacable(LevelAccessor world, BlockPos pos) {
		return world.getBlockState(pos).canBeReplaced();
	}

}