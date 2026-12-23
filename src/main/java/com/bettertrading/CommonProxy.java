package com.bettertrading;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.common.MinecraftForge;

import com.bettertrading.block.ModBlocks;
import com.bettertrading.network.Network;
import com.bettertrading.trade.TraderCapture;
import com.bettertrading.trade.TraderEvents;

import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPostInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.event.FMLServerStartingEvent;
import cpw.mods.fml.common.network.NetworkRegistry;

public class CommonProxy {

    // Config lesen, Blocks/Items registrieren
    public void preInit(FMLPreInitializationEvent event) {
        Config.synchronizeConfiguration(event.getSuggestedConfigurationFile());
        BetterTrading.LOG.info(BetterTrading.NAME + " " + Tags.VERSION + " wird geladen");
        TraderCapture.init();
        ModBlocks.register();
        Network.init();
        MinecraftForge.EVENT_BUS.register(new TraderEvents());
    }

    // Rezepte, GUI-Handler, Netzwerk registrieren
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(BetterTrading.instance, new GuiHandler());
    }

    // Integration mit anderen Mods (z. B. GregTech)
    public void postInit(FMLPostInitializationEvent event) {
        // In postInit, damit GregTechs Stahlteile im OreDictionary bereits registriert sind
        ModBlocks.registerRecipes();
        com.bettertrading.compat.EtFuturum.init();
    }

    // Server-Befehle registrieren
    public void serverStarting(FMLServerStartingEvent event) {}

    /** Spieler auf dem Client; auf dem Server null. */
    public EntityPlayer getClientPlayer() {
        return null;
    }
}
