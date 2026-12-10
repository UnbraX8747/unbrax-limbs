package com.unbrax.limbs.client;

import com.unbrax.limbs.ItemLimb;
import com.unbrax.limbs.LimbData;
import com.unbrax.limbs.LimbSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.tileentity.TileEntityItemStackRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Uzuv eşyasını (envanter, elde, yerde) düz ikon yerine gerçek kol/bacak olarak,
 * uzvun sahibinin skiniyle çizer. Böylece kimin uzvu olduğu görünür.
 */
public class LimbItemRenderer extends TileEntityItemStackRenderer {

    @Override
    public void renderByItem(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemLimb)) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.enableRescaleNormal();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA,
                GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
                GlStateManager.DestFactor.ZERO);
        GlStateManager.translate(0.5F, 0.5F, 0.5F);
        drawCentered(stack);
        GlStateManager.disableRescaleNormal();
        GlStateManager.popMatrix();
    }

    /** Uzvun yarı kalınlığı (blok birimi): yerde yatarken zemine oturtmak için. */
    public static float halfThickness(ItemStack stack) {
        if (!(stack.getItem() instanceof ItemLimb)) {
            return 0.125F;
        }
        LimbSlot slot = ((ItemLimb) stack.getItem()).slot;
        LimbData d = ItemLimb.readData(stack);
        int w = slot.isArm() && SkinResolver.slim(d) ? 3 : 4;
        return (w / 2.0F) * 0.0625F;
    }

    /**
     * Uzvu, o anki matrisin orijininde ortalanmış olarak (dik, uzun ekseni Y) çizer.
     * Skin: uzvun sahibinin skini.
     */
    public static void drawCentered(ItemStack stack) {
        LimbSlot slot = ((ItemLimb) stack.getItem()).slot;
        LimbData d = ItemLimb.readData(stack);

        ResourceLocation tex = SkinResolver.texture(d);
        boolean slim = SkinResolver.slim(d);
        Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
        boolean legacy = isLegacyBound();

        ModelRenderer part = LimbModels.get(slot, slim, legacy, false);
        ModelRenderer wear = LimbModels.get(slot, slim, legacy, true);
        zero(part);
        zero(wear);

        // Modelin kutusunun ortası (piksel): kol x ortası ve y ortası, bacak y ortası
        float cx = 0.0F;
        float cy;
        if (slot.isArm()) {
            int w = slim ? 3 : 4;
            float x = slot.left ? -1.0F : (slim ? -2.0F : -3.0F);
            cx = x + w / 2.0F;
            cy = 4.0F;
        } else {
            cy = 6.0F;
        }

        GlStateManager.pushMatrix();
        GlStateManager.scale(1.0F, -1.0F, -1.0F);
        GlStateManager.translate(-cx * 0.0625F, -cy * 0.0625F, 0.0F);
        part.render(0.0625F);
        if (wear != null) {
            wear.render(0.0625F);
        }
        GlStateManager.popMatrix();
    }

    private static void zero(ModelRenderer r) {
        if (r == null) {
            return;
        }
        r.rotationPointX = 0.0F;
        r.rotationPointY = 0.0F;
        r.rotationPointZ = 0.0F;
        r.rotateAngleX = 0.0F;
        r.rotateAngleY = 0.0F;
        r.rotateAngleZ = 0.0F;
    }

    private static boolean isLegacyBound() {
        int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        return w > 0 && h > 0 && h * 2 == w;
    }
}
