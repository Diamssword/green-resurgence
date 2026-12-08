package com.diamssword.greenresurgence.entities;

import com.diamssword.greenresurgence.MEntities;
import com.diamssword.greenresurgence.containers.GenericContainer;
import com.diamssword.greenresurgence.containers.grids.GridContainer;
import com.diamssword.greenresurgence.containers.grids.IGridContainer;
import com.diamssword.greenresurgence.items.helpers.AbstractBackpackItem;
import com.diamssword.greenresurgence.systems.Components;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TraceableEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class BackpackEntity extends Entity implements TraceableEntity, MenuProvider {

	private static final EntityDataAccessor<ItemStack> STACK = SynchedEntityData.defineId(BackpackEntity.class, EntityDataSerializers.ITEM_STACK);
	private UUID owner;

	public BackpackEntity(EntityType<?> type, Level world) {
		super(type, world);
		this.setYRot(this.random.nextFloat() * 360.0F);
	}

	public BackpackEntity(Level world, double x, double y, double z, ItemStack stack) {
		this(MEntities.BACKPACK, world);
		this.setPos(x, y, z);
		this.setStack(stack);
	}

	@Override
	protected Entity.MovementEmission getMovementEmission() {
		return Entity.MovementEmission.NONE;
	}

	@Override
	public boolean fireImmune() {
		return true;
	}

	@Override
	public boolean hurt(DamageSource source, float amount) {
		return false;
	}

	@Override
	public Component getName() {
		Component text = this.getCustomName();
		return text != null ? text : Component.translatable(this.getStack().getDescriptionId());
	}

	@Override
	public boolean isPickable() {
		return !this.isRemoved();
	}

	@Override
	public boolean isAttackable() {
		return false;
	}

	@Override
	protected void defineSynchedData() {
		this.getEntityData().define(STACK, ItemStack.EMPTY);
	}

	@Override
	public boolean canCollideWith(Entity other) {
		return Boat.canVehicleCollide(this, other);
	}

	@Override
	public boolean canBeCollidedWith() {
		return this.tickCount > 20;
	}

	@Override
	public boolean isPushable() {
		return true;
	}

	@Override
	public void push(Entity entity) {
		if(entity instanceof BackpackEntity) {
			if(entity.getBoundingBox().minY < this.getBoundingBox().maxY) {
				super.push(entity);
			}
		} else if(entity.getBoundingBox().minY <= this.getBoundingBox().minY) {
			super.push(entity);
		}
	}

	@Override
	public void tick() {
		if(this.getStack().isEmpty()) {
			this.discard();
		} else {
			super.tick();
			this.xo = this.getX();
			this.yo = this.getY();
			this.zo = this.getZ();
			Vec3 vec3d = this.getDeltaMovement();
			float f = this.getEyeHeight() - 0.11111111F;
			if(this.isInWater() && this.getFluidHeight(FluidTags.WATER) > (double) f) {
				this.applyWaterBuoyancy();
			} else if(this.isInLava() && this.getFluidHeight(FluidTags.LAVA) > (double) f) {
				this.applyLavaBuoyancy();
			} else if(!this.isNoGravity()) {
				this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.04, 0.0));
			}

			if(this.level().isClientSide) {
				this.noPhysics = false;
			} else {

				if(this.getStack().getItem() instanceof AbstractBackpackItem be) {
					if(be.isInventoryEmpty(this.getStack())) {
						this.discard();
						this.spawnAtLocation(this.getStack().copy());
					}
				}
				this.noPhysics = !this.level().noCollision(this, this.getBoundingBox().deflate(1.0E-7));
				if(this.noPhysics) {
					this.moveTowardsClosestSpace(this.getX(), (this.getBoundingBox().minY + this.getBoundingBox().maxY) / 2.0, this.getZ());
				}
			}

			if(!this.onGround() || this.getDeltaMovement().horizontalDistanceSqr() > 1.0E-5F || (this.tickCount + this.getId()) % 4 == 0) {
				this.move(MoverType.SELF, this.getDeltaMovement());
				float g = 0.98F;
				if(this.onGround()) {
					g = this.level().getBlockState(this.getBlockPosBelowThatAffectsMyMovement()).getBlock().getFriction() * 0.98F;
				}

				this.setDeltaMovement(this.getDeltaMovement().multiply(g, 0.98, g));
				if(this.onGround()) {
					Vec3 vec3d2 = this.getDeltaMovement();
					if(vec3d2.y < 0.0) {
						this.setDeltaMovement(vec3d2.multiply(1.0, -0.5, 1.0));
					}
				}
			}
			this.hasImpulse = this.hasImpulse | this.updateInWaterStateAndDoFluidPushing();
			if(!this.level().isClientSide) {
				double d = this.getDeltaMovement().subtract(vec3d).lengthSqr();
				if(d > 0.01) {
					this.hasImpulse = true;
				}
			}
			this.checkInsideBlocks();
			List<Entity> list = this.level().getEntities(this, this.getBoundingBox().inflate(0.2F, -0.01F, 0.2F), EntitySelector.pushableBy(this));
			if(!list.isEmpty()) {
				for(int j = 0; j < list.size(); j++) {
					Entity entity = list.get(j);
					if(!entity.hasPassenger(this)) {
						this.push(entity);
					}
				}
			}
		}
	}

	@Override
	public InteractionResult interact(Player player, InteractionHand hand) {
		if(!player.level().isClientSide && this.tickCount > 20 && !player.isSpectator()) {
			var ne = this.getStack();
			var inv = player.getComponent(Components.PLAYER_INVENTORY).getInventory();
			if(ne.getItem() instanceof AbstractBackpackItem bpn) {
				if(!player.isShiftKeyDown()) {
					player.openMenu(this);
					return InteractionResult.SUCCESS;
				}
				var st = ItemStack.EMPTY;
				int slot = 0;
				if(bpn.slot == AbstractBackpackItem.PackSlot.Backpack) {st = inv.getBags().getItem(0);} else {
					st = inv.getBags().getItem(1);
					slot = 1;
					if(!st.isEmpty()) {
						slot = 2;
						st = inv.getBags().getItem(2);
					}
				}
				var old = st.copyAndClear();
				if(old.getItem() instanceof AbstractBackpackItem abp && abp.isInventoryEmpty(old)) {
					player.drop(old, true);
				} else {dropItemBackpack(player, old);}
				inv.getBags().setItem(slot, ne.copyAndClear());
				inv.clearCache();
				this.discard();
				if(!player.level().isClientSide() && !player.isSilent()) {
					this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ARMOR_EQUIP_GENERIC, player.getSoundSource(), 1.0F, 1.0F);
				}
				return InteractionResult.CONSUME;
			} else {
				if(inv.insterStack(this.getStack().copy())) {
					this.discard();
					if(!player.level().isClientSide() && !player.isSilent()) {
						this.level().playSound(null, this.getX(), this.getY(), this.getZ(), SoundEvents.ITEM_PICKUP, player.getSoundSource(), 1.0F, 1.0F);
					}
					return InteractionResult.SUCCESS;
				} else {return InteractionResult.FAIL;}
			}
		}
		return InteractionResult.SUCCESS;
	}

	@Nullable
	public static BackpackEntity dropItemBackpack(Player player, ItemStack stack) {
		if(stack.isEmpty()) {
			return null;
		} else {
			if(player.level().isClientSide) {
				player.swing(InteractionHand.MAIN_HAND);
				return null;
			} else {

				double d = player.getEyeY() - 0.3F;
				BackpackEntity itemEntity = new BackpackEntity(player.level(), player.getX(), d, player.getZ(), stack);
				itemEntity.setOwner(player.getUUID());


				float f = 0.3F;
				float g = Mth.sin(player.getXRot() * (float) (Math.PI / 180.0));
				float h = Mth.cos(player.getXRot() * (float) (Math.PI / 180.0));
				float i = Mth.sin(player.getYRot() * (float) (Math.PI / 180.0));
				float j = Mth.cos(player.getYRot() * (float) (Math.PI / 180.0));
				float k = player.getRandom().nextFloat() * (float) (Math.PI * 2);
				float l = 0.02F * player.getRandom().nextFloat();
				itemEntity.setDeltaMovement(
						(double) (-i * h * 0.3F) + Math.cos(k) * (double) l,
						-g * 0.3F + 0.1F + (player.getRandom().nextFloat() - player.getRandom().nextFloat()) * 0.1F,
						(double) (j * h * 0.3F) + Math.sin(k) * (double) l
				);
				player.level().addFreshEntity(itemEntity);
				return itemEntity;
			}
		}
	}

	private void applyWaterBuoyancy() {
		Vec3 vec3d = this.getDeltaMovement();
		this.setDeltaMovement(vec3d.x * 0.99F, vec3d.y + (double) (vec3d.y < 0.06F ? 5.0E-4F : 0.0F), vec3d.z * 0.99F);
	}

	private void applyLavaBuoyancy() {
		Vec3 vec3d = this.getDeltaMovement();
		this.setDeltaMovement(vec3d.x * 0.95F, vec3d.y + (double) (vec3d.y < 0.06F ? 5.0E-4F : 0.0F), vec3d.z * 0.95F);
	}

	/**
	 * Returns the item stack contained in this item entity.
	 */
	public ItemStack getStack() {
		return this.getEntityData().get(STACK);
	}

	/**
	 * Sets the item stack contained in this item entity to {@code stack}.
	 */
	public void setStack(ItemStack stack) {
		this.getEntityData().set(STACK, stack);
	}

	@Override
	public void onSyncedDataUpdated(EntityDataAccessor<?> data) {
		super.onSyncedDataUpdated(data);
		if(STACK.equals(data)) {
			this.getStack().setEntityRepresentation(this);
		}
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag nbt) {
		if(nbt.hasUUID("Owner")) {
			this.owner = nbt.getUUID("Owner");
		}
		CompoundTag nbtCompound = nbt.getCompound("Item");
		this.setStack(ItemStack.of(nbtCompound));
		if(this.getStack().isEmpty()) {
			this.discard();
		}
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag nbt) {
		if(this.owner != null) {
			nbt.putUUID("Owner", this.owner);
		}
		if(!this.getStack().isEmpty()) {
			nbt.put("Item", this.getStack().save(new CompoundTag()));
		}
	}

	@Nullable
	@Override
	public Entity getOwner() {
		return this.owner != null && this.level() instanceof ServerLevel serverWorld ? serverWorld.getEntity(this.owner) : null;
	}

	public void setOwner(@Nullable UUID owner) {
		this.owner = owner;
	}

	@Nullable
	@Override
	public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {

		if(getStack().getItem() instanceof AbstractBackpackItem ab) {
			var inv = ab.getInventory(getStack());
			return new GenericContainer(syncId, player, new GridContainer("container", inv, ab.inventoryWidth(getStack()), ab.inventoryHeight(getStack()))) {
				@Override
				public void removed(Player player) {
					if(!BackpackEntity.this.isAlive()) {
						if(!player.level().isClientSide) {
							player.drop(this.getCarried(), true);
							for(var i = 0; i < inv.getContainerSize(); i++) {player.drop(inv.getItem(i), false);}
						}
					}
				}

				@Override
				protected Slot createSlot(IGridContainer container, int index, int x, int y) {
					if(container.getName().equals("container")) {
						return ab.getContainerRules().createSlotFor(container.getInventory(), index, x, y);
					}
					return super.createSlot(container, index, x, y);
				}
			};
		}
		return null;

	}
}
