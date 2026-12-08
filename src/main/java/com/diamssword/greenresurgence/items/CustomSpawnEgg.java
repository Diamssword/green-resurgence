package com.diamssword.greenresurgence.items;

import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.containers.*;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.containers.player.grids.OffHandGrid;
import com.diamssword.greenresurgence.items.helpers.IGuiStackPacketReceiver;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import net.minecraft.ResourceLocationException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

public class CustomSpawnEgg extends Item implements IGuiStackPacketReceiver {
	public CustomSpawnEgg() {
		super(new OwoItemSettings().group(MItems.GROUP).tab(0));
	}

	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level world = context.getLevel();
		if(!(world instanceof ServerLevel)) {
			return InteractionResult.SUCCESS;
		} else {
			ItemStack itemStack = context.getItemInHand();
			BlockPos blockPos = context.getClickedPos();
			Direction direction = context.getClickedFace();
			BlockState blockState = world.getBlockState(blockPos);
			if(blockState.is(Blocks.SPAWNER)) {
				BlockEntity blockEntity = world.getBlockEntity(blockPos);
				if(blockEntity instanceof SpawnerBlockEntity mobSpawnerBlockEntity) {
					Optional<EntityType<?>> entityType = this.getEntityType(itemStack.getTag());
					entityType.ifPresent(e -> {
						mobSpawnerBlockEntity.setEntityId(e, world.getRandom());
						blockEntity.setChanged();
						world.sendBlockUpdated(blockPos, blockState, blockState, Block.UPDATE_ALL);
						world.gameEvent(context.getPlayer(), GameEvent.BLOCK_CHANGE, blockPos);
						itemStack.shrink(1);
					});
					return InteractionResult.CONSUME;
				}
			}

			BlockPos blockPos2;
			if(blockState.getCollisionShape(world, blockPos).isEmpty()) {
				blockPos2 = blockPos;
			} else {
				blockPos2 = blockPos.relative(direction);
			}

			Optional<EntityType<?>> entityType2 = this.getEntityType(itemStack.getTag());
			entityType2.ifPresent(e -> {
				var e1 = e.spawn(
						(ServerLevel) world,
						itemStack,
						context.getPlayer(),
						blockPos2,
						MobSpawnType.SPAWN_EGG,
						true,
						!Objects.equals(blockPos, blockPos2) && direction == Direction.UP
				);
				if(e1 != null) {
					setEntityCustomData(e1, itemStack.getOrCreateTagElement("EntityTag"));
					itemStack.shrink(1);
					world.gameEvent(context.getPlayer(), GameEvent.ENTITY_PLACE, blockPos);
				}
			});
			return InteractionResult.CONSUME;
		}
	}

	private IGridContainer[] createContainers(ServerPlayer player, ItemStack stack) {
		var sub = stack.getTagElement("EntityTag");
		var egg = new FilteredInventory(1, (t, s) -> s.isEmpty() || s.getItem() instanceof SpawnEggItem).setSingleItem(true);
		getEntityType(stack.getTag()).ifPresent(c -> {
			var e = SpawnEggItem.byId(c);
			if(e != null)
				egg.setItem(0, e.getDefaultInstance().copyWithCount(1));
		});
		egg.addListener(c -> {
			var st = egg.getItem(0);
			if(st.getItem() instanceof SpawnEggItem e) {
				var nbt = stack.getOrCreateTagElement("EntityTag");
				var id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType(st.getTag()));
				nbt.putString("id", id.toString());
				updateStack(player, stack);
			}
		});
		var equipment = new SlotedSimpleInventory(6);
		if(sub != null && sub.contains("equipment", Tag.TAG_LIST)) {
			equipment.fromTag(sub.getList("equipment", Tag.TAG_COMPOUND));
		}
		equipment.addListener(l -> {
			var nbt = stack.getOrCreateTagElement("EntityTag");
			nbt.put("equipment", equipment.createTag());
			updateStack(player, stack);
		});
		return new IGridContainer[]{new GridContainer("egg", egg, 1, 1), new GridContainer("armor", new OffsetInventory(equipment, 0, 4), 1, 4), new OffHandGrid("hands", new OffsetInventory(equipment, 4, 2), 2, 1)};
	}

	private void updateStack(ServerPlayer player, ItemStack stack) {
		player.connection.send(new ClientboundContainerSetSlotPacket(0, 1, 36 + player.getInventory().selected, stack));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack itemStack = user.getItemInHand(hand);
		BlockHitResult blockHitResult = getPlayerPOVHitResult(world, user, ClipContext.Fluid.SOURCE_ONLY);
		if(blockHitResult.getType() != HitResult.Type.BLOCK) {
			if(!world.isClientSide && user.isCreative() && hand == InteractionHand.MAIN_HAND) {
				Containers.createHandler(user, user.blockPosition(), (sync, inv, p1) -> new CustomSpawnEgg.ScreenHandler(sync, user, createContainers((ServerPlayer) p1, itemStack)));
				return InteractionResultHolder.success(itemStack);
			}
			return InteractionResultHolder.pass(itemStack);
		} else if(!(world instanceof ServerLevel)) {
			return InteractionResultHolder.success(itemStack);
		} else {
			BlockPos blockPos = blockHitResult.getBlockPos();
			if(!(world.getBlockState(blockPos).getBlock() instanceof LiquidBlock)) {
				return InteractionResultHolder.pass(itemStack);
			} else if(world.mayInteract(user, blockPos) && user.mayUseItemAt(blockPos, blockHitResult.getDirection(), itemStack)) {
				Optional<EntityType<?>> entityType = this.getEntityType(itemStack.getTag());
				if(entityType.isPresent()) {
					Entity entity = entityType.get().spawn((ServerLevel) world, itemStack, user, blockPos, MobSpawnType.SPAWN_EGG, false, false);
					setEntityCustomData(entity, itemStack.getOrCreateTagElement("EntityTag"));
					if(entity == null) {
						return InteractionResultHolder.pass(itemStack);
					} else {
						if(!user.getAbilities().instabuild) {
							itemStack.shrink(1);
						}

						user.awardStat(Stats.ITEM_USED.get(this));
						world.gameEvent(user, GameEvent.ENTITY_PLACE, entity.position());
						return InteractionResultHolder.consume(itemStack);
					}
				}
				return InteractionResultHolder.pass(itemStack);
			} else {
				return InteractionResultHolder.fail(itemStack);
			}
		}
	}

	public int getColor(ItemStack stack, int tintIndex) {
		if(tintIndex == 2)
			return 0xFFFFFF;
		var type = getEntityType(stack.getTag());
		if(type.isPresent()) {
			var egg = SpawnEggItem.byId(type.get());
			if(egg != null)
				return egg.getColor(tintIndex);
			var name = type.get().getDescription().getString();
			return tintIndex == 0 ? stringToColor(name.substring(0, name.length() / 2)) : stringToColor(name.substring(name.length() / 2));
		}
		return tintIndex == 0 ? 0XFF0045 : 0X00FFFF;
	}

	public static int stringToColor(String input) {
		int hash = input.hashCode();

		int color = hash & 0xFFFFFF;

		// Ensure it's not too dark
		if(color < 0x101010) {
			color += 0x202020; // brighten very dark colors slightly
		}
		return color;
	}

	public Optional<EntityType<?>> getEntityType(@Nullable CompoundTag nbt) {
		if(nbt != null && nbt.contains("EntityTag", Tag.TAG_COMPOUND)) {
			CompoundTag nbtCompound = nbt.getCompound("EntityTag");
			if(nbtCompound.contains("id", Tag.TAG_STRING)) {
				return EntityType.byString(nbtCompound.getString("id"));
			}
		}
		return Optional.empty();
	}

	@Override
	public Component getName(ItemStack stack) {
		var b = super.getName(stack);
		var id = getEntityType(stack.getTag());
		if(id.isPresent())
			return Component.empty().append(b).append(" (").append(id.get().getDescription()).append(")");
		return b;
	}

	public void setEntityCustomData(Entity entity, CompoundTag tag) {
		if(entity instanceof LivingEntity le) {
			if(tag.contains("customHealth", Tag.TAG_INT)) {
				var h = tag.getInt("customHealth");
				var he = le.getAttribute(Attributes.MAX_HEALTH);
				if(he != null)
					he.addPermanentModifier(new AttributeModifier("customEggModifier", h - he.getValue(), AttributeModifier.Operation.ADDITION));
				le.setHealth(le.getMaxHealth());
			}
			if(tag.contains("equipment", Tag.TAG_LIST)) {
				var in = new SlotedSimpleInventory(6);
				in.fromTag(tag.getList("equipment", Tag.TAG_COMPOUND));
				if(!in.getItem(4).isEmpty())
					le.setItemSlot(EquipmentSlot.MAINHAND, in.getItem(4));
				if(!in.getItem(5).isEmpty())
					le.setItemSlot(EquipmentSlot.OFFHAND, in.getItem(5));
				if(!in.getItem(0).isEmpty())
					le.setItemSlot(EquipmentSlot.HEAD, in.getItem(0));
				if(!in.getItem(1).isEmpty())
					le.setItemSlot(EquipmentSlot.CHEST, in.getItem(1));
				if(!in.getItem(2).isEmpty())
					le.setItemSlot(EquipmentSlot.LEGS, in.getItem(2));
				if(!in.getItem(3).isEmpty())
					le.setItemSlot(EquipmentSlot.FEET, in.getItem(3));
			}
			if(tag.contains("customPotions", Tag.TAG_STRING)) {
				var ptStr = tag.getString("customPotions");
				var effs = ptStr.split(";");
				for(String eff : effs) {
					var parts = eff.split(",");
					if(parts.length == 2 || parts.length == 3) {
						try {
							var id = new ResourceLocation(parts[0]);
							var time = Integer.parseInt(parts[1]) * 20;
							var pow = 0;
							if(parts.length > 2)
								pow = Integer.parseInt(parts[2]);
							var po = BuiltInRegistries.MOB_EFFECT.get(id);
							if(po != null)
								le.addEffect(new MobEffectInstance(po, time, pow));
						} catch(ResourceLocationException | NumberFormatException ignored) {}
					}
				}
				entity.setCustomName(Component.literal(tag.getString("customName")));
				entity.setCustomNameVisible(true);
			}
		}
		if(tag.contains("customName", Tag.TAG_STRING)) {
			entity.setCustomName(Component.literal(tag.getString("customName")));
			entity.setCustomNameVisible(true);
		}
	}

	@Override
	public void receiveGuiPacket(ServerPlayer player, ItemStack handStack, CompoundTag received) {
		if(!player.isCreative())
			return;
		var tag = handStack.getOrCreateTagElement("EntityTag");
		if(received.contains("id", Tag.TAG_STRING)) {
			tag.putString("id", received.getString("id"));
			updateStack(player, handStack);
		}
		if(received.contains("potions", Tag.TAG_STRING)) {
			tag.putString("customPotions", received.getString("potions"));
			updateStack(player, handStack);
		}
		if(received.contains("name", Tag.TAG_STRING)) {
			tag.putString("customName", received.getString("name"));
			updateStack(player, handStack);
		}
		if(received.contains("vie", Tag.TAG_INT)) {
			var v = received.getInt("vie");
			if(v <= 0)
				tag.remove("customHealth");
			else
				tag.putInt("customHealth", v);
			updateStack(player, handStack);
		}
	}

	public static class ScreenHandler extends CreativeMultiInvScreenHandler {

		public ScreenHandler(int syncId, Inventory playerInventory) {
			super(syncId, playerInventory);
		}

		public ScreenHandler(int syncId, Player player, IGridContainer... inventories) {
			super(syncId, player.getInventory(), inventories);
		}

		@Override
		public MenuType<CustomSpawnEgg.ScreenHandler> type() {
			return Containers.SPAWN_EGG;
		}
	}
}
