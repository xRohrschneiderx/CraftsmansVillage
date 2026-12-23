package com.bettertrading.client;

import static com.bettertrading.client.MarketStallModel.box;
import static com.bettertrading.client.MarketStallModel.quad;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;

import com.bettertrading.trade.StallGoods;

/**
 * Grosser Marktstand (3x3x3) in lokalen Koordinaten: Breite x -1..2, Tiefe z 0..3, vorne = -z.
 * Vorne Auslage auf halber Hoehe, in der zweiten Reihe links und rechts Bloecke, hinten Regale.
 */
public final class LargeStallModel {

    private static final int STRIPES = 11;
    /** Regalboeden (Oberkante) und Fachhoehe */
    private static final double[] SHELF_Y = { 0.12, 0.86, 1.60 };

    private LargeStallModel() {}

    /** Stand und alle Waren aus dem Block-Atlas. Benoetigt gebundene Block-Texturen. */
    public static void renderBlocks(int brightness, List<ItemStack> goods, int colorA, int colorB) {
        IIcon planks = Blocks.planks.getIcon(0, 5); // Dark Oak
        IIcon light = Blocks.planks.getIcon(0, 1); // Fichte
        IIcon log = Blocks.log2.getIcon(2, 1);
        MarketStallModel.begin(brightness);

        // ---------- vorne: Auslage auf Hoehe einer halben Stufe ----------
        box(planks, -0.95, 0.00, 0.10, 1.95, 0.42, 0.98);
        box(planks, -1.00, 0.42, 0.05, 2.00, 0.50, 1.00);
        box(log, -0.95, 0.00, 0.04, 1.95, 0.08, 0.10);
        box(log, -0.95, 0.34, 0.04, 1.95, 0.42, 0.10);
        for (double x : new double[] { -0.95, -0.05, 0.95, 1.85 }) box(log, x, 0.08, 0.04, x + 0.10, 0.34, 0.10);

        // ---------- zweite Reihe: Bloecke links und rechts, Mitte frei ----------
        for (double x : new double[] { -1.0, 1.0 }) {
            box(light, x + 0.04, 0.04, 1.04, x + 0.96, 0.94, 1.98);
            box(log, x, 0.00, 1.00, x + 1.00, 0.10, 2.00);
            box(planks, x, 0.90, 1.00, x + 1.00, 1.00, 2.00);
            for (double px : new double[] { x, x + 0.90 }) {
                box(log, px, 0.10, 1.00, px + 0.10, 0.90, 1.10);
                box(log, px, 0.10, 1.90, px + 0.10, 0.90, 2.00);
            }
        }

        // ---------- hinten: Regale ----------
        box(planks, -1.00, 0.00, 2.92, 2.00, 2.40, 3.00); // Rueckwand
        for (int i = 0; i < 4; i++) {
            double x = -1.00 + i * 0.98;
            box(log, x, 0.00, 2.20, x + 0.06, 2.34, 2.92);
        }
        for (double y : SHELF_Y) box(light, -0.97, y - 0.06, 2.22, 1.97, y, 2.92);
        box(planks, -1.00, 2.28, 2.18, 2.00, 2.36, 2.92);

        // ---------- Pfosten und Balken ----------
        for (double x : new double[] { -0.98, 1.80 }) {
            box(log, x, 0.50, 0.02, x + 0.18, 2.42, 0.20);
            box(log, x, 2.36, 2.80, x + 0.18, 2.86, 2.98);
            box(planks, x + 0.02, 2.30, 0.20, x + 0.16, 2.42, 2.80); // Seitenbalken
        }
        box(planks, -1.35, 2.30, 0.03, 2.35, 2.42, 0.19);
        box(planks, -1.00, 2.72, 2.82, 2.00, 2.84, 2.96);

        roof(Blocks.wool.getIcon(0, colorA), Blocks.wool.getIcon(0, colorB));
        MarketStallModel.lanterns(planks, -0.12F);

        crates(planks);
        goods(goods, false);
        MarketStallModel.end();
    }

    /** Waren aus dem Item-Atlas. Benoetigt gebundene Item-Texturen. */
    public static void renderItems(int brightness, List<ItemStack> goods) {
        MarketStallModel.begin(brightness);
        goods(goods, true);
        MarketStallModel.end();
    }

    private static void roof(IIcon a, IIcon b) {
        double zF = -0.30, yF = 2.44, zB = 3.12, yB = 2.98, th = 0.05;
        double x0 = -1.15, width = 3.30, w = width / STRIPES;
        for (int i = 0; i < STRIPES; i++) {
            IIcon c = i % 2 == 0 ? a : b;
            double xs = x0 + i * w;
            quad(c, xs, yF, zF, w, 0, 0, 0, yB - yF, zB - zF, 1.0F); // oben
            quad(c, xs, yF - th, zF, w, 0, 0, 0, yB - yF, zB - zF, 0.6F); // unten
            for (double z : new double[] { zF, zB }) { // Volant vorne und hinten
                double y = z == zF ? yF : yB;
                quad(c, xs, y, z, w, 0, 0, 0, -0.16, 0, 0.85F);
                MarketStallModel.triangle(c, xs, y - 0.16, xs + w, y - 0.16, xs + w / 2, y - 0.28, z, 0.85F);
            }
        }
        for (double x : new double[] { x0, x0 + width }) {
            quad(a, x, yF - 0.10, zF, 0, 0.10, 0, 0, yB - yF, zB - zF, 0.7F);
        }
    }

    private static void crates(IIcon wood) {
        for (int i = 0; i < 3; i++) crate(wood, -0.5 + i, 0.50, 0.14, 0.92);
        crate(wood, -0.5, 1.00, 1.10, 1.90);
        crate(wood, 1.5, 1.00, 1.10, 1.90);
    }

    /** Offene Kiste, vorne niedriger. */
    private static void crate(IIcon wood, double cx, double y, double z0, double z1) {
        double xa = cx - 0.40, xb = cx + 0.40, wt = 0.05;
        box(wood, xa, y, z0, xb, y + 0.04, z1);
        box(wood, xa, y, z0, xb, y + 0.14, z0 + wt);
        box(wood, xa, y, z1 - wt, xb, y + 0.24, z1);
        box(wood, xa, y, z0, xa + wt, y + 0.19, z1);
        box(wood, xb - wt, y, z0, xb, y + 0.19, z1);
    }

    // ------------------------------------------------------------ Waren

    private static void goods(List<ItemStack> goods, boolean itemAtlas) {
        if (goods.isEmpty()) return;
        for (int slot = 0; slot < StallGoods.SLOTS; slot++) {
            ItemStack s = goods.get(slot % goods.size());
            boolean cube = isCube(s);
            if (itemAtlas != (!cube && s.getItemSpriteNumber() != 0)) continue;
            try {
                place(s, cube, slot);
            } catch (RuntimeException ex) {
                // Fremde Items ohne passende NBT-Daten duerfen das Rendern nicht abbrechen: Fach bleibt leer
            }
        }
    }

    private static void place(ItemStack s, boolean cube, int slot) {
        if (slot < 5) {
            double cx = slot < 3 ? -0.5 + slot : slot == 3 ? -0.5 : 1.5;
            fillCrate(s, cube, cx, slot < 3 ? 0.54 : 1.04, slot < 3 ? 0.19 : 1.15);
        } else {
            int n = slot - 5;
            fillShelf(s, cube, -0.48 + (n % 3) * 0.98, SHELF_Y[2 - n / 3]);
        }
    }

    private static void fillCrate(ItemStack s, boolean cube, double cx, double y, double z0) {
        if (cube) {
            for (int i = 0; i < 4; i++) {
                cube(s, cx - 0.17 + (i % 2) * 0.34, y, z0 + 0.17 + (i / 2) * 0.34, 0.30);
            }
            cube(s, cx + 0.02, y + 0.30, z0 + 0.36, 0.24);
        } else {
            // drei Reihen, nach hinten ansteigend
            for (int row = 0; row < 3; row++) {
                for (int i = 0; i < 2; i++) {
                    double shift = row % 2 == 0 ? -0.04 : 0.04;
                    flat(s, cx - 0.17 + i * 0.34 + shift, y + row * 0.05, z0 + 0.10 + row * 0.20, 0.36, 0.10);
                }
            }
        }
    }

    private static void fillShelf(ItemStack s, boolean cube, double cx, double y) {
        if (cube) {
            cube(s, cx - 0.21, y, 2.60, 0.34);
            cube(s, cx + 0.21, y, 2.60, 0.34);
            cube(s, cx + 0.01, y + 0.34, 2.62, 0.26);
        } else {
            flat(s, cx - 0.22, y, 2.62, 0.42, 0.08);
            flat(s, cx + 0.22, y, 2.62, 0.42, 0.08);
            flat(s, cx, y, 2.42, 0.42, 0.08);
        }
    }

    /** Nur normale Vollbloecke werden als Wuerfel gezeigt, alles andere als Item-Bild. */
    private static boolean isCube(ItemStack s) {
        if (!(s.getItem() instanceof ItemBlock)) return false;
        Block b = Block.getBlockFromItem(s.getItem());
        int type = b.getRenderType();
        return type == 0 || type == 31 || type == 39 || b.isOpaqueCube();
    }

    private static void cube(ItemStack s, double cx, double y, double cz, double size) {
        Block b = Block.getBlockFromItem(s.getItem());
        int meta = s.getItem()
            .getMetadata(s.getItemDamage());
        double h = size / 2, x0 = cx - h, x1 = cx + h, y1 = y + size, z0 = cz - h, z1 = cz + h;
        IIcon[] ic = new IIcon[6];
        for (int side = 0; side < 6; side++) {
            ic[side] = b.getIcon(side, meta);
            if (ic[side] == null) return;
        }
        // Seite 3 traegt die Vorderseite (Kuerbis, Ofen) und zeigt deshalb zum Kunden
        face(ic[3], 0xFFFFFF, 0.8F, x1, y1, z0, x0, y1, z0, x0, y, z0, x1, y, z0);
        face(ic[2], 0xFFFFFF, 0.8F, x0, y1, z1, x1, y1, z1, x1, y, z1, x0, y, z1);
        face(ic[4], 0xFFFFFF, 0.6F, x0, y1, z0, x0, y1, z1, x0, y, z1, x0, y, z0);
        face(ic[5], 0xFFFFFF, 0.6F, x1, y1, z1, x1, y1, z0, x1, y, z0, x1, y, z1);
        face(ic[1], 0xFFFFFF, 1.0F, x1, y1, z1, x0, y1, z1, x0, y1, z0, x1, y1, z0);
    }

    /** Aufrechtes, leicht nach hinten geneigtes Item-Bild; mehrere Lagen geben ihm Dicke. */
    private static void flat(ItemStack s, double cx, double y, double z, double size, double lean) {
        Item item = s.getItem();
        int meta = s.getItemDamage();
        int passes = item.requiresMultipleRenderPasses() ? item.getRenderPasses(meta) : 1;
        double h = size / 2;
        for (int pass = 0; pass < passes; pass++) {
            IIcon ic = item.requiresMultipleRenderPasses() ? item.getIcon(s, pass) : s.getIconIndex();
            if (ic == null) continue;
            int color = item.getColorFromItemStack(s, pass);
            for (int layer = 0; layer < 4; layer++) {
                // spaetere Farblagen liegen minimal weiter aussen, damit sie nicht flimmern
                double o = (layer - 1.5) * (0.010 + pass * 0.001);
                float shade = layer == 0 || layer == 3 ? 1.0F : 0.65F;
                double zb = z + o, zt = zb + lean;
                face(ic, color, shade, cx + h, y + size, zt, cx - h, y + size, zt, cx - h, y, zb, cx + h, y, zb);
            }
        }
    }

    /** Viereck a-b-c-d mit ganzem Icon: a = oben links, b = oben rechts, c = unten rechts, d = unten links. */
    private static void face(IIcon ic, int rgb, float shade, double... p) {
        MarketStallModel
            .color((rgb >> 16 & 255) / 255F * shade, (rgb >> 8 & 255) / 255F * shade, (rgb & 255) / 255F * shade);
        MarketStallModel.vertex(p[0], p[1], p[2], ic.getMinU(), ic.getMinV());
        MarketStallModel.vertex(p[3], p[4], p[5], ic.getMaxU(), ic.getMinV());
        MarketStallModel.vertex(p[6], p[7], p[8], ic.getMaxU(), ic.getMaxV());
        MarketStallModel.vertex(p[9], p[10], p[11], ic.getMinU(), ic.getMaxV());
    }
}
