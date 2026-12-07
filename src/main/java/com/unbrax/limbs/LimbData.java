package com.unbrax.limbs;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;

/**
 * Bir uzvun "bağış yapan" (donor) bilgisi: uzuv kimin üzerindeydi, hangi skin ile görünecek.
 *
 * kind = "player" : oyuncu skini (isim/uuid ile istemcide çözülür)
 * kind = "skin"   : doğrudan texture (Blockbuster morph skin URL'si, resource location vb.)
 */
public class LimbData {
    public static final String KIND_PLAYER = "player";
    public static final String KIND_SKIN = "skin";

    public String kind = KIND_PLAYER;
    public String ownerName = "";
    public String ownerUuid = "";
    /** RLUtils.writeNbt çıktısı (string veya compound). kind=skin iken dolu. */
    public NBTBase skin = null;
    /** -1 bilinmiyor (oyuncu skininden çözülür), 0 kalın (steve), 1 ince (alex) */
    public int slim = -1;
    /** Eşya ipucunda gösterilen ad (morph adı / oyuncu adı) */
    public String label = "";

    public LimbData copy() {
        LimbData d = new LimbData();
        d.kind = kind;
        d.ownerName = ownerName;
        d.ownerUuid = ownerUuid;
        d.skin = skin == null ? null : skin.copy();
        d.slim = slim;
        d.label = label;
        return d;
    }

    public NBTTagCompound toNBT() {
        NBTTagCompound t = new NBTTagCompound();
        t.setString("kind", kind);
        t.setString("owner", ownerName);
        t.setString("ownerUuid", ownerUuid);
        t.setInteger("slim", slim);
        t.setString("label", label);
        if (skin != null) {
            t.setTag("skin", skin.copy());
        }
        return t;
    }

    public static LimbData fromNBT(NBTTagCompound t) {
        LimbData d = new LimbData();
        if (t == null) {
            return d;
        }
        d.kind = t.hasKey("kind") ? t.getString("kind") : KIND_PLAYER;
        d.ownerName = t.getString("owner");
        d.ownerUuid = t.getString("ownerUuid");
        d.slim = t.hasKey("slim") ? t.getInteger("slim") : -1;
        d.label = t.getString("label");
        if (t.hasKey("skin")) {
            d.skin = t.getTag("skin").copy();
        }
        return d;
    }
}
