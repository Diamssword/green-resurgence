package com.diamssword.greenresurgence.containers;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;

public class SlotedSimpleInventory extends SimpleContainer {
    public SlotedSimpleInventory(int size) {
        super(size);
    }

    public SlotedSimpleInventory(ItemStack... items) {
        super(items);
    }
    @Override
    public void fromTag(ListTag nbtList) {
        this.clearContent();

        for (int i = 0; i < nbtList.size(); i++) {
            ItemStack itemStack = ItemStack.of(nbtList.getCompound(i));
            if (i< this.getContainerSize()) {
                this.setItem(i,itemStack);
            }
        }
    }
    @Override
    public ListTag createTag() {
        ListTag nbtList = new ListTag();

        for (int i = 0; i < this.getContainerSize(); i++) {
            ItemStack itemStack = this.getItem(i);
          //  if (!itemStack.isEmpty()) {
                nbtList.add(itemStack.save(new CompoundTag()));
            //}
        }

        return nbtList;
    }
}
