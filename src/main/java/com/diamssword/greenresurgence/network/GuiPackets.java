package com.diamssword.greenresurgence.network;

import com.diamssword.characters.api.ComponentManager;
import com.diamssword.greenresurgence.GreenResurgence;
import com.diamssword.greenresurgence.blockEntities.IGuiPacketReceiver;
import com.diamssword.greenresurgence.containers.IOptionalInventory;
import com.diamssword.greenresurgence.containers.player.CustomPlayerInventory;
import com.diamssword.greenresurgence.entities.ILightAndSoundMount;
import com.diamssword.greenresurgence.items.helpers.IGuiStackPacketReceiver;
import com.diamssword.greenresurgence.systems.Components;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public class GuiPackets {
	public enum KEY {
		Inventory,
		PInventory,
		Crawl,
		Klaxon,
		Flashlight
	}

	public enum GUI {
		ImageBlock,
		Stats,
		FactionClaimAntenna,
		ClothBagEditGui,
		HoloStyleFloppy
	}

	public record GuiPacket(GUI gui, @Nullable BlockPos pos, int... extras) {
	}


	public record ItemStackValue(CompoundTag tag) {}

	public record GuiTileValue(BlockPos pos, String key, String value) {
		public GuiTileValue(BlockPos pos, String key, float value) {
			this(pos, key, value + "");
		}

		public GuiTileValue(BlockPos pos, String key, Component text) {
			this(pos, key, Component.Serializer.toJson(text));
		}

		public GuiTileValue(BlockPos pos, String key, int value) {
			this(pos, key, value + "");
		}

		public GuiTileValue(BlockPos pos, String key, double value) {
			this(pos, key, value + "");
		}

		public GuiTileValue(BlockPos pos, String key, boolean value) {
			this(pos, key, value ? "1" : "0");
		}

		public void replyTo(Player player, String key, String value) {
			if(!player.level().isClientSide)
				Channels.MAIN.serverHandle(player).send(new GuiTileValue(this.pos, key, value));
		}

		public void replyToServer(String key, String value) {
			if(GreenResurgence.clientHelper.isClient())
				Channels.MAIN.clientHandle().send(new GuiTileValue(this.pos, key, value));
		}

		public void replyTo(Player player, String key, float value) {
			if(!player.level().isClientSide)
				Channels.MAIN.serverHandle(player).send(new GuiTileValue(this.pos, key, value));
		}

		public void replyToServer(String key, float value) {
			if(GreenResurgence.clientHelper.isClient())
				Channels.MAIN.clientHandle().send(new GuiTileValue(this.pos, key, value));
		}

		public void replyTo(Player player, String key, int value) {

			if(!player.level().isClientSide)
				Channels.MAIN.serverHandle(player).send(new GuiTileValue(this.pos, key, value));
		}

		public void replyToServer(String key, int value) {
			if(GreenResurgence.clientHelper.isClient())
				Channels.MAIN.clientHandle().send(new GuiTileValue(this.pos, key, value));
		}

		public void replyTo(Player player, String key, double value) {
			if(!player.level().isClientSide)
				Channels.MAIN.serverHandle(player).send(new GuiTileValue(this.pos, key, value));
		}

		public void replyToServer(String key, double value) {
			if(GreenResurgence.clientHelper.isClient())
				Channels.MAIN.clientHandle().send(new GuiTileValue(this.pos, key, value));
		}

		public void replyTo(Player player, String key, boolean value) {
			if(!player.level().isClientSide)
				Channels.MAIN.serverHandle(player).send(new GuiTileValue(this.pos, key, value));
		}

		public void replyToServer(String key, boolean value) {
			if(GreenResurgence.clientHelper.isClient())
				Channels.MAIN.clientHandle().send(new GuiTileValue(this.pos, key, value));
		}

		public MutableComponent asText() {
			return Component.Serializer.fromJson(value);
		}

		public String asString() {
			return value;
		}

		public double asDouble() {
			try {
				return Double.parseDouble(this.value);
			} catch(NumberFormatException ignored) {
			}
			return 0;
		}

		public int asInt() {
			try {
				return Integer.parseInt(this.value);
			} catch(NumberFormatException ignored) {
			}
			return 0;
		}

		public boolean asBool() {
			try {
				return Integer.parseInt(this.value) == 1;
			} catch(NumberFormatException ignored) {
			}
			return false;
		}

		public float asFloat() {
			try {
				return Float.parseFloat(this.value);
			} catch(NumberFormatException ignored) {
			}
			return 0;
		}
	}

	public record KeyPress(KEY key) {
	}

	public static void init() {
		Channels.MAIN.registerClientboundDeferred(GuiPacket.class);
		Channels.MAIN.registerServerbound(ItemStackValue.class, (msg, ctx) -> {
			var hand = ctx.player().getMainHandItem();
			if(hand.getItem() instanceof IGuiStackPacketReceiver re) {
				re.receiveGuiPacket(ctx.player(), hand, msg.tag);
			}
		});
		Channels.MAIN.registerServerbound(GuiTileValue.class, (msg, ctx) -> {
			BlockEntity te = ctx.player().level().getBlockEntity(msg.pos);
			if(te != null) {
				if(te instanceof IGuiPacketReceiver ib)
					ib.receiveGuiPacket(ctx.player(), msg);
			}
		});
		Channels.MAIN.registerClientboundDeferred(GuiTileValue.class);
		Channels.MAIN.registerServerbound(KeyPress.class, (msg, ctx) -> {
			switch(msg.key) {

				case Inventory -> {
					var ls = ctx.player().level().getComponent(Components.BASE_LIST);
					var terr = ls.getAreaAt(ctx.player().blockPosition());
					terr.ifPresent(v -> {
						MenuProvider screen = new MenuProvider() {
							@Nullable
							@Override
							public AbstractContainerMenu createMenu(int syncId, Inventory playerInventory, Player player) {
								return terr.get().getStorage().createMenu(syncId, playerInventory, player);
							}

							@Override
							public Component getDisplayName() {
								return terr.get().getStorage().getDisplayName();
							}
						};
						ctx.player().openMenu(screen);

					});


				}
				case PInventory -> {
					if(ctx.player().getVehicle() instanceof HasCustomInventoryScreen rideableInventory) {
						if(rideableInventory instanceof IOptionalInventory op) {
							if(op.hasInventory(ctx.player()))
								rideableInventory.openCustomInventoryScreen(ctx.player());
							else
								CustomPlayerInventory.openInventoryScreen(ctx.player());
						} else
							rideableInventory.openCustomInventoryScreen(ctx.player());
					} else
						CustomPlayerInventory.openInventoryScreen(ctx.player());
				}
				case Crawl -> {
					if(ctx.player().isCreative() || ComponentManager.getPlayerDatas(ctx.player()).getStats().getLevel("survivant") >= 10) {
						var dt = ctx.player().getComponent(Components.PLAYER_DATA);
						dt.setForcedPose(dt.getPose() == Pose.SWIMMING ? Pose.STANDING : Pose.SWIMMING);
					}

				}
				case Klaxon -> {
					var v = ctx.player().getVehicle();
					if(v instanceof ILightAndSoundMount mount) {
						var s = mount.getKlaxonSound();
						if(s != null)
							v.playSound(s, 1f, (float) (0.9f + (Math.random() * 0.5)));
					}
				}
				case Flashlight -> {
					var v = ctx.player().getVehicle();
					if(v instanceof ILightAndSoundMount mount) {
						v.playSound(SoundEvents.LEVER_CLICK, 0.5f, (float) (1f + Math.random()));
						mount.setHasLight(!mount.isLightOn(v, null));
					}
				}
			}
		});
	}

	public static void send(Player entity, GUI gui) {
		Channels.MAIN.serverHandle(entity).send(new GuiPacket(gui, entity.blockPosition()));
	}

	public static void send(Player entity, GUI gui, BlockPos b) {
		Channels.MAIN.serverHandle(entity).send(new GuiPacket(gui, b));
	}
}
