package com.bettertrading.client;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.ResourceLocation;
import net.minecraft.village.MerchantRecipe;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import com.bettertrading.Config;
import com.bettertrading.container.ContainerMarketStall;
import com.bettertrading.container.ContainerMarketStall.Entry;
import com.bettertrading.network.MessageSelectTrade;
import com.bettertrading.network.MessageSetRange;
import com.bettertrading.network.Network;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Links: "Alle Haendler" + Haendler im Umkreis (Name, darunter Beruf).
 * Mitte: Angebote (neuestes oben). Rechts: Bezahl-/Ergebnis-Slots und Inventar.
 */
@SideOnly(Side.CLIENT)
public class GuiMarketStall extends GuiStallBase {

    /** Kopfzeile mit Dorfnamen, darunter die Spaltentitel. */
    private static final int HEADER_Y = 6, TITLE_Y = 20;
    private static final int LIST_X = 6, LIST_Y = 31, LIST_W = 90, ROW_H = 22, LIST_ROWS = 6;
    /** Suchfeld ueber der Angebotsliste */
    private static final int SEARCH_Y = 31, SEARCH_H = 12;
    private static final int OFF_X = 102, OFF_Y = 46, OFF_W = 114, OFF_ROW_H = 20, OFF_ROWS = 6;
    private static final int TX = ContainerMarketStall.TRADE_X;
    private static final int TY = ContainerMarketStall.TRADE_Y;
    private static final int BTN_SIZE = 12;
    /** Radius-Steuerung unter der Haendlerliste: [-] Radius: 32 [+] */
    private static final int RANGE_BTN = 11, RANGE_Y = LIST_Y + LIST_ROWS * ROW_H + 2;
    private static final int RANGE_MINUS_X = LIST_X - 1, RANGE_PLUS_X = LIST_X + LIST_W + 1 - RANGE_BTN;

    /** Eine Zeile der Angebotsliste. */
    private static final class Offer {

        final Entry trader;
        final int index;

        Offer(Entry trader, int index) {
            this.trader = trader;
            this.index = index;
        }

        MerchantRecipe recipe() {
            return (MerchantRecipe) trader.recipes.get(index);
        }
    }

    private final ContainerMarketStall c;
    private int traderScroll, offerScroll;
    /** true = Angebote aller Haendler zeigen */
    private boolean showAll = true;
    private GuiTextField search;

    public GuiMarketStall(ContainerMarketStall container) {
        super(container);
        this.c = container;
        xSize = TX + 176;
        ySize = 180;
    }

    @Override
    public void initGui() {
        super.initGui();
        Keyboard.enableRepeatEvents(true);
        String old = search == null ? "" : search.getText();
        search = new GuiTextField(fontRendererObj, guiLeft + OFF_X + 3, guiTop + SEARCH_Y + 2, OFF_W - 6, SEARCH_H - 2);
        search.setEnableBackgroundDrawing(false);
        search.setMaxStringLength(40);
        search.setText(old);
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
        Keyboard.enableRepeatEvents(false);
    }

    // ------------------------------------------------------------ Daten

    private List<Entry> traders() {
        return new ArrayList<>(c.entries.values());
    }

    /** Zeilen der Traderliste: Zeile 0 = "Alle Haendler", danach die Haendler. */
    private int traderRows() {
        return c.entries.size() + 1;
    }

    /** Angebote fuer die aktuelle Ansicht, jeweils neuestes zuerst, gefiltert nach dem Suchtext. */
    private List<Offer> offers() {
        List<Offer> all = new ArrayList<>();
        if (showAll) {
            for (Entry e : c.entries.values()) addOffers(all, e);
        } else if (c.selectedEntry() != null) {
            addOffers(all, c.selectedEntry());
        }
        String q = search == null ? ""
            : search.getText()
                .trim()
                .toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return all;
        List<Offer> out = new ArrayList<>();
        for (Offer o : all) if (matches(o, q)) out.add(o);
        return out;
    }

    /** Sucht in Item-Namen (inkl. Verzauberungen), Haendlername und Beruf. */
    private boolean matches(Offer o, String q) {
        MerchantRecipe r = o.recipe();
        if (traderName(o.trader).toLowerCase(Locale.ROOT)
            .contains(q)
            || professionName(o.trader).toLowerCase(Locale.ROOT)
                .contains(q))
            return true;
        return itemMatches(r.getItemToBuy(), q) || itemMatches(r.getSecondItemToBuy(), q)
            || itemMatches(r.getItemToSell(), q);
    }

    /** Suchtext je ItemStack (Name + Tooltip). Neue Daten vom Server bringen neue Stacks, alte fallen weg. */
    private final Map<ItemStack, String> searchCache = new WeakHashMap<>();

    private boolean itemMatches(ItemStack s, String q) {
        if (s == null) return false;
        String text = searchCache.get(s);
        if (text == null) {
            StringBuilder sb = new StringBuilder();
            try {
                for (Object line : s.getTooltip(mc.thePlayer, false)) sb.append(line)
                    .append('\n');
            } catch (RuntimeException ex) {
                sb.append(s.getDisplayName());
            }
            text = EnumChatFormatting.getTextWithoutFormattingCodes(sb.toString())
                .toLowerCase(Locale.ROOT);
            searchCache.put(s, text);
        }
        return text.contains(q);
    }

    private static void addOffers(List<Offer> out, Entry e) {
        if (e.recipes == null) return;
        for (int i = e.recipes.size() - 1; i >= 0; i--) out.add(new Offer(e, i));
    }

    private int totalOffers() {
        int n = 0;
        for (Entry e : c.entries.values()) if (e.recipes != null) n += e.recipes.size();
        return n;
    }

    private boolean overThemeButton(int rx, int ry) {
        return inside(rx, ry, xSize - BTN_SIZE - 5, 4, BTN_SIZE, BTN_SIZE);
    }

    private void clampScroll() {
        traderScroll = Math.max(0, Math.min(traderScroll, traderRows() - LIST_ROWS));
        offerScroll = Math.max(0, Math.min(offerScroll, offers().size() - OFF_ROWS));
    }

    // ------------------------------------------------------------ Aktionen

    private void click() {
        mc.getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
    }

    private void selectTrader(int id) {
        showAll = false;
        c.selectLocal(id, -1);
        offerScroll = 0;
        Network.CHANNEL.sendToServer(new MessageSelectTrade(c.windowId, id, -1));
    }

    private void changeRange(int delta) {
        int r = Math.max(1, Math.min(c.maxRange, c.range + delta));
        if (r == c.range) return;
        click();
        c.range = r; // sofort anzeigen; der Server bestaetigt mit der neuen Haendlerliste
        Network.CHANNEL.sendToServer(new MessageSetRange(c.windowId, r));
    }

    private void selectOffer(Offer o) {
        c.selectLocal(o.trader.id, o.index);
        Network.CHANNEL.sendToServer(new MessageSelectTrade(c.windowId, o.trader.id, o.index));
    }

    @Override
    public void updateScreen() {
        super.updateScreen();
        search.updateCursorCounter();
        // Einzelansicht, aber Haendler weg -> zurueck auf "Alle"
        if (!showAll && c.selectedEntry() == null) showAll = true;
        clampScroll();
    }

    @Override
    protected void keyTyped(char ch, int key) {
        // Solange das Suchfeld aktiv ist, gehen Tasten (auch "E") ins Feld statt das Fenster zu schliessen.
        if (search.isFocused() && key != Keyboard.KEY_ESCAPE) {
            if (search.textboxKeyTyped(ch, key)) offerScroll = 0;
            return;
        }
        super.keyTyped(ch, key);
    }

    @Override
    protected void mouseClicked(int mx, int my, int button) {
        int rx = mx - guiLeft, ry = my - guiTop;
        if (inside(rx, ry, OFF_X - 1, SEARCH_Y, OFF_W + 2, SEARCH_H)) {
            if (button == 1) { // Rechtsklick leert die Suche
                search.setText("");
                offerScroll = 0;
            }
            search.setFocused(true);
            return;
        }
        search.setFocused(false);
        if (button == 0 && overThemeButton(rx, ry)) {
            click();
            Config.setDarkMode(!Config.darkMode);
            return;
        }
        if (button == 0 && inside(rx, ry, RANGE_MINUS_X, RANGE_Y, RANGE_BTN, RANGE_BTN)) {
            changeRange(-(isShiftKeyDown() ? 5 : 1));
            return;
        }
        if (button == 0 && inside(rx, ry, RANGE_PLUS_X, RANGE_Y, RANGE_BTN, RANGE_BTN)) {
            changeRange(isShiftKeyDown() ? 5 : 1);
            return;
        }
        if (button == 0 && inside(rx, ry, LIST_X, LIST_Y, LIST_W, LIST_ROWS * ROW_H)) {
            int row = traderScroll + (ry - LIST_Y) / ROW_H;
            if (row == 0) {
                click();
                showAll = true;
                offerScroll = 0;
            } else if (row < traderRows()) {
                click();
                selectTrader(traders().get(row - 1).id);
            }
            return;
        }
        if (button == 0 && inside(rx, ry, OFF_X, OFF_Y, OFF_W, OFF_ROWS * OFF_ROW_H)) {
            int idx = offerScroll + (ry - OFF_Y) / OFF_ROW_H;
            List<Offer> list = offers();
            if (idx < list.size()) {
                click();
                selectOffer(list.get(idx));
            }
            return;
        }
        super.mouseClicked(mx, my, button);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int step = wheel > 0 ? -1 : 1;
        int mx = Mouse.getEventX() * width / mc.displayWidth - guiLeft;
        int my = height - Mouse.getEventY() * height / mc.displayHeight - 1 - guiTop;
        if (inside(mx, my, LIST_X, LIST_Y, LIST_W, LIST_ROWS * ROW_H)) traderScroll += step;
        else if (inside(mx, my, OFF_X, OFF_Y, OFF_W, OFF_ROWS * OFF_ROW_H)) offerScroll += step;
        clampScroll();
    }

    // ------------------------------------------------------------ Zeichnen

    @Override
    protected void drawGuiContainerBackgroundLayer(float partialTicks, int mx, int my) {
        GuiTheme th = theme();
        int l = guiLeft, t = guiTop;
        panel(th, l, t, xSize, ySize);
        inset(th, l + LIST_X - 1, t + LIST_Y - 1, LIST_W + 2, LIST_ROWS * ROW_H + 2);
        inset(th, l + OFF_X - 1, t + OFF_Y - 1, OFF_W + 2, OFF_ROWS * OFF_ROW_H + 2);
        inset(th, l + OFF_X - 1, t + SEARCH_Y, OFF_W + 2, SEARCH_H);
        if (search.isFocused()) drawRect(
            l + OFF_X,
            t + SEARCH_Y + SEARCH_H - 2,
            l + OFF_X + OFF_W,
            t + SEARCH_Y + SEARCH_H - 1,
            th.rowSelected);

        // Trennlinie unter der Kopfzeile
        drawRect(l + 4, t + TITLE_Y - 4, l + xSize - 4, t + TITLE_Y - 3, th.panelDark);

        // Haendlerzeilen
        List<Entry> tr = traders();
        for (int i = 0; i < LIST_ROWS && traderScroll + i < traderRows(); i++) {
            int row = traderScroll + i;
            int y = t + LIST_Y + i * ROW_H;
            boolean sel = row == 0 ? showAll : !showAll && tr.get(row - 1).id == c.selMerchant;
            if (sel) drawRect(l + LIST_X, y, l + LIST_X + LIST_W, y + ROW_H, th.rowSelected);
            else if (inside(mx, my, l + LIST_X, y, LIST_W, ROW_H))
                drawRect(l + LIST_X, y, l + LIST_X + LIST_W, y + ROW_H, th.rowHover);
            drawRect(l + LIST_X, y + ROW_H - 1, l + LIST_X + LIST_W, y + ROW_H, th.separator);
        }
        scrollbar(th, l + LIST_X + LIST_W - 3, t + LIST_Y, LIST_ROWS * ROW_H, traderRows(), LIST_ROWS, traderScroll);

        // Angebotszeilen
        List<Offer> offers = offers();
        for (int i = 0; i < OFF_ROWS && offerScroll + i < offers.size(); i++) {
            Offer o = offers.get(offerScroll + i);
            int y = t + OFF_Y + i * OFF_ROW_H;
            if (o.trader.id == c.selMerchant && o.index == c.selIndex)
                drawRect(l + OFF_X, y, l + OFF_X + OFF_W, y + OFF_ROW_H, th.rowSelected);
            else if (inside(mx, my, l + OFF_X, y, OFF_W, OFF_ROW_H))
                drawRect(l + OFF_X, y, l + OFF_X + OFF_W, y + OFF_ROW_H, th.rowHover);
            if (o.recipe()
                .isRecipeDisabled()) drawRect(l + OFF_X, y, l + OFF_X + OFF_W, y + OFF_ROW_H, th.rowDisabled);
            arrow(l + OFF_X + 41, y + OFF_ROW_H / 2, th.arrow, 13);
        }
        scrollbar(th, l + OFF_X + OFF_W - 3, t + OFF_Y, OFF_ROWS * OFF_ROW_H, offers.size(), OFF_ROWS, offerScroll);

        // Handelsbereich
        slot(th, l + TX + 120 - 5, t + TY - 5, 26);
        for (Object obj : inventorySlots.inventorySlots) {
            Slot s = (Slot) obj;
            slot(th, l + s.xDisplayPosition - 1, t + s.yDisplayPosition - 1, 18);
        }
        MerchantRecipe cur = c.currentRecipe();
        boolean disabled = cur != null && cur.isRecipeDisabled();
        arrow(l + TX + 88, t + TY + 8, disabled ? 0xFFC02020 : th.arrow, 18);

        // Radius-Knoepfe
        rangeButton(th, l + RANGE_MINUS_X, t + RANGE_Y, mx, my, c.range > 1);
        rangeButton(th, l + RANGE_PLUS_X, t + RANGE_Y, mx, my, c.range < c.maxRange);

        // Hell/Dunkel-Schalter
        int bx = l + xSize - BTN_SIZE - 5, by = t + 4;
        slot(th, bx, by, BTN_SIZE);
        if (inside(mx, my, bx, by, BTN_SIZE, BTN_SIZE))
            drawRect(bx + 1, by + 1, bx + BTN_SIZE - 1, by + BTN_SIZE - 1, th.rowHover);
        if (Config.darkMode) {
            // Sonne -> zum Hellmodus wechseln
            drawRect(bx + 4, by + 4, bx + 8, by + 8, 0xFFFFD040);
            drawRect(bx + 5, by + 2, bx + 7, by + 3, 0xFFFFD040);
            drawRect(bx + 5, by + 9, bx + 7, by + 10, 0xFFFFD040);
            drawRect(bx + 2, by + 5, bx + 3, by + 7, 0xFFFFD040);
            drawRect(bx + 9, by + 5, bx + 10, by + 7, 0xFFFFD040);
        } else {
            // Mond -> zum Dunkelmodus wechseln
            drawRect(bx + 3, by + 3, bx + 9, by + 9, 0xFF3A3A60);
            drawRect(bx + 5, by + 2, bx + 10, by + 7, th.slotFill);
        }
    }

    @Override
    protected void drawGuiContainerForegroundLayer(int mx, int my) {
        GuiTheme th = theme();
        List<Entry> tr = traders();
        // Ueberschrift: Name des Dorfes
        String header = c.villageName == null || c.villageName.isEmpty() ? I18n.format("bettertrading.gui.no_village")
            : I18n.format("bettertrading.gui.village", c.villageName);
        header = fontRendererObj.trimStringToWidth(header, xSize - 40);
        fontRendererObj.drawString(
            "\u00a7l" + header,
            (xSize - fontRendererObj.getStringWidth("\u00a7l" + header)) / 2,
            HEADER_Y,
            th.title);

        fontRendererObj.drawString(I18n.format("bettertrading.gui.traders", tr.size()), LIST_X, TITLE_Y, th.title);
        fontRendererObj.drawString(I18n.format("bettertrading.gui.offers"), OFF_X, TITLE_Y, th.title);
        fontRendererObj.drawString(I18n.format("bettertrading.gui.trade"), TX + 8, TITLE_Y, th.title);
        fontRendererObj.drawString(I18n.format("container.inventory"), TX + 8, ySize - 94, th.title);

        // Suchfeld (Platzhalter, wenn leer)
        GL11.glPushMatrix();
        GL11.glTranslatef(-guiLeft, -guiTop, 0);
        search.setTextColor(th.text);
        search.drawTextBox();
        GL11.glPopMatrix();
        if (search.getText()
            .isEmpty() && !search.isFocused()) {
            fontRendererObj.drawString(I18n.format("bettertrading.gui.search"), OFF_X + 3, SEARCH_Y + 2, th.emptyText);
        }

        // Haendlerliste: Name, darunter Beruf
        for (int i = 0; i < LIST_ROWS && traderScroll + i < traderRows(); i++) {
            int row = traderScroll + i;
            int y = LIST_Y + i * ROW_H;
            String line1, line2, right = "", right2 = "";
            if (row == 0) {
                line1 = I18n.format("bettertrading.gui.all_traders");
                line2 = I18n.format("bettertrading.gui.offer_count", totalOffers());
            } else {
                Entry e = tr.get(row - 1);
                line1 = traderName(e);
                line2 = professionName(e);
                right = e.distance + "m";
                right2 = I18n.format("bettertrading.gui.offer_short", e.recipes == null ? 0 : e.recipes.size());
            }
            int rw = fontRendererObj.getStringWidth(right);
            int rw2 = fontRendererObj.getStringWidth(right2);
            fontRendererObj
                .drawString(fontRendererObj.trimStringToWidth(line1, LIST_W - rw - 10), LIST_X + 3, y + 2, th.text);
            fontRendererObj.drawString(
                fontRendererObj.trimStringToWidth(line2, LIST_W - rw2 - 10),
                LIST_X + 3,
                y + 12,
                th.subText);
            if (!right.isEmpty()) fontRendererObj.drawString(right, LIST_X + LIST_W - rw - 5, y + 2, th.distance);
            if (!right2.isEmpty()) fontRendererObj.drawString(right2, LIST_X + LIST_W - rw2 - 5, y + 12, th.offerCount);
        }

        // Radius-Steuerung unter der Haendlerliste
        String radius = I18n.format("bettertrading.gui.radius", c.range);
        fontRendererObj
            .drawString(radius, LIST_X + (LIST_W - fontRendererObj.getStringWidth(radius)) / 2, RANGE_Y + 2, th.title);
        symbol(th, "-", RANGE_MINUS_X, c.range > 1);
        symbol(th, "+", RANGE_PLUS_X, c.range < c.maxRange);

        List<Offer> offers = offers();
        if (tr.isEmpty()) {
            fontRendererObj.drawSplitString(
                I18n.format("bettertrading.gui.no_traders", c.range),
                OFF_X + 3,
                OFF_Y + 4,
                OFF_W - 6,
                th.emptyText);
        } else if (offers.isEmpty()) {
            fontRendererObj.drawSplitString(
                I18n.format("bettertrading.gui.no_offers"),
                OFF_X + 3,
                OFF_Y + 4,
                OFF_W - 6,
                th.emptyText);
        }

        // In der "Alle"-Ansicht: Haendlername in jeder Angebotszeile (halbe Groesse)
        if (showAll) {
            GL11.glPushMatrix();
            GL11.glScalef(0.5F, 0.5F, 1F);
            for (int i = 0; i < OFF_ROWS && offerScroll + i < offers.size(); i++) {
                Offer o = offers.get(offerScroll + i);
                int y = OFF_Y + i * OFF_ROW_H;
                int x = OFF_X + 78;
                int w = (OFF_W - 78 - 4) * 2;
                fontRendererObj.drawString(
                    fontRendererObj.trimStringToWidth(traderName(o.trader), w),
                    x * 2,
                    (y + 5) * 2,
                    th.text);
                fontRendererObj.drawString(
                    fontRendererObj.trimStringToWidth(professionName(o.trader), w),
                    x * 2,
                    (y + 11) * 2,
                    th.subText);
            }
            GL11.glPopMatrix();
        }

        // Angebots-Items
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < OFF_ROWS && offerScroll + i < offers.size(); i++) {
            MerchantRecipe r = offers.get(offerScroll + i)
                .recipe();
            int y = OFF_Y + i * OFF_ROW_H + 2;
            item(r.getItemToBuy(), OFF_X + 3, y);
            if (r.hasSecondItemToBuy()) item(r.getSecondItemToBuy(), OFF_X + 21, y);
            item(r.getItemToSell(), OFF_X + 58, y);
        }

        // Vorschau der benoetigten Items in leeren Bezahl-Slots
        MerchantRecipe cur = c.currentRecipe();
        if (cur != null) {
            ghost(th, 0, cur.getItemToBuy());
            if (cur.hasSecondItemToBuy()) ghost(th, 1, cur.getSecondItemToBuy());
        }
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);

        // "NEU" am neuesten Angebot eines Haendlers (Einzelansicht: oberste Zeile)
        if (!showAll && !offers.isEmpty() && offerScroll == 0) {
            GL11.glPushMatrix();
            GL11.glTranslatef(0, 0, 300);
            GL11.glScalef(0.5F, 0.5F, 1F);
            fontRendererObj.drawStringWithShadow(
                I18n.format("bettertrading.gui.new"),
                (OFF_X + 78) * 2,
                (OFF_Y + 8) * 2,
                0x80FF80);
            GL11.glPopMatrix();
        }
    }

    @Override
    public void drawScreen(int mx, int my, float partialTicks) {
        super.drawScreen(mx, my, partialTicks);
        int rx = mx - guiLeft, ry = my - guiTop;

        if (overThemeButton(rx, ry)) {
            drawHoveringText(
                Collections.singletonList(
                    I18n.format(Config.darkMode ? "bettertrading.gui.light_mode" : "bettertrading.gui.dark_mode")),
                mx,
                my,
                fontRendererObj);
            return;
        }

        // Tooltips fuer die Items in der Angebotsliste
        if (!inside(rx, ry, OFF_X, OFF_Y, OFF_W, OFF_ROWS * OFF_ROW_H)) return;
        List<Offer> offers = offers();
        int d = offerScroll + (ry - OFF_Y) / OFF_ROW_H;
        if (d >= offers.size()) return;
        Offer o = offers.get(d);
        MerchantRecipe r = o.recipe();
        int col = rx - OFF_X;
        ItemStack hovered = null;
        if (col >= 3 && col < 19) hovered = r.getItemToBuy();
        else if (col >= 21 && col < 37 && r.hasSecondItemToBuy()) hovered = r.getSecondItemToBuy();
        else if (col >= 58 && col < 74) hovered = r.getItemToSell();
        if (hovered != null) {
            renderToolTip(hovered, mx, my);
        } else {
            List<String> lines = new ArrayList<>();
            lines.add(traderName(o.trader) + " - " + professionName(o.trader));
            lines.add("\u00a77" + o.trader.distance + "m");
            if (r.isRecipeDisabled()) lines.add("\u00a7c" + I18n.format("bettertrading.gui.sold_out"));
            drawHoveringText(lines, mx, my, fontRendererObj);
        }
    }

    private static void rangeButton(GuiTheme th, int x, int y, int mx, int my, boolean enabled) {
        slot(th, x, y, RANGE_BTN);
        if (enabled && inside(mx, my, x, y, RANGE_BTN, RANGE_BTN))
            drawRect(x + 1, y + 1, x + RANGE_BTN - 1, y + RANGE_BTN - 1, th.rowHover);
    }

    /** Beschriftung eines Radius-Knopfs (im Vordergrund-Layer, relative Koordinaten). */
    private void symbol(GuiTheme th, String s, int x, boolean enabled) {
        int w = fontRendererObj.getStringWidth(s);
        fontRendererObj.drawString(s, x + (RANGE_BTN - w + 1) / 2, RANGE_Y + 2, enabled ? th.text : th.emptyText);
    }
}
