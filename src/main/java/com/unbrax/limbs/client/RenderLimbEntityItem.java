package com.unbrax.limbs.client;

import com.unbrax.limbs.ItemLimb;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderEntityItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/**
 * Yere düşen eşyaların çizimi. Uzuv eşyaları havada dönüp zıplamaz;
 * yerde, yan yatmış olarak sabit durur. Diğer tüm eşyalar vanilla gibi çizilir.
 */
public class RenderLimbEntityItem extends Render<EntityItem> {
    private final RenderEntityItem vanilla;

    public RenderLimbEntityItem(RenderManager manager) {
        super(manager);
        this.vanilla = new RenderEntityItem(manager, Minecraft.getMinecraft().getRenderItem());
        this.shadowSize = 0.15F;
    }

    @Override
    public void doRender(EntityItem entity, double x, double y, double z, float entityYaw, float partialTicks) {
        ItemStack stack = entity.getItem();
        if (!(stack.getItem() instanceof ItemLimb)) {
            vanilla.doRender(entity, x, y, z, entityYaw, partialTicks);
            return;
        }
        float lift = LimbItemRenderer.halfThickness(stack) + 0.02F;
        // Her uzuv için sabit (ama farklı) bir yön
        float yaw = (entity.getEntityId() * 47) % 360;

        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.alphaFunc(516, 0.1F);
        GlStateManager.enableBlend();
        RenderHelper.enableStandardItemLighting();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.translate((float) x, (float) y + lift, (float) z);
        GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(90.0F, 0.0F, 0.0F, 1.0F); // dikten yatığa
        LimbItemRenderer.drawCentered(stack);
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();

        super.doRender(entity, x, y, z, entityYaw, partialTicks);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityItem entity) {
        return TextureMap.LOCATION_BLOCKS_TEXTURE;
    }
}
