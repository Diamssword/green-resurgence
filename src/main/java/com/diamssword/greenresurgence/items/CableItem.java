package com.diamssword.greenresurgence.items;



import com.diamssword.greenresurgence.blockEntities.ConnectorBlockEntity;
import com.diamssword.greenresurgence.blocks.ConnectorBlock;
import com.diamssword.greenresurgence.structure.JigsawHelper;
import io.wispforest.owo.nbt.NbtKey;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.*;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Optional;


public class CableItem extends Item {

    public CableItem(Properties properties) {
        super(properties);
    }
    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level world, List<Component> tooltip, TooltipFlag context) {
        if(stack.hasTag() )
        {
            if(stack.getTag().contains("connector"))
            {
                BlockPos p=BlockPos.of(stack.getTag().getLong("connector"));
                tooltip.add(Component.nullToEmpty("Liée à "+p.getX()+" "+p.getY()+" "+p.getZ()));
            }
        }
    }
    @Override
    public InteractionResult useOn(UseOnContext context) {
        BlockState st=context.getLevel().getBlockState(context.getClickedPos());
        if(st.getBlock() instanceof ConnectorBlock)
        {
            if(context.getLevel().isClientSide)
                return InteractionResult.SUCCESS;
            if(context.getItemInHand().hasTag() && context.getItemInHand().getTag().contains("connector"))
            {

                ConnectorBlockEntity te=  ((ConnectorBlock) st.getBlock()).getBlockEntity(context.getClickedPos(), context.getLevel());
                BlockPos p=BlockPos.of(context.getItemInHand().getTag().getLong("connector"));
                te.addConnection(p);
                BlockState st1=context.getLevel().getBlockState(p);
                if(st1.getBlock() instanceof ConnectorBlock)
                {
                    ((ConnectorBlock) st1.getBlock()).getBlockEntity(p,context.getLevel()).addConnection(context.getClickedPos());
                }
                context.getItemInHand().getTag().remove("connector");
            }
            else
            {
                context.getItemInHand().getOrCreateTag().putLong("connector",context.getClickedPos().asLong());
            }
        }
        return InteractionResult.PASS;
    }

}