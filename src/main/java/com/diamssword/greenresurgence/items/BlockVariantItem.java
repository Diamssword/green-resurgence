package com.diamssword.greenresurgence.items;


import com.diamssword.greenresurgence.blockEntities.ConnectorBlockEntity;
import com.diamssword.greenresurgence.blockEntities.LootedBlockEntity;
import com.diamssword.greenresurgence.blocks.ConnectorBlock;
import com.diamssword.greenresurgence.containers.*;
import com.diamssword.greenresurgence.network.GuiPackets;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;


public class BlockVariantItem extends Item {
    private List<ResourceLocation> variants =new ArrayList<>();
    public BlockVariantItem(Properties properties) {
        super(properties);
    }
    public void addVariant(ResourceLocation id)
    {
        variants.add(id);
    }
    public List<ResourceLocation> getVariants()
    {
    return variants;
    }
    public boolean isFoil(ItemStack stack) {
        return true;
    }
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
                tooltip.addAll(Component.nullToEmpty("Cliquez pour choisir une variante").toFlatList(Style.EMPTY.withItalic(true)));
    }
    @Override
    public InteractionResultHolder<ItemStack> use(Level world, Player user, InteractionHand hand) {
        if(!user.level().isClientSide) {
            Containers.createHandler(user,null, (sync, inv, p1) -> new Container(sync, inv,true));
        }
        return InteractionResultHolder.success(user.getItemInHand(hand));
    }
    public static class Container extends CreativeMultiInvScreenHandler {
        public Container(int syncId, Inventory playerInventory) {
            super(syncId, playerInventory);
        }

        public Container(int syncId, Inventory player,boolean unused) {
            super(syncId, player, true);
        }

        @Override
        public MenuType<BlockVariantItem.Container> type() {
            return Containers.BLOCK_VARIANT_INV;
        }
    }
}