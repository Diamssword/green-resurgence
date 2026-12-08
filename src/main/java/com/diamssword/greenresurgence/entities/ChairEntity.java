package com.diamssword.greenresurgence.entities;

import com.diamssword.greenresurgence.MEntities;
import com.diamssword.greenresurgence.genericBlocks.IChairable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

public class ChairEntity extends Entity {
    IChairable chair;
    public ChairEntity(EntityType<? extends Entity> entityType, Level world) {
        super(entityType, world);
    }
    public ChairEntity(Level world, BlockPos pos, IChairable chair) {
        this(MEntities.CHAIR, world);
        this.chair=chair;
        this.setPos(pos.getX()+0.5,pos.getY()+0.5,pos.getZ()+0.5);
        this.xo = pos.getX()+0.5;
        this.yo = pos.getY()+0.5;
        this.zo = pos.getZ()+0.5;
    }
    @Override
    public void tick()
    {
        super.tick();
        if(!hasExactlyOnePlayerPassenger() && !this.level().isClientSide)
        {
           this.discard();
        }
        if(this.chair==null)
        {
            var st=this.level().getBlockState(this.blockPosition());
            if(st.getBlock() instanceof IChairable)
            {
                this.chair= (IChairable) st.getBlock();
            }
        }
    }
    @Override
    protected void defineSynchedData() {
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag nbt) {
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag nbt) {
    }
    protected Entity.MovementEmission getMovementEmission() {
        return MovementEmission.NONE;
    }
    public boolean canCollideWith(Entity other) {
        return false;
    }
    public boolean canBeCollidedWith() {
        return false;
    }

    public boolean isPushable() {
        return false;
    }
    public double getPassengersRidingOffset() {return chair !=null?chair.sittingHeight():0.0f;}
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

}
