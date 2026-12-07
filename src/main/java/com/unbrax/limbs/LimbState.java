package com.unbrax.limbs;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Bir oyuncunun dört uzvunun durumu (capability içeriği).
 * NATURAL = kendi uzvu (kendi skini/morphu ile görünür)
 * MISSING = yok
 * FOREIGN = başkasından takılmış uzuv (donor skini ile görünür)
 */
public class LimbState {
    public static final int NATURAL = 0;
    public static final int MISSING = 1;
    public static final int FOREIGN = 2;

    private final int[] status = new int[4];
    private final LimbData[] foreign = new LimbData[4];

    public static LimbState get(EntityPlayer player) {
        if (player == null || UnbraXLimbs.LIMBS_CAP == null) {
            return null;
        }
        return player.getCapability(UnbraXLimbs.LIMBS_CAP, null);
    }

    public int status(LimbSlot slot) {
        return status[slot.ordinal()];
    }

    public boolean isPresent(LimbSlot slot) {
        return status[slot.ordinal()] != MISSING;
    }

    public LimbData getForeign(LimbSlot slot) {
        return foreign[slot.ordinal()];
    }

    public void setNatural(LimbSlot slot) {
        status[slot.ordinal()] = NATURAL;
        foreign[slot.ordinal()] = null;
    }

    public void setMissing(LimbSlot slot) {
        status[slot.ordinal()] = MISSING;
        foreign[slot.ordinal()] = null;
    }

    public void setForeign(LimbSlot slot, LimbData data) {
        status[slot.ordinal()] = FOREIGN;
        foreign[slot.ordinal()] = data;
    }

    public boolean hasAnyArm() {
        return isPresent(LimbSlot.LEFT_ARM) || isPresent(LimbSlot.RIGHT_ARM);
    }

    public int legCount() {
        int n = 0;
        if (isPresent(LimbSlot.LEFT_LEG)) {
            n++;
        }
        if (isPresent(LimbSlot.RIGHT_LEG)) {
            n++;
        }
        return n;
    }

    /** Hepsi kendi uzvu mu? (render ve senkron için hızlı kontrol) */
    public boolean isDefault() {
        for (int s : status) {
            if (s != NATURAL) {
                return false;
            }
        }
        return true;
    }

    public void reset() {
        for (LimbSlot slot : LimbSlot.values()) {
            setNatural(slot);
        }
    }

    public void copyFrom(LimbState other) {
        for (LimbSlot slot : LimbSlot.values()) {
            int i = slot.ordinal();
            status[i] = other.status[i];
            foreign[i] = other.foreign[i] == null ? null : other.foreign[i].copy();
        }
    }

    public NBTTagCompound toNBT() {
        NBTTagCompound t = new NBTTagCompound();
        t.setIntArray("status", status.clone());
        for (int i = 0; i < 4; i++) {
            if (status[i] == FOREIGN && foreign[i] != null) {
                t.setTag("foreign" + i, foreign[i].toNBT());
            }
        }
        return t;
    }

    public void fromNBT(NBTTagCompound t) {
        int[] arr = t.getIntArray("status");
        for (int i = 0; i < 4; i++) {
            int s = (arr != null && arr.length > i) ? arr[i] : NATURAL;
            status[i] = s;
            if (s == FOREIGN && t.hasKey("foreign" + i)) {
                foreign[i] = LimbData.fromNBT(t.getCompoundTag("foreign" + i));
            } else {
                foreign[i] = null;
                if (s == FOREIGN) {
                    status[i] = NATURAL;
                }
            }
        }
    }
}
