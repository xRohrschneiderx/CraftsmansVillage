package com.bettertrading.client;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

import com.bettertrading.compat.EtFuturum;

/**
 * Zeichnet den Marktstand in lokalen Koordinaten (Hauptblock = Zelle [0,1]^3,
 * Breite x -1..2, Tiefe z 0..2, vorne = -z, Hoehe 0..3). Benoetigt gebundene Block-Texturen.
 */
public final class MarketStallModel {

    private static final int FULL_BRIGHT = 0xF000F0;

    private static Tessellator t;
    private static int light;

    private MarketStallModel() {}

    public static void render(int brightness) {
        IIcon planks = Blocks.planks.getIcon(0, 5); // Dark Oak
        IIcon log = Blocks.log2.getIcon(2, 1); // Dark Oak Rinde
        IIcon red = Blocks.wool.getIcon(0, 14);
        IIcon white = Blocks.wool.getIcon(0, 0);

        begin(brightness);

        // ---------- Auslage vorne (Hoehe einer halben Stufe) ----------
        box(planks, -0.95, 0.0, 0.10, 1.95, 0.42, 0.95);
        box(planks, -1.00, 0.42, 0.05, 2.00, 0.50, 1.00);
        // Zierleisten an der Front
        box(log, -0.95, 0.00, 0.04, 1.95, 0.08, 0.10);
        box(log, -0.95, 0.34, 0.04, 1.95, 0.42, 0.10);
        for (double sx : new double[] { -0.95, -0.05, 0.95, 1.85 }) {
            box(log, sx, 0.08, 0.04, sx + 0.10, 0.34, 0.10);
        }
        // Kisten auf der Auslage
        crate(planks, Blocks.melon_block.getIcon(1, 0), -0.5, 0.50, 0.15, 0.90);
        crate(planks, Blocks.pumpkin.getIcon(1, 0), 0.5, 0.50, 0.15, 0.90);
        crate(planks, Blocks.hay_block.getIcon(1, 0), 1.5, 0.50, 0.15, 0.90);

        // ---------- Auslage hinten (Hoehe eines ganzen Blocks) ----------
        box(planks, -0.95, 0.0, 1.00, 1.95, 0.92, 1.80);
        box(planks, -1.00, 0.92, 0.98, 2.00, 1.00, 1.85);
        box(log, -0.95, 0.84, 0.96, 1.95, 0.92, 1.00);
        crate(planks, Blocks.brown_mushroom_block.getIcon(1, 14), -0.5, 1.00, 1.05, 1.80);
        crate(planks, Blocks.red_mushroom_block.getIcon(1, 14), 0.5, 1.00, 1.05, 1.80);
        crate(planks, Blocks.melon_block.getIcon(1, 0), 1.5, 1.00, 1.05, 1.80);

        // ---------- Pfosten & Balken ----------
        box(log, -0.95, 0.0, 0.00, -0.75, 2.55, 0.20);
        box(log, 1.75, 0.0, 0.00, 1.95, 2.55, 0.20);
        box(log, -0.95, 0.0, 1.80, -0.75, 2.85, 2.00);
        box(log, 1.75, 0.0, 1.80, 1.95, 2.85, 2.00);
        box(planks, -1.20, 2.40, 0.00, 2.20, 2.55, 0.20); // vorderer Balken
        box(planks, -1.00, 2.70, 1.80, 2.00, 2.85, 2.00); // hinterer Balken
        box(planks, -0.95, 2.45, 0.20, -0.75, 2.60, 1.80); // Seitenbalken
        box(planks, 1.75, 2.45, 0.20, 1.95, 2.60, 1.80);

        // ---------- Dach, rot-weiss gestreift ----------
        double zF = -0.30, yF = 2.58, zB = 2.15, yB = 2.98, th = 0.05;
        int stripes = 8;
        double x0 = -1.15, w = 3.30 / stripes;
        for (int i = 0; i < stripes; i++) {
            IIcon c = (i % 2 == 0) ? red : white;
            double xs = x0 + i * w;
            quad(c, xs, yF, zF, w, 0, 0, 0, yB - yF, zB - zF, 1.0F); // oben
            quad(c, xs, yF - th, zF, w, 0, 0, 0, yB - yF, zB - zF, 0.6F); // unten
            quad(c, xs, yB, zB, w, 0, 0, 0, -th, 0, 0.8F); // Hinterkante
            // Volant vorne mit Zacken
            quad(c, xs, yF, zF, w, 0, 0, 0, -0.18, 0, 0.85F);
            triangle(c, xs, yF - 0.18, xs + w, yF - 0.18, xs + w / 2, yF - 0.32, zF, 0.85F);
        }
        // Seitenkanten
        quad(red, x0, yF - th, zF, 0, th, 0, 0, yB - yF, zB - zF, 0.7F);
        double x1 = x0 + 3.30;
        quad(white, x1, yF - th, zF, 0, th, 0, 0, yB - yF, zB - zF, 0.7F);

        // ---------- Laternen ----------
        lanterns(planks, 0.0F);
        end();
    }

    /** Zustand setzen und Zeichnen beginnen; danach immer {@link #end()} aufrufen. */
    static void begin(int brightness) {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        t = Tessellator.instance;
        light = brightness;
        t.startDrawingQuads();
    }

    static void end() {
        t.draw();
        GL11.glPopAttrib();
        t = null;
    }

    static void color(float r, float g, float b) {
        t.setBrightness(light);
        t.setColorOpaque_F(r, g, b);
    }

    static void vertex(double x, double y, double z, double u, double v) {
        t.addVertexWithUV(x, y, z, u, v);
    }

    /** Beide Laternen links und rechts am vorderen Balken; dy = Hoehenversatz des Balkens. */
    static void lanterns(IIcon planks, float dy) {
        IIcon glow = Blocks.glowstone.getIcon(0, 0);
        IIcon iron = Blocks.iron_block.getIcon(0, 0);
        t.addTranslation(0.0F, dy, 0.0F);
        if (EtFuturum.lantern != null) {
            IIcon lan = EtFuturum.lantern.getIcon(0, 0);
            box(planks, -1.35, 2.40, 0.00, -1.20, 2.55, 0.20); // Balken fuer die Laternen verlaengern
            box(planks, 2.20, 2.40, 0.00, 2.35, 2.55, 0.20);
            efrLantern(lan, -1.15);
            efrLantern(lan, 2.15);
        } else {
            lantern(planks, iron, glow, -1.08);
            lantern(planks, iron, glow, 2.08);
        }
        t.addTranslation(0.0F, -dy, 0.0F);
    }

    private static void lantern(IIcon frame, IIcon chain, IIcon glow, double cx) {
        double cz = 0.10;
        box(chain, cx - 0.015, 2.18, cz - 0.015, cx + 0.015, 2.40, cz + 0.015, 0.4F);
        box(frame, cx - 0.10, 2.15, cz - 0.10, cx + 0.10, 2.19, cz + 0.10);
        box(frame, cx - 0.10, 1.90, cz - 0.10, cx + 0.10, 1.94, cz + 0.10);
        int saved = light;
        light = FULL_BRIGHT;
        box(glow, cx - 0.08, 1.94, cz - 0.08, cx + 0.08, 2.15, cz + 0.08, 1.0F);
        light = saved;
    }

    /**
     * Haengende Laterne im Stil von Et Futurum (1.14-Laternen-Textur): Koerper 6x7x6, Kappe 4x2x4, Kette bis zum
     * Balken. UV-Werte in Texturpixeln.
     */
    private static void efrLantern(IIcon ic, double cx) {
        final double p = 1.0 / 16.0;
        double cz = 0.10;
        double y0 = 1.70;
        double yBody = y0 + 7 * p, yCap = yBody + 2 * p, yBeam = 2.40;
        int saved = light;
        light = FULL_BRIGHT;
        // Koerper
        uvBox(
            ic,
            cx - 3 * p,
            y0,
            cz - 3 * p,
            cx + 3 * p,
            yBody,
            cz + 3 * p,
            new double[] { 0, 2, 6, 9 },
            new double[] { 0, 9, 6, 15 });
        // Kappe
        uvBox(
            ic,
            cx - 2 * p,
            yBody,
            cz - 2 * p,
            cx + 2 * p,
            yCap,
            cz + 2 * p,
            new double[] { 1, 0, 5, 2 },
            new double[] { 0, 9, 4, 13 });
        // Kette: zwei gekreuzte Flaechen
        double h = 1.5 * p;
        for (int s = -1; s <= 1; s += 2) {
            double ax = h * 0.7071, az = s * h * 0.7071;
            uvQuad(
                ic,
                cx - ax,
                yBeam,
                cz - az,
                cx + ax,
                yBeam,
                cz + az,
                cx + ax,
                yCap,
                cz + az,
                cx - ax,
                yCap,
                cz - az,
                11,
                1,
                14,
                1 + Math.min(4, (yBeam - yCap) * 16),
                1.0F);
        }
        light = saved;
    }

    /** Quader mit festen UV-Ausschnitten fuer Seiten und Oben/Unten. */
    private static void uvBox(IIcon ic, double x0, double y0, double z0, double x1, double y1, double z1, double[] side,
        double[] top) {
        // oben / unten
        uvQuad(ic, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, top[0], top[1], top[2], top[3], 1.0F);
        uvQuad(ic, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, top[0], top[1], top[2], top[3], 0.5F);
        // Seiten (v0 = oben)
        uvQuad(ic, x0, y1, z0, x1, y1, z0, x1, y0, z0, x0, y0, z0, side[0], side[1], side[2], side[3], 0.8F);
        uvQuad(ic, x1, y1, z1, x0, y1, z1, x0, y0, z1, x1, y0, z1, side[0], side[1], side[2], side[3], 0.8F);
        uvQuad(ic, x0, y1, z1, x0, y1, z0, x0, y0, z0, x0, y0, z1, side[0], side[1], side[2], side[3], 0.6F);
        uvQuad(ic, x1, y1, z0, x1, y1, z1, x1, y0, z1, x1, y0, z0, side[0], side[1], side[2], side[3], 0.6F);
    }

    /** Viereck a-b-c-d; a/b bekommen v0, c/d v1; a/d u0, b/c u1. */
    private static void uvQuad(IIcon ic, double ax, double ay, double az, double bx, double by, double bz, double cx,
        double cy, double cz, double dx, double dy, double dz, double u0, double v0, double u1, double v1,
        float shade) {
        t.setBrightness(light);
        t.setColorOpaque_F(shade, shade, shade);
        double U0 = ic.getInterpolatedU(u0), U1 = ic.getInterpolatedU(u1);
        double V0 = ic.getInterpolatedV(v0), V1 = ic.getInterpolatedV(v1);
        t.addVertexWithUV(ax, ay, az, U0, V0);
        t.addVertexWithUV(bx, by, bz, U1, V0);
        t.addVertexWithUV(cx, cy, cz, U1, V1);
        t.addVertexWithUV(dx, dy, dz, U0, V1);
    }

    private static void crate(IIcon wood, IIcon fill, double cx, double y0, double z0, double z1) {
        double hw = 0.42, h = 0.32, wt = 0.05;
        double xa = cx - hw, xb = cx + hw;
        box(wood, xa, y0, z0, xb, y0 + 0.04, z1); // Boden
        box(wood, xa, y0, z0, xb, y0 + h * 0.6, z0 + wt); // Front (niedrig)
        box(wood, xa, y0, z1 - wt, xb, y0 + h, z1); // Rueckwand
        box(wood, xa, y0, z0, xa + wt, y0 + h, z1); // links
        box(wood, xb - wt, y0, z0, xb, y0 + h, z1); // rechts
        box(fill, xa + wt, y0 + 0.04, z0 + wt, xb - wt, y0 + h * 0.7, z1 - wt);
    }

    static void box(IIcon ic, double x0, double y0, double z0, double x1, double y1, double z1) {
        box(ic, x0, y0, z0, x1, y1, z1, 1.0F);
    }

    private static void box(IIcon ic, double x0, double y0, double z0, double x1, double y1, double z1, float b) {
        double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        quad(ic, x0, y1, z0, dx, 0, 0, 0, 0, dz, b); // oben
        quad(ic, x0, y0, z0, dx, 0, 0, 0, 0, dz, 0.5F * b); // unten
        quad(ic, x0, y1, z0, dx, 0, 0, 0, -dy, 0, 0.8F * b); // vorne
        quad(ic, x0, y1, z1, dx, 0, 0, 0, -dy, 0, 0.8F * b); // hinten
        quad(ic, x0, y1, z0, 0, 0, dz, 0, -dy, 0, 0.6F * b); // links
        quad(ic, x1, y1, z0, 0, 0, dz, 0, -dy, 0, 0.6F * b); // rechts
    }

    /** Parallelogramm ab o mit Kanten a und b; die Textur wird in 1x1-Kacheln wiederholt. */
    static void quad(IIcon ic, double ox, double oy, double oz, double ax, double ay, double az, double bx, double by,
        double bz, float shade) {
        double la = Math.sqrt(ax * ax + ay * ay + az * az);
        double lb = Math.sqrt(bx * bx + by * by + bz * bz);
        if (la < 1e-6 || lb < 1e-6) return;
        t.setBrightness(light);
        t.setColorOpaque_F(shade, shade, shade);
        for (double i = 0; i < la - 1e-6; i += 1) {
            double i1 = Math.min(i + 1, la);
            for (double j = 0; j < lb - 1e-6; j += 1) {
                double j1 = Math.min(j + 1, lb);
                double u0 = ic.getMinU(), u1 = ic.getInterpolatedU((i1 - i) * 16);
                double v0 = ic.getMinV(), v1 = ic.getInterpolatedV((j1 - j) * 16);
                vert(ox, oy, oz, ax, ay, az, la, i, bx, by, bz, lb, j, u0, v0);
                vert(ox, oy, oz, ax, ay, az, la, i1, bx, by, bz, lb, j, u1, v0);
                vert(ox, oy, oz, ax, ay, az, la, i1, bx, by, bz, lb, j1, u1, v1);
                vert(ox, oy, oz, ax, ay, az, la, i, bx, by, bz, lb, j1, u0, v1);
            }
        }
    }

    private static void vert(double ox, double oy, double oz, double ax, double ay, double az, double la, double s,
        double bx, double by, double bz, double lb, double r, double u, double v) {
        double fa = s / la, fb = r / lb;
        t.addVertexWithUV(ox + ax * fa + bx * fb, oy + ay * fa + by * fb, oz + az * fa + bz * fb, u, v);
    }

    static void triangle(IIcon ic, double xa, double ya, double xb, double yb, double xc, double yc, double z,
        float shade) {
        t.setBrightness(light);
        t.setColorOpaque_F(shade, shade, shade);
        t.addVertexWithUV(xa, ya, z, ic.getMinU(), ic.getMinV());
        t.addVertexWithUV(xb, yb, z, ic.getMaxU(), ic.getMinV());
        t.addVertexWithUV(xc, yc, z, ic.getInterpolatedU(8), ic.getMaxV());
        t.addVertexWithUV(xc, yc, z, ic.getInterpolatedU(8), ic.getMaxV());
    }
}
