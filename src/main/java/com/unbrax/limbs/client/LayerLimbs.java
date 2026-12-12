package com.unbrax.limbs.client;

import com.unbrax.limbs.LimbData;
import com.unbrax.limbs.LimbSlot;
import com.unbrax.limbs.LimbState;
import com.unbrax.limbs.MorphBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Takılı yabancı uzuvları, bağışçının skini ile çizer.
 * Vanilla ModelPlayer'da: ana modelin kol/bacak açılarını kopyalar.
 * Blockbuster ModelCustom'da: limb.postRender ile uzvun yerine gider.
 */
public class LayerLimbs implements LayerRenderer<EntityLivingBase> {
    private final RenderLivingBase<?> renderer;

    public LayerLimbs(RenderLivingBase<?> renderer) {
        this.renderer = renderer;
    }

    @Override
    public void doRenderLayer(EntityLivingBase entity, float limbSwing, float limbSwingAmount, float partialTicks,
                              float ageInTicks, float netHeadYaw, float headPitch, float scale) {
        if (!(entity instanceof EntityPlayer)) {
            return;
        }
        LimbState st = LimbState.get((EntityPlayer) entity);
        if (st == null || st.isDefault()) {
            return;
        }
        ModelBase main = renderer.getMainModel();
        boolean vanilla = main instanceof ModelPlayer;
        boolean custom = !vanilla && MorphBridge.isCustomModel(main);
        if (!vanilla && !custom) {
            return;
        }

        for (LimbSlot slot : LimbSlot.values()) {
            if (st.status(slot) != LimbState.FOREIGN) {
                continue;
            }
            LimbData d = st.getForeign(slot);
            if (d == null) {
                continue;
            }
            ResourceLocation tex = SkinResolver.texture(d);
            boolean slim = SkinResolver.slim(d);
            Minecraft.getMinecraft().getTextureManager().bindTexture(tex);
            boolean legacy = isLegacyBound();

            ModelRenderer part = LimbModels.get(slot, slim, legacy, false);
            ModelRenderer wear = LimbModels.get(slot, slim, legacy, true);

            GlStateManager.pushMatrix();
            if (vanilla) {
                ModelRenderer src = source((ModelPlayer) main, slot);
                copyTransform(src, part);
                copyTransform(src, wear);
                fixPivot(part, slot, slim);
                fixPivot(wear, slot, slim);
            } else {
                ModelRenderer limb = MorphBridge.getLimb(main, slot.id);
                if (limb == null) {
                    GlStateManager.popMatrix();
                    continue;
                }
                limb.postRender(scale);
                if (Math.abs(limb.rotationPointX) < 0.5F && Math.abs(limb.rotationPointY) < 0.5F
                        && Math.abs(limb.rotationPointZ) < 0.5F) {
                    // Uzvun pivotu ayarlanmamış: vücudun ortasına çökmesin, yerine git
                    GlStateManager.translate(sideX(slot) * scale, baseY(slot, slim) * scale, 0.0F);
                } else {
                    // Morph modelinin kolu/bacağı farklı yerde duruyorsa takılan uzuv onunkiyle aynı yere otursun
                    alignToLimb(limb, slot, slim, scale);
                }
                zeroTransform(part);
                zeroTransform(wear);
            }
            part.render(scale);
            if (wear != null) {
                wear.render(scale);
            }
            GlStateManager.popMatrix();
        }
    }

    private static ModelRenderer source(ModelPlayer m, LimbSlot slot) {
        switch (slot) {
            case LEFT_ARM:
                return m.bipedLeftArm;
            case RIGHT_ARM:
                return m.bipedRightArm;
            case LEFT_LEG:
                return m.bipedLeftLeg;
            default:
                return m.bipedRightLeg;
        }
    }

    private static void copyTransform(ModelRenderer from, ModelRenderer to) {
        if (to == null) {
            return;
        }
        to.rotationPointX = from.rotationPointX;
        to.rotationPointY = from.rotationPointY;
        to.rotationPointZ = from.rotationPointZ;
        to.rotateAngleX = from.rotateAngleX;
        to.rotateAngleY = from.rotateAngleY;
        to.rotateAngleZ = from.rotateAngleZ;
    }

    /** Morph uzvunun kutusunun (ortası, üst kenarı) ile bizim kutuyu çakıştırır. */
    private static void alignToLimb(ModelRenderer limb, LimbSlot slot, boolean slim, float scale) {
        if (limb.cubeList == null || limb.cubeList.isEmpty()) {
            return;
        }
        ModelBox b = limb.cubeList.get(0);
        float lcx = (Math.min(b.posX1, b.posX2) + Math.max(b.posX1, b.posX2)) / 2.0F;
        float lcz = (Math.min(b.posZ1, b.posZ2) + Math.max(b.posZ1, b.posZ2)) / 2.0F;
        float ltop = Math.min(b.posY1, b.posY2);
        int w = slot.isArm() && slim ? 3 : 4;
        float ox = slot.isArm() ? (slot.left ? -1.0F : (slim ? -2.0F : -3.0F)) : -2.0F;
        float oy = slot.isArm() ? -2.0F : 0.0F;
        float ocx = ox + w / 2.0F;
        GlStateManager.translate((lcx - ocx) * scale, (ltop - oy) * scale, lcz * scale);
    }

    private static float sideX(LimbSlot slot) {
        float x = slot.isArm() ? 5.0F : 1.9F;
        return slot.left ? x : -x;
    }

    private static float baseY(LimbSlot slot, boolean slim) {
        return slot.isArm() ? (slim ? 2.5F : 2.0F) : 12.0F;
    }

    /** Pivot gövdenin ortasında (x~0) kalmışsa omuz/kalça yanına oturtur. */
    private static void fixPivot(ModelRenderer r, LimbSlot slot, boolean slim) {
        if (r == null) {
            return;
        }
        if (Math.abs(r.rotationPointX) < 0.5F) {
            r.rotationPointX = sideX(slot);
            if (Math.abs(r.rotationPointY) < 0.01F) {
                r.rotationPointY = baseY(slot, slim);
            }
        }
    }

    private static void zeroTransform(ModelRenderer r) {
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

    /** Bağlı texture 64x32 (eski skin düzeni) mi? */
    private static boolean isLegacyBound() {
        int w = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_WIDTH);
        int h = GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D, 0, GL11.GL_TEXTURE_HEIGHT);
        return w > 0 && h > 0 && h * 2 == w;
    }

    @Override
    public boolean shouldCombineTextures() {
        return false;
    }
}
