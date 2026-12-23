package com.bettertrading.compat;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import com.bettertrading.BetterTrading;
import com.bettertrading.Tags;
import com.bettertrading.block.ModBlocks;
import com.bettertrading.trade.TraderCapture;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;

/** Wird nur von NEI geladen (Klassenname muss "NEI...Config" lauten). */
public class NEIBetterTradingConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        // Ausdruecklich verstecken: NEI listet Items auch dann, wenn getSubItems nichts liefert
        hide(Item.getItemFromBlock(ModBlocks.marketStallPart));
        if (!TraderCapture.netEnabled) hide(ModBlocks.traderNet);

        try {
            addAlias(ModBlocks.marketStall);
            addAlias(ModBlocks.largeMarketStall);
            API.setAliases(new ItemStack(ModBlocks.traderNet), BetterTrading.NAME);
        } catch (NoSuchMethodError e) {
            // Aeltere NEI-Versionen kennen keine Aliase; dort hilft nur die Suche mit @
            BetterTrading.LOG.info("NEI version without search aliases, use @{} instead", BetterTrading.NAME);
        }
    }

    private static void hide(Item item) {
        API.hideItem(new ItemStack(item, 1, OreDictionary.WILDCARD_VALUE));
    }

    /** Macht den Block auch ohne @ ueber den Mod-Namen auffindbar. */
    private static void addAlias(Block block) {
        API.setAliases(new ItemStack(block), BetterTrading.NAME);
    }

    @Override
    public String getName() {
        return BetterTrading.NAME;
    }

    @Override
    public String getVersion() {
        return Tags.VERSION;
    }
}
