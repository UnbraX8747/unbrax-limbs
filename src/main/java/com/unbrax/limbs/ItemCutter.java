package com.unbrax.limbs;

import net.minecraft.item.Item;

/**
 * Kesici: Elde görünmez (model JSON'unda hand scale ~0), envanterde kırmızı çarpılı kol olarak görünür.
 * Bir oyuncuya vurunca uzuvlarını sırayla koparır (mantık CommonEvents içinde).
 */
public class ItemCutter extends Item {
    public ItemCutter() {
        setMaxStackSize(1);
        setUnlocalizedName("unbrax_cutter");
        setRegistryName(UnbraXLimbs.MODID, "unbrax_cutter");
    }
}
