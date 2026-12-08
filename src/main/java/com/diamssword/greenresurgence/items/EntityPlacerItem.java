package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.entities.ISPawnableVehicle;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityPlacerItem extends Item {
	private static final Predicate<Entity> RIDERS = EntitySelector.NO_SPECTATORS.and(Entity::isPickable);
	private final BiFunction<Player, Vec3, ? extends Entity> spawner;

	public <T extends Entity> EntityPlacerItem(BiFunction<Player, Vec3, T> spawner, Item.Properties settings) {
		super(settings);
		this.spawner = spawner;
	}

	@Override
	public Component getName(ItemStack stack) {
		return Component.literal("").append(super.getName(stack)).withStyle(ChatFormatting.GOLD);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack itemStack = user.getItemInHand(hand);
		HitResult hitResult = getPlayerPOVHitResult(world, user, ClipContext.Fluid.ANY);
		if(hitResult.getType() == HitResult.Type.MISS) {
			return InteractionResultHolder.pass(itemStack);
		} else {
			Vec3 vec3d = user.getViewVector(1.0F);
			List<Entity> list = world.getEntities(user, user.getBoundingBox().expandTowards(vec3d.scale(5.0)).inflate(1.0), RIDERS);
			if(!list.isEmpty()) {
				Vec3 vec3d2 = user.getEyePosition();

				for(Entity entity : list) {
					AABB box = entity.getBoundingBox().inflate((double) entity.getPickRadius());
					if(box.contains(vec3d2)) {
						return InteractionResultHolder.pass(itemStack);
					}
				}
			}

			if(hitResult.getType() == HitResult.Type.BLOCK) {
				Entity boatEntity = this.spawner.apply(user, hitResult.getLocation());
				boatEntity.setYRot(user.getYRot());
				if(!world.noCollision(boatEntity, boatEntity.getBoundingBox())) {
					return InteractionResultHolder.fail(itemStack);
				} else {
					if(!world.isClientSide) {
						if(boatEntity instanceof ISPawnableVehicle vh && itemStack.hasTag()) {
							vh.readStackData(itemStack.getTag());
						}
						world.addFreshEntity(boatEntity);
						world.gameEvent(user, GameEvent.ENTITY_PLACE, hitResult.getLocation());
						if(!user.getAbilities().instabuild) {
							itemStack.shrink(1);
						}
					}

					user.awardStat(Stats.ITEM_USED.get(this));
					return InteractionResultHolder.sidedSuccess(itemStack, world.isClientSide());
				}
			} else {
				return InteractionResultHolder.pass(itemStack);
			}
		}
	}
}
