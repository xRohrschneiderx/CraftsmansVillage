package com.bettertrading.trade;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.village.Village;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;

/**
 * Vergibt Doerfern feste Namen und speichert sie pro Dimension in der Welt
 * (data/bettertradinggtnh_villages.dat). Ein Dorf behaelt seinen Namen, auch wenn sich
 * sein Mittelpunkt durch neue Haeuser verschiebt.
 */
public class VillageNames extends WorldSavedData {

    private static final String DATA_NAME = "bettertradinggtnh_villages";
    /** Wie weit (Bloecke) ein Dorf vom Marktstand entfernt sein darf, um als "sein" Dorf zu gelten. */
    private static final int SEARCH_RADIUS = 32;

    private static final String[] PREFIX = { "Eichen", "Birken", "Linden", "Buchen", "Tannen", "Erlen", "Weiden",
        "Rosen", "Sonnen", "Mond", "Stern", "Stein", "Fels", "Grün", "Gold", "Silber", "Mühl", "Kirch", "Wald",
        "Wiesen", "Berg", "Hirsch", "Falken", "Wolfs", "Fuchs", "Bären", "Adler", "Raben", "Kessel", "Brunnen", "Ober",
        "Unter", "Alt", "Neu", "Hohen", "Nieder", "Klee", "Hafer", "Weizen", "Apfel" };
    private static final String[] SUFFIX = { "dorf", "hausen", "feld", "bach", "berg", "heim", "au", "tal", "ingen",
        "stadt", "burg", "brunn", "weiler", "hof", "wald", "furt", "grund", "hain", "kirchen", "rode" };

    private static final class Named {

        int x, y, z;
        String name;
    }

    private final List<Named> villages = new ArrayList<>();

    public VillageNames(String name) {
        super(name);
    }

    /** Name des naechsten Dorfes um (x, y, z) oder "" wenn keins in der Naehe ist. Nur auf dem Server aufrufen. */
    public static String nameNear(World world, int x, int y, int z) {
        if (world.villageCollectionObj == null) return "";
        Village v = world.villageCollectionObj.findNearestVillage(x, y, z, SEARCH_RADIUS);
        if (v == null) return "";
        return get(world).nameFor(world, v);
    }

    private static VillageNames get(World world) {
        VillageNames data = (VillageNames) world.perWorldStorage.loadData(VillageNames.class, DATA_NAME);
        if (data == null) {
            data = new VillageNames(DATA_NAME);
            world.perWorldStorage.setData(DATA_NAME, data);
        }
        return data;
    }

    private String nameFor(World world, Village v) {
        ChunkCoordinates c = v.getCenter();
        int r = Math.max(v.getVillageRadius(), 16);
        Named best = null;
        long bestDist = Long.MAX_VALUE;
        for (Named n : villages) {
            long dx = n.x - c.posX, dy = n.y - c.posY, dz = n.z - c.posZ;
            long d = dx * dx + dy * dy + dz * dz;
            if (d <= (long) r * r && d < bestDist) {
                best = n;
                bestDist = d;
            }
        }
        if (best != null) {
            // Mittelpunkt nachfuehren, damit der Name bei wachsenden Doerfern haengen bleibt
            if (best.x != c.posX || best.y != c.posY || best.z != c.posZ) {
                best.x = c.posX;
                best.y = c.posY;
                best.z = c.posZ;
                markDirty();
            }
            return best.name;
        }
        Named n = new Named();
        n.x = c.posX;
        n.y = c.posY;
        n.z = c.posZ;
        n.name = generate(world.getSeed() ^ ((long) c.posX * 341873128712L) ^ ((long) c.posZ * 132897987541L));
        villages.add(n);
        markDirty();
        return n.name;
    }

    /** Erzeugt einen Namen, der in dieser Dimension noch nicht vergeben ist. */
    private String generate(long seed) {
        Set<String> used = new HashSet<>();
        for (Named n : villages) used.add(n.name);
        java.util.Random rnd = new java.util.Random(seed);
        for (int attempt = 0; attempt < 200; attempt++) {
            String name = PREFIX[rnd.nextInt(PREFIX.length)] + SUFFIX[rnd.nextInt(SUFFIX.length)];
            if (!used.contains(name)) return name;
        }
        return PREFIX[rnd.nextInt(PREFIX.length)] + SUFFIX[rnd.nextInt(SUFFIX.length)] + " " + (villages.size() + 1);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        villages.clear();
        NBTTagList list = tag.getTagList("villages", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound t = list.getCompoundTagAt(i);
            Named n = new Named();
            n.x = t.getInteger("x");
            n.y = t.getInteger("y");
            n.z = t.getInteger("z");
            n.name = t.getString("name");
            villages.add(n);
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        NBTTagList list = new NBTTagList();
        for (Named n : villages) {
            NBTTagCompound t = new NBTTagCompound();
            t.setInteger("x", n.x);
            t.setInteger("y", n.y);
            t.setInteger("z", n.z);
            t.setString("name", n.name);
            list.appendTag(t);
        }
        tag.setTag("villages", list);
    }
}
