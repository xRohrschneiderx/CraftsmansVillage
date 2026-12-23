package com.bettertrading.client;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Farben fuer Hell- und Dunkelmodus des Marktstand-Fensters. */
@SideOnly(Side.CLIENT)
public final class GuiTheme {

    public final int border, panel, panelLight, panelDark;
    public final int listFill, listDark, listLight;
    public final int slotFill, slotDark, slotLight;
    public final int title, text, subText, emptyText, distance;
    public final int rowSelected, rowHover, rowDisabled, separator;
    public final int arrow, scrollTrack, scrollThumb;
    public final int offerCount;

    private GuiTheme(int[] c) {
        int i = 0;
        border = c[i++];
        panel = c[i++];
        panelLight = c[i++];
        panelDark = c[i++];
        listFill = c[i++];
        listDark = c[i++];
        listLight = c[i++];
        slotFill = c[i++];
        slotDark = c[i++];
        slotLight = c[i++];
        title = c[i++];
        text = c[i++];
        subText = c[i++];
        emptyText = c[i++];
        distance = c[i++];
        rowSelected = c[i++];
        rowHover = c[i++];
        rowDisabled = c[i++];
        separator = c[i++];
        arrow = c[i++];
        scrollTrack = c[i++];
        scrollThumb = c[i++];
        offerCount = c[i++];
    }

    public static final GuiTheme LIGHT = new GuiTheme(
        new int[] { 0xFF000000, 0xFFC6C6C6, 0xFFFFFFFF, 0xFF555555, // Rahmen
            0xFFE9E9E9, 0xFF373737, 0xFFFFFFFF, // Listen
            0xFF8B8B8B, 0xFF373737, 0xFFFFFFFF, // Slots
            0x404040, 0x202020, 0x6A6A6A, 0x707070, 0x808080, // Text
            0xFFA8CF86, 0x22000000, 0x66E04040, 0x22000000, // Zeilen
            0xFF8B8B8B, 0xFFB8B8B8, 0xFF606060, // Pfeil/Scrollbar
            0x2E7D32 }); // Angebotsanzahl

    public static final GuiTheme DARK = new GuiTheme(
        new int[] { 0xFF000000, 0xFF2D2D30, 0xFF4A4A50, 0xFF161618, // Rahmen
            0xFF1C1C1E, 0xFF0E0E10, 0xFF4A4A50, // Listen
            0xFF3A3A3E, 0xFF151517, 0xFF5C5C62, // Slots
            0xDCDCDC, 0xE6E6E6, 0x9A9AA0, 0x8A8A90, 0x8A8A90, // Text
            0xFF3E5A28, 0x22FFFFFF, 0x70A01010, 0x22FFFFFF, // Zeilen
            0xFF8A8A90, 0xFF101012, 0xFF8A8A90, // Pfeil/Scrollbar
            0x8FD16A }); // Angebotsanzahl

    public static GuiTheme get(boolean dark) {
        return dark ? DARK : LIGHT;
    }
}
