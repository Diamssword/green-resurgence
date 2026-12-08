package com.diamssword.greenresurgence.items;

import com.diamssword.characters.api.CharacterClothingApi;
import com.diamssword.characters.api.CharactersApi;
import com.diamssword.characters.api.ComponentManager;
import com.diamssword.characters.api.appearence.Cloth;
import com.diamssword.characters.api.appearence.LayerDef;
import com.diamssword.greenresurgence.MItems;
import com.diamssword.greenresurgence.items.helpers.IGuiStackPacketReceiver;
import com.diamssword.greenresurgence.network.GuiPackets;
import com.diamssword.greenresurgence.network.NotificationPackets;
import io.wispforest.owo.itemgroup.OwoItemSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ClothBagItem extends Item implements IGuiStackPacketReceiver {


	public ClothBagItem() {
		super(new OwoItemSettings().group(MItems.GROUP).tab(1).maxCount(1));
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
		ItemStack itemStack = user.getItemInHand(hand);
		if(user.isCreative() && !user.isShiftKeyDown()) {
			if(!world.isClientSide && hand == InteractionHand.MAIN_HAND) {
				GuiPackets.send(user, GuiPackets.GUI.ClothBagEditGui);
				return InteractionResultHolder.success(itemStack);
			}
		} else if(!world.isClientSide) {
			var cloth = getRandomClothForPlayer(user, itemStack);
			if(cloth.isEmpty())
				return InteractionResultHolder.fail(itemStack);
			else {
				NotificationPackets.sendCloth(user, cloth.get());
				ComponentManager.getPlayerDatas(user).getAppearence().unlockCloth(cloth.get());
				ComponentManager.syncPlayerDatas(user);
				user.startUsingItem(hand);
				if(!user.getAbilities().instabuild) {
					itemStack.shrink(1);
				}
				return InteractionResultHolder.consume(itemStack);
			}
		} else
			return InteractionResultHolder.success(itemStack);
		return InteractionResultHolder.fail(itemStack);
	}

	public static Optional<Cloth> getRandomClothForPlayer(Player user, ItemStack bag) {
		var ls = getClothsAvailableFromBag(bag);

		var unlockeds = ComponentManager.getPlayerDatas(user).getAppearence().getUnlockedCloths();
		var filtered = ls.stream().filter(c -> !unlockeds.contains(c.id())).toList();
		if(!filtered.isEmpty()) {
			return Optional.of(filtered.get((int) (Math.random() * filtered.size())));
		}

		return Optional.empty();
	}

	public static Optional<Cloth> getRandomClothFromBag(ItemStack bag) {
		var ls = getClothsAvailableFromBag(bag);
		if(!ls.isEmpty()) {
			return Optional.of(ls.get((int) (Math.random() * ls.size())));
		}
		return Optional.empty();
	}

	public static List<Cloth> getClothsAvailableFromBag(ItemStack bag) {
		var tag = bag.getTag();
		if(tag != null && tag.contains("cloth")) {
			var comp = tag.getCompound("cloth");
			var levels = comp.getString("levels").split(",");
			if(levels.length < 2)
				if(levels[0].isBlank())
					levels[0] = CharacterClothingApi.ANY_LEVEL;
			var collections = comp.getString("collections").split(",");
			if(collections.length < 2)
				if(collections[0].isBlank())
					collections[0] = CharacterClothingApi.ALL_COLLECTIONS;
			var layersS = comp.getString("layers").split(",");
			List<LayerDef> layers = new ArrayList<>();
			for(String s : layersS) {
				var l = CharactersApi.clothing().getLayers().get(s);
				if(l != null)
					layers.add(l);
			}
			if(layers.isEmpty())
				layers = CharactersApi.clothing().getClothLayers();
			return CharactersApi.clothing().getClothsIn(collections, levels, layers.toArray(new LayerDef[0]));

		}
		return List.of();
	}

	@Override
	public void receiveGuiPacket(ServerPlayer player, ItemStack handStack, CompoundTag received) {
		if(!player.isCreative())
			return;
		var tag = handStack.getOrCreateTagElement("EntityTag");
		var empty = 0;
		if(received.contains("collections")) {
			var comp = handStack.getOrCreateTagElement("cloth");
			var coll = received.getString("collections");
			comp.putString("collections", coll);
			if(coll.isBlank())
				empty++;
		}
		if(received.contains("layers")) {
			var comp = handStack.getOrCreateTagElement("cloth");
			var coll = received.getString("layers");
			comp.putString("layers", coll);
			if(coll.isBlank())
				empty++;
		}
		if(received.contains("levels")) {
			var comp = handStack.getOrCreateTagElement("cloth");
			var coll = received.getString("levels");
			comp.putString("levels", coll);
			if(coll.isBlank())
				empty++;
		}
		var types = received.getString("layers");
		var levels = received.getString("levels");
		if(empty > 2)
			handStack.removeTagKey("cloth");


	}

}
