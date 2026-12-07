package com.unbrax.limbs.client;

import com.unbrax.limbs.ModRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

/** Envanterin üstündeki "Uzuvlar" sekmesi (zırh yerine kol/bacak panelini açar). */
public class GuiLimbTab extends GuiButton {
    public GuiLimbTab(int id, int x, int y) {
        super(id, x, y, 28, 26, "");
    }

    @Override
    public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
        if (!this.visible) {
            return;
        }
        this.hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
        boolean active = ClientEvents.isPanelOpen();
        int border = 0xFF373737;
        int fill = active ? 0xFFC6C6C6 : (this.hovered ? 0xFF9A9A9A : 0xFF7B7B7B);
        Gui.drawRect(this.x, this.y, this.x + this.width, this.y + this.height, border);
        Gui.drawRect(this.x + 1, this.y + 1, this.x + this.width - 1, this.y + this.height - 1, fill);

        GlStateManager.enableDepth();
        RenderHelper.enableGUIStandardItemLighting();
        mc.getRenderItem().renderItemAndEffectIntoGUI(new ItemStack(ModRegistry.CUTTER), this.x + 6, this.y + 5);
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableLighting();
    }
}
