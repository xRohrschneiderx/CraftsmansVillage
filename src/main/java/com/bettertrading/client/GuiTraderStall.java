package com.bettertrading.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;

import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.bettertrading.container.ContainerMarketStall.Entry;
import com.bettertrading.container.ContainerTraderStall;
import com.bettertrading.network.MessageSelectTrade;
import com.bettertrading.network.Network;
import com.bettertrading.trade.TraderCapture;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Links die Angebote des Haendlers in der Mitte, rechts Ein-/Ausgang fuer Gefaesse, Handel und Inventar. */
@SideOnly(Side.CLIENT)
public class GuiTraderStall extends GuiStallBase {

    private static final int OFF_X = 8, OFF_Y = 33, OFF_W = 98, ROW_H = 20, ROWS = 7;
    private static final int RX = ContainerTraderStall.RIGHT_X;
    private static final int CAPTURE_Y = ContainerTraderStall.CAPTURE_Y, TRADE_Y = ContainerTraderStall.STALL_TRADE_Y;

    private final ContainerTraderStall c;
    private int scroll;

    public GuiTraderStall(ContainerTraderStall container) {
        super(container);
        c = container;
        xSize = RX + 176;
        ySize = 180;
    }

    /** Anzahl der Angebote; Zeile 0 zeigt das neueste. */
    private int offers() {
        Entry e = c.trader();
        return e == null || e.recipes == null ? 0 : e.recipes.size();
    }

    private int indexOfRow(int row) {
        return offers() - 1 - scroll - row;
    }

    private MerchantRecipe recipe(int index) {
        return (MerchantRecipe) c.trader().recipes.get(index);
    }

    /** Angebot unter der Maus oder -1. */
    private int offerAt(int rx, int ry) {
        if (!inside(rx, ry, OFF_X, OFF_Y, OFF_W, ROWS * ROW_H)) return -1;
        return indexOfRow((ry - OFF_Y) / ROW_H);
    }

    private void clampScroll() {
        scroll = Math.max(0, Math.min(scroll, offers() - ROWS));
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        clampScroll();
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) {
        int index = button == 0 ? offerAt(mx - guiLeft, my - guiTop) : -1;
        if (index < 0) {
            super.mouseClicked(mx, my, button);
            return;
        }
        mc.getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
        int id = c.trader().id;
        c.selectLocal(id, index);
        Network.CHANNEL.sendToServer(new MessageSelectTrade(c.windowId, id, index));
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        scroll += wheel > 0 ? -1 : 1;
        clampScroll();
    }

    // ------------------------------------------------------------ Zeichnen

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mx, int my) {
        GuiTheme th = theme();
        int l = guiLeft, t = guiTop;
        panel(th, l, t, xSize, ySize);
        drawRect(l + 4, t + 16, l + xSize - 4, t + 17, th.panelDark);
        inset(th, l + OFF_X - 1, t + OFF_Y - 1, OFF_W + 2, ROWS * ROW_H + 2);

        for (int row = 0; row < ROWS && indexOfRow(row) >= 0; row++) {
            int index = indexOfRow(row), y = t + OFF_Y + row * ROW_H;
            if (index == c.selIndex) drawRect(l + OFF_X, y, l + OFF_X + OFF_W, y + ROW_H, th.rowSelected);
            else if (inside(mx, my, l + OFF_X, y, OFF_W, ROW_H))
                drawRect(l + OFF_X, y, l + OFF_X + OFF_W, y + ROW_H, th.rowHover);
            if (recipe(index).isRecipeDisabled()) drawRect(l + OFF_X, y, l + OFF_X + OFF_W, y + ROW_H, th.rowDisabled);
            drawRect(l + OFF_X, y + ROW_H - 1, l + OFF_X + OFF_W, y + ROW_H, th.separator);
            arrow(l + OFF_X + 46, y + ROW_H / 2, th.arrow, 16);
        }
        scrollbar(th, l + OFF_X + OFF_W - 3, t + OFF_Y, ROWS * ROW_H, offers(), ROWS, scroll);

        for (Object obj : inventorySlots.inventorySlots) {
            Slot s = (Slot) obj;
            slot(th, l + s.xDisplayPosition - 1, t + s.yDisplayPosition - 1, 18);
        }
        arrow(l + RX + 83, t + CAPTURE_Y + 8, th.arrow, 20);
        MerchantRecipe cur = c.currentRecipe();
        arrow(l + RX + 88, t + TRADE_Y + 8, cur != null && cur.isRecipeDisabled() ? 0xFFC02020 : th.arrow, 18);
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mx, int my) {
        GuiTheme th = theme();
        Entry e = c.trader();
        String title = e == null ? I18n.format("bettertrading.stall.empty")
            : traderName(e).equals(professionName(e)) ? traderName(e) : traderName(e) + " - " + professionName(e);
        title = fontRendererObj.trimStringToWidth(title, xSize - 16);
        fontRendererObj.drawString(title, (xSize - fontRendererObj.getStringWidth(title)) / 2, 6, th.title);
        fontRendererObj.drawString(I18n.format("bettertrading.gui.offers"), OFF_X, 21, th.title);
        fontRendererObj.drawString(I18n.format("bettertrading.stall.capture"), RX + 8, 20, th.title);
        fontRendererObj.drawString(I18n.format("bettertrading.gui.trade"), RX + 8, 52, th.title);
        fontRendererObj.drawString(I18n.format("container.inventory"), RX + 8, ySize - 94, th.title);

        if (offers() == 0) {
            fontRendererObj
                .drawSplitString(
                    I18n.format(
                        e != null ? "bettertrading.gui.no_offers"
                            : TraderCapture.netEnabled ? "bettertrading.stall.hint"
                                : "bettertrading.stall.hint_no_net"),
                    OFF_X + 4,
                    OFF_Y + 4,
                    OFF_W - 8,
                    th.emptyText);
        }

        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();
        for (int row = 0; row < ROWS && indexOfRow(row) >= 0; row++) {
            MerchantRecipe r = recipe(indexOfRow(row));
            int y = OFF_Y + row * ROW_H + 1;
            item(r.getItemToBuy(), OFF_X + 4, y);
            if (r.hasSecondItemToBuy()) item(r.getSecondItemToBuy(), OFF_X + 24, y);
            item(r.getItemToSell(), OFF_X + 70, y);
        }
        MerchantRecipe cur = c.currentRecipe();
        if (cur != null) {
            ghost(th, 0, cur.getItemToBuy());
            if (cur.hasSecondItemToBuy()) ghost(th, 1, cur.getSecondItemToBuy());
        }
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        super.drawScreen(mx, my, partialTicks);
        int rx = mx - guiLeft, ry = my - guiTop;
        Slot in = (Slot) inventorySlots.inventorySlots.get(ContainerTraderStall.SLOT_IN);
        if (!in.getHasStack() && inside(rx, ry, in.xDisplayPosition, in.yDisplayPosition, 16, 16)) {
            List<String> lines = new ArrayList<>();
            Collections.addAll(
                lines,
                I18n.format("bettertrading.stall.input_filled"),
                I18n.format("bettertrading.stall.input_empty"));
            drawHoveringText(lines, mx, my, fontRendererObj);
            return;
        }
        int index = offerAt(rx, ry);
        if (index < 0) return;
        MerchantRecipe r = recipe(index);
        int col = rx - OFF_X;
        ItemStack hovered = col >= 4 && col < 20 ? r.getItemToBuy()
            : col >= 24 && col < 40 ? r.getSecondItemToBuy() : col >= 70 && col < 86 ? r.getItemToSell() : null;
        if (hovered != null) renderToolTip(hovered, mx, my);
        else if (r.isRecipeDisabled()) drawHoveringText(
            Collections.singletonList("\u00a7c" + I18n.format("bettertrading.gui.sold_out")),
            mx,
            my,
            fontRendererObj);
    }
}
