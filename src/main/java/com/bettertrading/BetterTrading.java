package com.bettertrading;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.bettertrading.block.ModBlocks;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.registry.GameRegistry;

@Mod(
    modid = BetterTrading.MODID,
    name = BetterTrading.NAME,
    version = Tags.VERSION,
    dependencies = "after:gregtech",
    acceptedMinecraftVersions = "[1.7.10]")
public class BetterTrading {

    public static final String MODID = "bettertrading";
    /** Ohne Apostroph und Leerzeichen, damit die NEI-Suche @CraftsmansVillage funktioniert. */
    public static final String NAME = "CraftsmansVillage";
    public static final Logger LOG = LogManager.getLogger(MODID);
    /** Fruehere Mod-ID (bis Version 1.0.0 als "Better Trading GTNH"). */
    private static final String LEGACY_MODID = "bettertradinggtnh";

    @Mod.Instance(MODID)
    public static BetterTrading instance;

    @SidedProxy(clientSide = "com.bettertrading.ClientProxy", serverSide = "com.bettertrading.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }

    @Mod.EventHandler
    public void serverStarting(FMLServerStartingEvent event) {
        proxy.serverStarting(event);
    }

    /** Alte Welten: Bloecke der frueheren Mod-ID "bettertradinggtnh" auf die neuen Bloecke umleiten. */
    @Mod.EventHandler
    public void missingMappings(FMLMissingMappingsEvent event) {
        for (FMLMissingMappingsEvent.MissingMapping m : event.getAll()) {
            if (!m.name.startsWith(LEGACY_MODID + ":")) continue;
            String name = m.name.substring(LEGACY_MODID.length() + 1);
            Block block = "market_stall".equals(name) ? ModBlocks.marketStall
                : "market_stall_part".equals(name) ? ModBlocks.marketStallPart : null;
            if (block == null) continue;
            if (m.type == GameRegistry.Type.BLOCK) {
                m.remap(block);
            } else {
                m.remap(Item.getItemFromBlock(block));
            }
        }
    }
}
