package com.unbrax.limbs;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

import javax.annotation.Nullable;

public class LimbProvider implements ICapabilitySerializable<NBTTagCompound> {
    private final LimbState state = new LimbState();

    @Override
    public boolean hasCapability(Capability<?> capability, @Nullable EnumFacing facing) {
        return capability == UnbraXLimbs.LIMBS_CAP;
    }

    @Nullable
    @Override
    public <T> T getCapability(Capability<T> capability, @Nullable EnumFacing facing) {
        if (capability == UnbraXLimbs.LIMBS_CAP) {
            return UnbraXLimbs.LIMBS_CAP.cast(state);
        }
        return null;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        return state.toNBT();
    }

    @Override
    public void deserializeNBT(NBTTagCompound nbt) {
        state.fromNBT(nbt);
    }
}
