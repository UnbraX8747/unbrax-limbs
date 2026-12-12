package com.unbrax.limbs.client;

import com.unbrax.limbs.ItemLimb;
import com.unbrax.limbs.LimbData;
import com.unbrax.limbs.LimbSlot;
import com.unbrax.limbs.LimbState;
import com.unbrax.limbs.MorphBridge;
import com.unbrax.limbs.ModRegistry;
import com.unbrax.limbs.net.Net;
import com.unbrax.limbs.net.PacketLimbClick;
import com.unbrax.limbs.net.PacketPickup;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelPlayer;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderLivingBase;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.MovementInput;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.client.event.InputUpdateEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderSpecificHandEvent;
import net.minecraftforge.fml.client.config.GuiUtils;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

public class ClientEvents {
    private static final int TAB_ID = 7731;
    private static boolean panelOpen = false;

    private final Set<Object> hooked = Collections.newSetFromMap(new WeakHashMap<Object, Boolean>());
    private final List<ModelRenderer> hidden = new ArrayList<ModelRenderer>();

    public static boolean isPanelOpen() {
        return panelOpen;
    }

    // ================================================================== Envanter sekmesi + panel

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent e) {
        if (e.getGui() instanceof GuiInventory) {
            panelOpen = false;
        }
    }

    @SubscribeEvent
    public void onInitGui(GuiScreenEvent.InitGuiEvent.Post e) {
        if (e.getGui() instanceof GuiInventory) {
            GuiInventory gui = (GuiInventory) e.getGui();
            e.getButtonList().add(new GuiLimbTab(TAB_ID, gui.getGuiLeft() + 2, gui.getGuiTop() - 26));
        }
    }

    @SubscribeEvent
    public void onAction(GuiScreenEvent.ActionPerformedEvent.Post e) {
        if (e.getButton() instanceof GuiLimbTab) {
            panelOpen = !panelOpen;
        }
    }

    private ItemStack displayStack(LimbSlot slot, LimbState st, EntityPlayer p) {
        int status = st.status(slot);
        if (status == LimbState.MISSING) {
            return ItemStack.EMPTY;
        }
        LimbData d;
        if (status == LimbState.FOREIGN && st.getForeign(slot) != null) {
            d = st.getForeign(slot);
        } else {
            d = new LimbData();
            d.ownerName = p.getName();
            d.ownerUuid = p.getUniqueID().toString();
            d.label = p.getName();
        }
        return ItemLimb.create(slot, d);
    }

    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Post e) {
        if (!panelOpen || !(e.getGui() instanceof GuiInventory)) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        GuiInventory gui = (GuiInventory) e.getGui();
        LimbState st = LimbState.get(mc.player);
        if (st == null) {
            return;
        }
        int left = gui.getGuiLeft();
        int top = gui.getGuiTop();
        int mx = e.getMouseX();
        int my = e.getMouseY();

        GlStateManager.pushMatrix();
        GlStateManager.disableLighting();
        GlStateManager.clear(GL11.GL_DEPTH_BUFFER_BIT);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        Gui.drawRect(left + 7, top + 7, left + 25, top + 79, 0xFFC6C6C6);

        List<String> tooltip = null;
        for (int i = 0; i < 4; i++) {
            LimbSlot slot = LimbSlot.byIndex(i);
            int sx = left + 8;
            int sy = top + 8 + i * 18;
            Gui.drawRect(sx - 1, sy - 1, sx + 17, sy + 17, 0xFF373737);
            Gui.drawRect(sx, sy, sx + 17, sy + 17, 0xFFFFFFFF);
            Gui.drawRect(sx, sy, sx + 16, sy + 16, 0xFF8B8B8B);

            ItemStack stack = displayStack(slot, st, mc.player);
            if (!stack.isEmpty()) {
                RenderHelper.enableGUIStandardItemLighting();
                mc.getRenderItem().zLevel = 100.0F;
                mc.getRenderItem().renderItemAndEffectIntoGUI(stack, sx, sy);
                mc.getRenderItem().zLevel = 0.0F;
                RenderHelper.disableStandardItemLighting();
            }
            if (mx >= sx && mx < sx + 16 && my >= sy && my < sy + 16) {
                Gui.drawRect(sx, sy, sx + 16, sy + 16, 0x80FFFFFF);
                if (stack.isEmpty()) {
                    tooltip = new ArrayList<String>();
                    tooltip.add(TextFormatting.GRAY + slotName(slot) + " (yok)");
                    tooltip.add(TextFormatting.DARK_GRAY + "İmleçte uzuv varken tıkla: tak");
                } else {
                    tooltip = new ArrayList<String>(stack.getTooltip(mc.player, ITooltipFlag.TooltipFlags.NORMAL));
                    tooltip.add(TextFormatting.DARK_GRAY + "Boş imleçle tıkla: çıkar");
                }
            }
        }
        if (tooltip != null) {
            GuiUtils.drawHoveringText(tooltip, mx, my, gui.width, gui.height, -1, mc.fontRenderer);
        }
        GlStateManager.enableDepth();
        GlStateManager.popMatrix();
    }

    private static String slotName(LimbSlot slot) {
        switch (slot) {
            case LEFT_ARM:
                return "Sol Kol";
            case RIGHT_ARM:
                return "Sağ Kol";
            case LEFT_LEG:
                return "Sol Bacak";
            default:
                return "Sağ Bacak";
        }
    }

    @SubscribeEvent
    public void onGuiMouse(GuiScreenEvent.MouseInputEvent.Pre e) {
        if (!panelOpen || !(e.getGui() instanceof GuiInventory)) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        GuiInventory gui = (GuiInventory) e.getGui();
        int mx = Mouse.getEventX() * gui.width / mc.displayWidth;
        int my = gui.height - Mouse.getEventY() * gui.height / mc.displayHeight - 1;
        int left = gui.getGuiLeft();
        int top = gui.getGuiTop();
        if (mx >= left + 7 && mx < left + 25 && my >= top + 7 && my < top + 79) {
            e.setCanceled(true);
            if (Mouse.getEventButtonState() && (Mouse.getEventButton() == 0 || Mouse.getEventButton() == 1)) {
                int idx = (my - (top + 7)) / 18;
                if (idx >= 0 && idx < 4) {
                    Net.CHANNEL.sendToServer(new PacketLimbClick(idx));
                }
            }
        }
    }

    // ================================================================== Yerdeki uzvu alma (shift + sağ tık)

    @SubscribeEvent
    public void onWorldClick(MouseEvent e) {
        if (e.getButton() != 1 || !e.isButtonstate()) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null || mc.player == null || mc.world == null || !mc.player.isSneaking()) {
            return;
        }
        LimbState st = LimbState.get(mc.player);
        if (st == null || !st.hasAnyArm()) {
            return;
        }
        EntityItem target = findLimbTarget(mc);
        if (target != null) {
            e.setCanceled(true);
            Net.CHANNEL.sendToServer(new PacketPickup(target.getEntityId()));
        }
    }

    private EntityItem findLimbTarget(Minecraft mc) {
        EntityPlayerSP p = mc.player;
        double reach = 4.5D;
        Vec3d eye = p.getPositionEyes(1.0F);
        Vec3d look = p.getLook(1.0F);
        Vec3d end = eye.add(look.x * reach, look.y * reach, look.z * reach);

        double blockDist = Double.MAX_VALUE;
        RayTraceResult block = mc.world.rayTraceBlocks(eye, end, false, true, false);
        if (block != null && block.hitVec != null) {
            blockDist = eye.squareDistanceTo(block.hitVec);
        }

        EntityItem best = null;
        double bestDist = Double.MAX_VALUE;
        List<EntityItem> items = mc.world.getEntitiesWithinAABB(EntityItem.class, p.getEntityBoundingBox().grow(reach + 1.0D));
        for (EntityItem ei : items) {
            if (!(ei.getItem().getItem() instanceof ItemLimb)) {
                continue;
            }
            AxisAlignedBB bb = ei.getEntityBoundingBox().grow(0.2D);
            double d;
            if (bb.contains(eye)) {
                d = 0.0D;
            } else {
                RayTraceResult r = bb.calculateIntercept(eye, end);
                if (r == null || r.hitVec == null) {
                    continue;
                }
                d = eye.squareDistanceTo(r.hitVec);
            }
            if (d < bestDist && d <= blockDist) {
                bestDist = d;
                best = ei;
            }
        }
        return best;
    }

    // ================================================================== Hareket (bacaklar)

    @SubscribeEvent
    public void onInput(InputUpdateEvent e) {
        EntityPlayer p = e.getEntityPlayer();
        LimbState st = LimbState.get(p);
        if (st == null) {
            return;
        }
        int legs = st.legCount();
        MovementInput in = e.getMovementInput();
        if (legs == 0) {
            // Hiç bacak yok: yürüyemez, zıplayamaz.
            in.moveForward = 0.0F;
            in.moveStrafe = 0.0F;
            in.forwardKeyDown = false;
            in.backKeyDown = false;
            in.leftKeyDown = false;
            in.rightKeyDown = false;
            in.jump = false;
        } else if (legs == 1) {
            // Tek bacak: koşamaz (hız < 0.8 koşu başlatmaz) ve yürürken otomatik zıplar.
            in.moveForward = Math.max(-0.7F, Math.min(0.7F, in.moveForward));
            in.moveStrafe = Math.max(-0.7F, Math.min(0.7F, in.moveStrafe));
            boolean moving = in.moveForward != 0.0F || in.moveStrafe != 0.0F;
            if (moving && p.onGround && !p.isInWater() && !p.isInLava() && !p.isRiding()) {
                in.jump = true;
            }
        }
    }

    // ================================================================== Birinci şahıs el

    @SubscribeEvent
    public void onHand(RenderSpecificHandEvent e) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null) {
            return;
        }
        LimbState st = LimbState.get(mc.player);
        if (st == null) {
            return;
        }
        EnumHandSide side = e.getHand() == EnumHand.MAIN_HAND ? mc.player.getPrimaryHand() : mc.player.getPrimaryHand().opposite();
        LimbSlot slot = side == EnumHandSide.RIGHT ? LimbSlot.RIGHT_ARM : LimbSlot.LEFT_ARM;
        if (!st.isPresent(slot)) {
            e.setCanceled(true);
        }
    }

    // ================================================================== Render: eksik uzuvları gizle

    private void restoreHidden() {
        for (ModelRenderer r : hidden) {
            r.showModel = true;
        }
        hidden.clear();
    }

    private void hide(ModelRenderer r) {
        if (r != null && r.showModel) {
            r.showModel = false;
            hidden.add(r);
        }
    }

    @SubscribeEvent
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void onRenderPre(RenderLivingEvent.Pre e) {
        restoreHidden();
        EntityLivingBase ent = e.getEntity();
        if (!(ent instanceof EntityPlayer)) {
            return;
        }
        RenderLivingBase renderer = e.getRenderer();
        ModelBase model = renderer.getMainModel();
        boolean custom = MorphBridge.isCustomModel(model);
        if (custom && hooked.add(renderer)) {
            // Blockbuster'ın render nesnesine bir kez katmanımızı ekle.
            renderer.addLayer(new LayerLimbs(renderer));
        }
        LimbState st = LimbState.get((EntityPlayer) ent);
        if (st == null || st.isDefault()) {
            return;
        }
        for (LimbSlot slot : LimbSlot.values()) {
            if (st.status(slot) == LimbState.NATURAL) {
                continue;
            }
            if (model instanceof ModelPlayer) {
                hidePlayerParts((ModelPlayer) model, slot);
            } else if (custom) {
                hideCustomParts(model, slot);
            }
        }
    }

    @SubscribeEvent
    public void onRenderPost(RenderLivingEvent.Post e) {
        restoreHidden();
    }

    private void hidePlayerParts(ModelPlayer m, LimbSlot slot) {
        switch (slot) {
            case LEFT_ARM:
                hide(m.bipedLeftArm);
                hide(m.bipedLeftArmwear);
                break;
            case RIGHT_ARM:
                hide(m.bipedRightArm);
                hide(m.bipedRightArmwear);
                break;
            case LEFT_LEG:
                hide(m.bipedLeftLeg);
                hide(m.bipedLeftLegwear);
                break;
            default:
                hide(m.bipedRightLeg);
                hide(m.bipedRightLegwear);
                break;
        }
    }

    private void hideCustomParts(ModelBase model, LimbSlot slot) {
        String base = slot.id;
        // Uzvun kendisi ve ikinci katmanı (kol: sleeve, bacak: pants/pant) için olası adlar
        String side = slot.left ? "left" : "right";
        String[] names = slot.isArm()
                ? new String[]{base, base + "wear", base + "_wear", base + "_shoe", base + "_sleeve", base + "_overlay",
                base + "_layer", base + "2", base + "_2", base + "_outer", side + "_sleeve", side + "sleeve",
                side + "_arm_wear", side + "_arm_layer", side + "_arm_overlay"}
                : new String[]{base, base + "wear", base + "_wear", base + "_shoe", base + "_sleeve", base + "_overlay",
                base + "_layer", base + "2", base + "_2", base + "_outer", side + "_pants", side + "pants",
                side + "_pant", side + "_trouser", side + "_leg_wear", side + "_leg_layer", side + "_leg_overlay"};
        for (String n : names) {
            hide(MorphBridge.getLimb(model, n));
        }
    }

    // ================================================================== Kolsuz: eldeki eşya görünmesin

    /** Çizim süresince gizlenen elde-tutulan eşyalar: {oyuncu, 0=ana el/1=yan el, eşya} */
    private final java.util.List<Object[]> hiddenHeld = new java.util.ArrayList<Object[]>();

    /** Ana el hangi koldaysa o kol yoksa true. */
    private static boolean armGone(EntityPlayer p, EnumHand hand) {
        LimbState st = LimbState.get(p);
        if (st == null) {
            return false;
        }
        boolean rightSide = (p.getPrimaryHand() == EnumHandSide.RIGHT) == (hand == EnumHand.MAIN_HAND);
        return !st.isPresent(rightSide ? LimbSlot.RIGHT_ARM : LimbSlot.LEFT_ARM);
    }

    /**
     * Kolu olmayan elde tutulan eşya çizilmez (vanilla, Blockbuster ve Metamorph dahil).
     * Kare başında eşyalar geçici boşaltılır, dünya çizimi bitince (arayüz çizilmeden) geri konur.
     */
    @SubscribeEvent
    public void onRenderTick(net.minecraftforge.fml.common.gameevent.TickEvent.RenderTickEvent e) {
        if (e.phase == net.minecraftforge.fml.common.gameevent.TickEvent.Phase.START) {
            hideHeldForFrame();
        } else {
            restoreHeld();
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onOverlayStart(net.minecraftforge.client.event.RenderGameOverlayEvent.Pre e) {
        restoreHeld();
    }

    private void hideHeldForFrame() {
        restoreHeld();
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.world == null) {
            return;
        }
        for (EntityPlayer p : mc.world.playerEntities) {
            if (p == null) {
                continue;
            }
            if (armGone(p, EnumHand.MAIN_HAND)) {
                ItemStack st = p.inventory.mainInventory.get(p.inventory.currentItem);
                if (!st.isEmpty()) {
                    hiddenHeld.add(new Object[]{p, 0, st});
                    p.inventory.mainInventory.set(p.inventory.currentItem, ItemStack.EMPTY);
                }
            }
            if (armGone(p, EnumHand.OFF_HAND)) {
                ItemStack st = p.inventory.offHandInventory.get(0);
                if (!st.isEmpty()) {
                    hiddenHeld.add(new Object[]{p, 1, st});
                    p.inventory.offHandInventory.set(0, ItemStack.EMPTY);
                }
            }
        }
    }

    private void restoreHeld() {
        if (hiddenHeld.isEmpty()) {
            return;
        }
        for (Object[] h : hiddenHeld) {
            EntityPlayer p = (EntityPlayer) h[0];
            ItemStack st = (ItemStack) h[2];
            if ((Integer) h[1] == 0) {
                p.inventory.mainInventory.set(p.inventory.currentItem, st);
            } else {
                p.inventory.offHandInventory.set(0, st);
            }
        }
        hiddenHeld.clear();
    }

    /** Birinci şahıs: kolu olmayan elin (eşya + kol) çizimi tamamen iptal. */
    @SubscribeEvent
    public void onRenderHand(RenderSpecificHandEvent e) {
        EntityPlayer me = Minecraft.getMinecraft().player;
        if (me != null && armGone(me, e.getHand())) {
            e.setCanceled(true);
        }
    }

    // ================================================================== Bacaksız: yerde yat

    private boolean lyingPushed = false;
    private double lyingX;
    private double lyingY;
    private double lyingZ;
    private float lyingAlpha;
    private EntityPlayer lyingPlayer;
    private boolean nameShifted = false;
    private static final float LIE_LIFT = 0.22F;

    /** İki bacağı da olmayan oyuncuyu havada değil, yerde yüzüstü yatık çizer. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void onPlayerPre(RenderPlayerEvent.Pre e) {
        lyingPushed = false;
        EntityPlayer p = e.getEntityPlayer();
        if (p == null || p.isPlayerSleeping() || p.isRiding() || p.isSpectator()) {
            return;
        }
        LimbState st = LimbState.get(p);
        if (st == null || st.legCount() > 0) {
            return;
        }
        Entity view = Minecraft.getMinecraft().getRenderViewEntity();
        if (view == null) {
            return;
        }
        float pt = e.getPartialRenderTick();
        double vx = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt;
        double vy = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt;
        double vz = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;
        lyingX = p.lastTickPosX + (p.posX - p.lastTickPosX) * pt - vx;
        lyingY = p.lastTickPosY + (p.posY - p.lastTickPosY) * pt - vy;
        lyingZ = p.lastTickPosZ + (p.posZ - p.lastTickPosZ) * pt - vz;
        float diff = MathHelper.wrapDegrees(p.renderYawOffset - p.prevRenderYawOffset);
        float yaw = p.prevRenderYawOffset + diff * pt;
        lyingAlpha = 180.0F - yaw;
        lyingPlayer = p;

        GlStateManager.pushMatrix();
        GlStateManager.translate(lyingX, lyingY + LIE_LIFT, lyingZ);
        GlStateManager.rotate(lyingAlpha, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(-90.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-lyingAlpha, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-lyingX, -lyingY, -lyingZ);
        lyingPushed = true;
    }

    /** Başka bir mod (örn. Metamorph) çizimi iptal ederse Post gelmez; matrisi burada geri al. */
    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onPlayerPreLate(RenderPlayerEvent.Pre e) {
        if (lyingPushed && e.isCanceled()) {
            GlStateManager.popMatrix();
            lyingPushed = false;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    public void onPlayerPost(RenderPlayerEvent.Post e) {
        if (lyingPushed) {
            GlStateManager.popMatrix();
            lyingPushed = false;
        }
    }

    /** İsim etiketi yatmasın, oyuncunun üstünde dik kalsın. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    @SuppressWarnings("rawtypes")
    public void onNameTagPre(RenderLivingEvent.Specials.Pre e) {
        nameShifted = false;
        if (!lyingPushed || e.getEntity() != lyingPlayer) {
            return;
        }
        GlStateManager.pushMatrix();
        GlStateManager.translate(lyingX, lyingY, lyingZ);
        GlStateManager.rotate(lyingAlpha, 0.0F, 1.0F, 0.0F);
        GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
        GlStateManager.rotate(-lyingAlpha, 0.0F, 1.0F, 0.0F);
        GlStateManager.translate(-lyingX, -lyingY - LIE_LIFT, -lyingZ);
        nameShifted = true;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = true)
    @SuppressWarnings("rawtypes")
    public void onNameTagPost(RenderLivingEvent.Specials.Post e) {
        if (nameShifted) {
            GlStateManager.popMatrix();
            nameShifted = false;
        }
    }

    /** Kullanılmayan import uyarısı olmasın diye. */
    @SuppressWarnings("unused")
    private static Object keep() {
        return ModRegistry.CUTTER;
    }
}
