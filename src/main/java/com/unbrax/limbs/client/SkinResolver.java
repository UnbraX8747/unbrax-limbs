package com.unbrax.limbs.client;

import com.unbrax.limbs.LimbData;
import com.unbrax.limbs.MorphBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.ResourceLocation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Uzuv verisinden (LimbData) istemcide texture ve kol tipini (ince/kalın) çözer. */
public final class SkinResolver {
    private static final Map<String, ResourceLocation> CACHE = new HashMap<String, ResourceLocation>();

    private SkinResolver() {
    }

    public static ResourceLocation texture(LimbData d) {
        if (LimbData.KIND_SKIN.equals(d.kind) && d.skin != null) {
            String key = d.skin.toString();
            ResourceLocation rl = CACHE.get(key);
            if (rl == null) {
                rl = MorphBridge.createResource(d.skin);
                CACHE.put(key, rl);
            }
            return rl;
        }
        NetworkPlayerInfo info = info(d);
        if (info != null) {
            return info.getLocationSkin();
        }
        return DefaultPlayerSkin.getDefaultSkin(uuid(d));
    }

    /** true = ince kol (alex), false = kalın kol (steve) */
    public static boolean slim(LimbData d) {
        if (d.slim >= 0) {
            return d.slim == 1;
        }
        NetworkPlayerInfo info = info(d);
        if (info != null) {
            return "slim".equals(info.getSkinType());
        }
        return "slim".equals(DefaultPlayerSkin.getSkinType(uuid(d)));
    }

    private static UUID uuid(LimbData d) {
        try {
            if (d.ownerUuid != null && !d.ownerUuid.isEmpty()) {
                return UUID.fromString(d.ownerUuid);
            }
        } catch (IllegalArgumentException ignored) {
            // varsayılan
        }
        return new UUID(0L, 0L);
    }

    private static NetworkPlayerInfo info(LimbData d) {
        NetHandlerPlayClient conn = Minecraft.getMinecraft().getConnection();
        if (conn == null) {
            return null;
        }
        NetworkPlayerInfo info = null;
        try {
            if (d.ownerUuid != null && !d.ownerUuid.isEmpty()) {
                info = conn.getPlayerInfo(UUID.fromString(d.ownerUuid));
            }
        } catch (IllegalArgumentException ignored) {
            // isimle dene
        }
        if (info == null && d.ownerName != null && !d.ownerName.isEmpty()) {
            info = conn.getPlayerInfo(d.ownerName);
        }
        return info;
    }

    /** Kullanılmayan import uyarısını önlemek için küçük yardımcı. */
    @SuppressWarnings("unused")
    private static Class<?> keep() {
        return AbstractClientPlayer.class;
    }
}
