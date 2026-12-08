package com.diamssword.greenresurgence.blockEntities;

import com.diamssword.greenresurgence.network.Channels;
import com.diamssword.greenresurgence.network.CraftPackets;
import com.diamssword.greenresurgence.systems.Components;
import com.diamssword.greenresurgence.systems.crafting.*;
import com.diamssword.greenresurgence.systems.faction.perimeter.FactionArea;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class CrafterBlockEntity extends BlockEntity implements ICraftingTile<SimpleRecipe> {
	private int statusIndex = 0;
	private Consumer<CraftingResult> currentTrackedClient;
	private final Map<ServerPlayer, CraftStatusTracked> currentTrackedServer = new HashMap<>();

	private record CraftStatusTracked(Integer index, SimpleRecipe recipe) {}

	private FactionArea terrain;
	private ResourceLocation collection;
	private CraftingProvider craftProvider = new CraftingProvider();

	public CrafterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public CrafterBlockEntity setCollection(ResourceLocation collectionID) {
		this.collection = collectionID;
		return this;
	}

	@Nullable
	public ResourceLocation getCollection() {
		return this.collection;
	}

	public void onClose(Player player) {
		currentTrackedServer.remove(player);
		currentTrackedClient = null;
	}

	public static void tick(Level world, BlockPos pos, BlockState state, CrafterBlockEntity blockEntity) {
		if(world.getGameTime() % 10 == 0) {
			var bl = world.getComponent(Components.BASE_LIST);
			bl.getAreaAt(pos).ifPresent(p -> blockEntity.terrain = p);

		}
		if(world.getGameTime() % 20 == 0) {
			blockEntity.currentTrackedServer.forEach((k, va) -> {
				Channels.MAIN.serverHandle(k).send(new CraftPackets.SendCraftStatus(va.index, pos, blockEntity.getCraftingProvider(k).getRecipeStatus(va.recipe, k)));
			});
		}
	}

	@Override
	public void saveAdditional(CompoundTag nbt) {
		super.saveAdditional(nbt);
	}

	@Override
	public void load(CompoundTag nbt) {
		super.load(nbt);
	}

	@Nullable
	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		return saveWithoutMetadata();
	}

	@Override
	public boolean isCraftAllowed(ComposedIdentifier recipeID, @Nullable Player player) {
		return collection != null && collection.equals(recipeID.getCollection());
	}

	@Override
	public boolean tryCraft(ComposedIdentifier recipeID, @Nullable CraftExtraControl control, @Nullable Player player) {
		if(!level.isClientSide() && isCraftAllowed(recipeID, player)) {
			var recipe = recipeFromId(recipeID);
			var prov = getCraftingProvider(player);
			if(recipe.isPresent()) {
				var b = false;
				int cnt = 1;
				if(control != null)
					cnt = control.getOperationCount(recipe.get().result(player));
				for(int i = 0; i < cnt; i++) {
					if(!prov.craftRecipe(recipe.get(), player))
						break;
					else
						b = true;
				}
				if(b && player instanceof ServerPlayer sp) {
					var track = currentTrackedServer.get(sp);
					Channels.MAIN.serverHandle(player).send(new CraftPackets.SendCraftStatus(track.index, worldPosition, prov.getRecipeStatus(track.recipe, player)));

				}
				return b;
			}
			return false;
		}
		Channels.MAIN.clientHandle().send(new CraftPackets.RequestCraft(worldPosition, recipeID, control == null ? new CraftExtraControl(false, false) : control));
		return true;
	}

	@Override
	public CraftingProvider getCraftingProvider(@Nullable Player player) {
		if(terrain != null) {
			return craftProvider.setForTerrain(terrain, player);
		}
		return craftProvider.setForPlayer(player);
	}

	@Override
	public Optional<SimpleRecipe> recipeFromId(ComposedIdentifier id) {
		return Recipes.getRecipe(id);
	}

	@Override
	public void handleStatusRequest(int requestIndex, ComposedIdentifier recipeID, ServerPlayer playerEntity) {
		recipeFromId(recipeID).ifPresent(re -> {
			currentTrackedServer.put(playerEntity, new CraftStatusTracked(requestIndex, re));
			Channels.MAIN.serverHandle(playerEntity).send(new CraftPackets.SendCraftStatus(requestIndex, worldPosition, getCraftingProvider(playerEntity).getRecipeStatus(re, playerEntity)));
		});


	}

	@Override
	public void receiveStatus(int requestIndex, CraftingResult result) {
		if(requestIndex == statusIndex && currentTrackedClient != null) {
			currentTrackedClient.accept(result);
		}
	}


	@Override
	public void requestStatus(ComposedIdentifier recipeID, Player player, Consumer<CraftingResult> result) {
		statusIndex++;
		currentTrackedClient = result;
		Channels.MAIN.clientHandle().send(new CraftPackets.RequestCraftStatus(statusIndex, worldPosition, recipeID));
	}
}
