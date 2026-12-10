package com.unbrax.limbs.client;

import com.unbrax.limbs.CommonProxy;
import com.unbrax.limbs.LimbState;
import com.unbrax.limbs.ModRegistry;
import com.unbrax.limbs.ItemLimb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.item.EntityItem;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

public class ClientProxy extends CommonProxy {

    @Override
    public void preInit() {
        // Yere düşen uzuvlar sabit, yatık dursun (diğer eşyalar vanilla çizilir).
        RenderingRegistry.registerEntityRenderingHandler(EntityItem.class, RenderLimbEntityItem::new);
    }

    @Override
    public void init() {
        MinecraftForge.EVENT_BUS.register(new ClientEvents());
        // Uzuv eşyaları düz ikon değil, sahibinin skiniyle çizilen gerçek kol/bacak olur.
        LimbItemRenderer itemRenderer = new LimbItemRenderer();
        for (ItemLimb limb : ModRegistry.LIMBS) {
            if (limb != null) {
                limb.setTileEntityItemStackRenderer(itemRenderer);
            }
        }
        // Vanilla oyuncu render'larına (steve + alex) yabancı uzuv katmanını ekle.
        // Blockbuster modelleri için katman ilk render'da ClientEvents içinde eklenir.
        for (RenderPlayer rp : Minecraft.getMinecraft().getRenderManager().getSkinMap().values()) {
            rp.addLayer(new LayerLimbs(rp));
        }
    }

    @Override
    public void handleSync(final int entityId, final NBTTagCompound tag) {
        final Minecraft mc = Minecraft.getMinecraft();
        mc.addScheduledTask(new Runnable() {
            @Override
            public void run() {
                if (mc.world == null) {
                    return;
                }
                Entity e = mc.world.getEntityByID(entityId);
                if (e instanceof EntityPlayer) {
                    LimbState s = LimbState.get((EntityPlayer) e);
                    if (s != null) {
                        s.fromNBT(tag);
                    }
                }
            }
        });
    }
}
