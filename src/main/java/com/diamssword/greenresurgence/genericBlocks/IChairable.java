package com.diamssword.greenresurgence.genericBlocks;

import com.diamssword.greenresurgence.entities.ChairEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public interface IChairable {
    public float sittingHeight();
    public boolean canUse();
    default public void sit(Player entity, BlockPos pos){
        var c=new ChairEntity(entity.level(),pos,this);
        entity.level().addFreshEntity(c);
        entity.startRiding(c);
    }
}
