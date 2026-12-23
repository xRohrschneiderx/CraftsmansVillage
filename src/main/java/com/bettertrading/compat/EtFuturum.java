package com.bettertrading.compat;

import net.minecraft.block.Block;

import com.bettertrading.BetterTrading;

import cpw.mods.fml.common.registry.GameRegistry;

/** Optionale Anbindung an Et Futurum Requiem: Laterne (Textur und Lichtstaerke). */
public final class EtFuturum {

    /** Laternenblock von Et Futurum oder null, wenn die Mod fehlt. */
    public static Block lantern;
    /** Lichtstaerke der Laternen am Stand. */
    public static int lanternLight = 14;

    private EtFuturum() {}

    public static void init() {
        Block b = GameRegistry.findBlock("etfuturum", "lantern");
        if (b == null) {
            for (Object key : Block.blockRegistry.getKeys()) {
                String k = String.valueOf(key);
                if (k.startsWith("etfuturum:") && k.endsWith("lantern") && !k.contains("soul") && !k.contains("sea")) {
                    b = (Block) Block.blockRegistry.getObject(k);
                    break;
                }
            }
        }
        if (b != null) {
            lantern = b;
            lanternLight = b.getLightValue() > 0 ? b.getLightValue() : 15;
            BetterTrading.LOG.info("Et Futurum lantern found, light level {}", lanternLight);
        }
    }
}
