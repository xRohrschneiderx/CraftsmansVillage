package com.bettertrading.block;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.util.MathHelper;

/**
 * Aufbau des Marktstands in lokalen Koordinaten:
 * lx = -1..1 (links/rechts), ly = 0..2 (Hoehe), lz = 0..depth-1 (Tiefe, vom Spieler weg).
 * Der Hauptblock liegt bei (0, 0, 0).
 * Facing (Metadata des Hauptblocks): 0 = Sued (+z), 1 = West (-x), 2 = Nord (-z), 3 = Ost (+x).
 */
public final class StallLayout {

    /** cos/sin der Drehung um -90 * facing Grad. */
    private static final int[][] CS = { { 1, 0 }, { 0, -1 }, { -1, 0 }, { 0, 1 } };

    /** Kleiner Stand, 3x2x3, komplett mit Teilbloecken gefuellt. */
    public static final StallLayout SMALL = new StallLayout(2);
    /** Grosser Stand, 3x3x3: ueber der Auslage und in der Mitte offen, damit ein Haendler darin stehen kann. */
    public static final StallLayout LARGE = new StallLayout(3);

    public final int depth;
    /** Alle belegten Zellen inkl. Hauptblock: {lx, ly, lz}. */
    public final List<int[]> cells = new ArrayList<>();
    /** Zellen, die Luft bleiben, beim Platzieren aber frei sein muessen. */
    public final List<int[]> openCells = new ArrayList<>();

    private StallLayout(int depth) {
        this.depth = depth;
        for (int ly = 0; ly <= 2; ly++) {
            for (int lz = 0; lz < depth; lz++) {
                for (int lx = -1; lx <= 1; lx++) {
                    boolean open = depth == 3 && (ly == 1 && lz == 0 || ly < 2 && lz == 1 && lx == 0);
                    (open ? openCells : cells).add(new int[] { lx, ly, lz });
                }
            }
        }
    }

    /** Unter- und Oberkante der Hitbox einer Zelle. */
    public float[] bounds(int ly, int lz) {
        if (ly == 0 && lz == 0) return new float[] { 0.0F, 0.5F }; // Auslage: halbe Stufe
        if (depth == 3) {
            if (ly == 1 && lz == 1) return new float[] { 0.0F, 0.35F }; // Kisten auf den Seitenbloecken
            if (ly == 2 && lz < 2) return new float[] { 0.35F, 1.0F }; // Dach, darunter Kopffreiheit
        }
        return new float[] { 0.0F, 1.0F };
    }

    public static int dx(int lx, int lz, int facing) {
        int[] cs = CS[facing & 3];
        return lx * cs[0] + lz * cs[1];
    }

    public static int dz(int lx, int lz, int facing) {
        int[] cs = CS[facing & 3];
        return -lx * cs[1] + lz * cs[0];
    }

    public static boolean isMaster(int[] cell) {
        return cell[0] == 0 && cell[1] == 0 && cell[2] == 0;
    }

    /** Die beiden vorderen oberen Ecken leuchten (Laternen). */
    public static boolean isLantern(int[] cell) {
        return cell[1] == 2 && cell[2] == 0 && cell[0] != 0;
    }

    /** Blickrichtung des Spielers als Facing; der Stand erstreckt sich vom Spieler weg. */
    public static int facingFromYaw(float yaw) {
        return MathHelper.floor_double(yaw * 4.0F / 360.0F + 0.5D) & 3;
    }
}
