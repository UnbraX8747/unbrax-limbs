package com.unbrax.limbs.client;

import com.unbrax.limbs.LimbSlot;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;

import java.util.HashMap;
import java.util.Map;

/**
 * Skin dokusundan kol/bacak çizen küçük modeller (vanilla oyuncu modelinin birebir ölçüleri).
 * Pivot ve açıları çizim anında LayerLimbs verir.
 */
public final class LimbModels {
    private static final Map<Integer, ModelRenderer> CACHE = new HashMap<Integer, ModelRenderer>();

    private LimbModels() {
    }

    /**
     * @param slim    ince kol (alex)
     * @param legacy  64x32 eski skin düzeni (sol uzuvlar sağ uzvun aynası olarak çizilir)
     * @param overlay kol/pantolon ikinci katmanı (legacy'de yok -> null)
     */
    public static ModelRenderer get(LimbSlot slot, boolean slim, boolean legacy, boolean overlay) {
        if (legacy && overlay) {
            return null;
        }
        int key = slot.ordinal() | (slim ? 4 : 0) | (legacy ? 8 : 0) | (overlay ? 16 : 0);
        ModelRenderer r = CACHE.get(key);
        if (r == null) {
            r = build(slot, slim, legacy, overlay);
            CACHE.put(key, r);
        }
        return r;
    }

    private static ModelRenderer build(LimbSlot slot, boolean slim, boolean legacy, boolean overlay) {
        ModelBase base = new ModelBase() {
        };
        base.textureWidth = 64;
        base.textureHeight = legacy ? 32 : 64;

        float expand = overlay ? 0.25F : 0.0F;
        int u;
        int v;
        boolean mirror = false;

        switch (slot) {
            case RIGHT_ARM:
                u = 40;
                v = overlay ? 32 : 16;
                break;
            case LEFT_ARM:
                if (legacy) {
                    u = 40;
                    v = 16;
                    mirror = true;
                } else {
                    u = overlay ? 48 : 32;
                    v = 48;
                }
                break;
            case RIGHT_LEG:
                u = 0;
                v = overlay ? 32 : 16;
                break;
            default: // LEFT_LEG
                if (legacy) {
                    u = 0;
                    v = 16;
                    mirror = true;
                } else {
                    u = overlay ? 0 : 16;
                    v = 48;
                }
                break;
        }

        ModelRenderer r = new ModelRenderer(base, u, v);
        r.mirror = mirror;
        if (slot.isArm()) {
            int w = slim ? 3 : 4;
            float x = slot.left ? -1.0F : (slim ? -2.0F : -3.0F);
            r.addBox(x, -2.0F, -2.0F, w, 12, 4, expand);
        } else {
            r.addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, expand);
        }
        return r;
    }
}
