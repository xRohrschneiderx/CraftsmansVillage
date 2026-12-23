package com.bettertrading.client;

import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.StatCollector;

import org.lwjgl.opengl.GL11;

import com.bettertrading.Config;
import com.bettertrading.container.ContainerMarketStall.Entry;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Gemeinsame Zeichenhilfen der Marktstand-Fenster. */
@SideOnly(Side.CLIENT)
abstract class GuiStallBase extends GuiContainer {

    GuiStallBase(Container container) {
        super(container);
    }

    protected GuiTheme theme() {
        return GuiTheme.get(Config.darkMode);
    }

    protected static String professionName(Entry e) {
        if (e.profession < 0) return I18n.format("bettertrading.profession.none");
        String key = "bettertrading.profession." + e.profession;
        if (StatCollector.canTranslate(key)) return StatCollector.translateToLocal(key);
        return I18n.format("bettertrading.profession.other", e.profession);
    }

    protected static String traderName(Entry e) {
        return e.name == null || e.name.isEmpty() ? professionName(e) : e.name;
    }

    protected static boolean inside(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    protected void item(ItemStack stack, int x, int y) {
        if (stack == null) return;
        itemRender.zLevel = 100.0F;
        itemRender.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), stack, x, y);
        itemRender.renderItemOverlayIntoGUI(fontRendererObj, mc.getTextureManager(), stack, x, y);
        itemRender.zLevel = 0.0F;
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    protected void ghost(GuiTheme th, int slotIndex, ItemStack need) {
        Slot s = (Slot) inventorySlots.inventorySlots.get(slotIndex);
        if (s.getHasStack()) return;
        item(need, s.xDisplayPosition, s.yDisplayPosition);
        GL11.glPushMatrix();
        GL11.glTranslatef(0, 0, 250);
        GL11.glDisable(GL11.GL_LIGHTING);
        int overlay = (th.slotFill & 0x00FFFFFF) | 0x99000000;
        drawRect(s.xDisplayPosition, s.yDisplayPosition, s.xDisplayPosition + 16, s.yDisplayPosition + 16, overlay);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    protected static void panel(GuiTheme th, int x, int y, int w, int h) {
        drawRect(x, y, x + w, y + h, th.border);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, th.panelLight);
        drawRect(x + 2, y + 2, x + w - 1, y + h - 1, th.panelDark);
        drawRect(x + 2, y + 2, x + w - 2, y + h - 2, th.panel);
    }

    protected static void slot(GuiTheme th, int x, int y, int s) {
        drawRect(x, y, x + s, y + s, th.slotDark);
        drawRect(x + 1, y + 1, x + s, y + s, th.slotLight);
        drawRect(x + 1, y + 1, x + s - 1, y + s - 1, th.slotFill);
    }

    protected static void inset(GuiTheme th, int x, int y, int w, int h) {
        drawRect(x, y, x + w, y + h, th.listDark);
        drawRect(x + 1, y + 1, x + w, y + h, th.listLight);
        drawRect(x + 1, y + 1, x + w - 1, y + h - 1, th.listFill);
    }

    /** Pfeil nach rechts; x = linker Rand, cy = Mitte, len = Gesamtlaenge. */
    protected static void arrow(int x, int cy, int color, int len) {
        int head = 5;
        drawRect(x, cy - 1, x + len - head, cy + 1, color);
        for (int k = 0; k < head; k++) {
            drawRect(x + len - head + k, cy - head + k + 1, x + len - head + k + 1, cy + head - k, color);
        }
    }

    protected static void scrollbar(GuiTheme th, int x, int y, int h, int total, int visible, int scroll) {
        if (total <= visible) return;
        int barH = Math.max(8, h * visible / total);
        int barY = y + (h - barH) * scroll / (total - visible);
        drawRect(x, y, x + 2, y + h, th.scrollTrack);
        drawRect(x, barY, x + 2, barY + barH, th.scrollThumb);
    }
}
