package com.unbrax.limbs;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ResourceLocation;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

/**
 * Metamorph / Blockbuster / McLib ile YANSIMA (reflection) üzerinden konuşur.
 * Bu sayede bu modun derlenmesi için o modların jar'larına ihtiyaç yoktur ve
 * o modlar yoksa mod yine çalışır (sadece morph skin desteği devre dışı kalır).
 */
public final class MorphBridge {
    private static final String CUSTOM_MORPH = "mchorse.blockbuster_pack.morphs.CustomMorph";
    private static final String PLAYER_MORPH = "mchorse.vanilla_pack.morphs.PlayerMorph";
    private static final String MODEL_CUSTOM = "mchorse.blockbuster.client.model.ModelCustom";
    private static final String MORPHING = "mchorse.metamorph.capabilities.morphing.Morphing";
    private static final String RLUTILS = "mchorse.mclib.utils.resources.RLUtils";

    private static Method modelGet;
    private static boolean modelGetFailed;

    private MorphBridge() {
    }

    // ------------------------------------------------------------------ sunucu / ortak

    /** Oyuncunun şu anki görünüşünü (morph dahil) uzuv verisine çevirir. */
    public static LimbData captureDonor(EntityPlayer player) {
        LimbData d = new LimbData();
        d.kind = LimbData.KIND_PLAYER;
        d.ownerName = player.getName();
        d.ownerUuid = player.getUniqueID().toString();
        d.label = player.getName();
        try {
            Class<?> morphing = Class.forName(MORPHING);
            Object cap = morphing.getMethod("get", EntityPlayer.class).invoke(null, player);
            if (cap == null) {
                return d;
            }
            Object morph = cap.getClass().getMethod("getCurrentMorph").invoke(cap);
            if (morph == null) {
                return d;
            }
            String display = null;
            try {
                Object n = morph.getClass().getMethod("getDisplayName").invoke(morph);
                display = n == null ? null : String.valueOf(n);
            } catch (Throwable ignored) {
                // isim şart değil
            }
            Class<?> customClass = Class.forName(CUSTOM_MORPH);
            Class<?> playerClass = Class.forName(PLAYER_MORPH);

            if (customClass.isInstance(morph)) {
                ResourceLocation skin = (ResourceLocation) getField(morph, "skin");
                Object model = getField(morph, "model");
                if (skin == null && model != null) {
                    skin = (ResourceLocation) getField(model, "defaultTexture");
                }
                if (skin != null) {
                    d.kind = LimbData.KIND_SKIN;
                    d.skin = writeNbt(skin);
                    d.slim = detectSlim(model);
                }
                if (display != null && !display.isEmpty()) {
                    d.label = display;
                }
            } else if (playerClass.isInstance(morph)) {
                Object profile = getField(morph, "profile");
                if (profile instanceof GameProfile) {
                    GameProfile gp = (GameProfile) profile;
                    if (gp.getName() != null) {
                        d.ownerName = gp.getName();
                        d.label = gp.getName();
                    }
                    if (gp.getId() != null) {
                        d.ownerUuid = gp.getId().toString();
                    }
                }
            } else if (display != null && !display.isEmpty()) {
                d.label = display;
            }
        } catch (Throwable ignored) {
            // Metamorph yok ya da API farklı: oyuncunun kendi skini kullanılır
        }
        return d;
    }

    /** Blockbuster modelinde kol genişliği 3 ise "ince" (alex) say. */
    private static int detectSlim(Object model) {
        try {
            if (model == null) {
                return -1;
            }
            Object limbs = getField(model, "limbs");
            if (limbs instanceof Map) {
                Object limb = ((Map<?, ?>) limbs).get("left_arm");
                if (limb == null) {
                    limb = ((Map<?, ?>) limbs).get("right_arm");
                }
                if (limb != null) {
                    Object size = getField(limb, "size");
                    if (size instanceof int[] && ((int[]) size).length > 0) {
                        return ((int[]) size)[0] == 3 ? 1 : 0;
                    }
                }
            }
        } catch (Throwable ignored) {
            // bilinmiyor
        }
        return -1;
    }

    public static NBTBase writeNbt(ResourceLocation rl) {
        try {
            Method m = Class.forName(RLUTILS).getMethod("writeNbt", ResourceLocation.class);
            Object r = m.invoke(null, rl);
            if (r instanceof NBTBase) {
                return (NBTBase) r;
            }
        } catch (Throwable ignored) {
            // düz string'e düş
        }
        return new NBTTagString(rl.toString());
    }

    // ------------------------------------------------------------------ istemci

    /** NBT'den texture konumu üretir (URL destekli: McLib RLUtils). */
    public static ResourceLocation createResource(NBTBase nbt) {
        try {
            Method m = Class.forName(RLUTILS).getMethod("create", NBTBase.class);
            Object r = m.invoke(null, nbt);
            if (r instanceof ResourceLocation) {
                return (ResourceLocation) r;
            }
        } catch (Throwable ignored) {
            // aşağıya düş
        }
        if (nbt instanceof NBTTagString) {
            String s = ((NBTTagString) nbt).getString();
            try {
                return new ResourceLocation(s);
            } catch (Throwable ignored) {
                // geçersiz
            }
        }
        return new ResourceLocation("minecraft", "textures/entity/steve.png");
    }

    public static boolean isCustomModel(ModelBase model) {
        return model != null && MODEL_CUSTOM.equals(model.getClass().getName());
    }

    /** Blockbuster ModelCustom içinden isimle uzuv (ModelRenderer) alır. */
    public static ModelRenderer getLimb(ModelBase model, String name) {
        if (modelGetFailed || model == null) {
            return null;
        }
        try {
            if (modelGet == null) {
                modelGet = model.getClass().getMethod("get", String.class);
            }
            Object r = modelGet.invoke(model, name);
            return r instanceof ModelRenderer ? (ModelRenderer) r : null;
        } catch (java.lang.reflect.InvocationTargetException t) {
            return null; // bu isimde uzuv yok
        } catch (Throwable t) {
            modelGetFailed = true;
            return null;
        }
    }

    // ------------------------------------------------------------------ yardımcılar

    private static Object getField(Object obj, String name) {
        try {
            Field f = obj.getClass().getField(name);
            return f.get(obj);
        } catch (Throwable t) {
            return null;
        }
    }
}
