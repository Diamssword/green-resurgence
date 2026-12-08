package com.diamssword.greenresurgence.systems.crafting;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;

public class CraftingResult{
        public boolean canCraft =false;
        public Map<UniversalResource,Boolean> stacks=new HashMap<>();
        public CraftingResult(boolean success,Map<UniversalResource,Boolean> stacks)
        {
            this.canCraft=success;
            this.stacks=stacks;
        }
        public static void serializer(FriendlyByteBuf write, CraftingResult val)
        {
            write.writeBoolean(val.canCraft);
            var ls=new ListTag();
            val.stacks.forEach((k,v)->{
                var tag=new CompoundTag();
                tag.putBoolean("result",v);
                tag.put("ressource",k.toNBT());
                ls.add(tag);
            });
            var r=new CompoundTag();
            r.put("list",ls);
            write.writeNbt(r);
        }
        public static CraftingResult unserializer(FriendlyByteBuf read)
        {
            var craft=read.readBoolean();
            var tag=read.readNbt();
            var ls=tag.getList("list", Tag.TAG_COMPOUND);
            Map<UniversalResource,Boolean> items=new HashMap<>();
            ls.forEach(el->{
                if(el instanceof CompoundTag c)
                {
                    items.put(UniversalResource.fromNBT(c.getCompound("ressource")),c.getBoolean("result"));
                }
            });
            return new CraftingResult(craft,items);
        }

    }