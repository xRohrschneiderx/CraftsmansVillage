package com.bettertrading.block;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.ShapedOreRecipe;

import com.bettertrading.BetterTrading;
import com.bettertrading.item.ItemTraderNet;
import com.bettertrading.tile.TileLargeMarketStall;
import com.bettertrading.tile.TileMarketStall;
import com.bettertrading.trade.TraderCapture;

import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.registry.GameRegistry;

public final class ModBlocks {

    public static BlockMarketStall marketStall;
    public static BlockMarketStall largeMarketStall;
    public static BlockMarketStallPart marketStallPart;
    public static ItemTraderNet traderNet;

    private ModBlocks() {}

    public static void register() {
        marketStall = new BlockMarketStall("market_stall", StallLayout.SMALL);
        largeMarketStall = new BlockMarketStall("large_market_stall", StallLayout.LARGE);
        marketStallPart = new BlockMarketStallPart();
        GameRegistry.registerBlock(marketStall, ItemBlockMarketStall.class, "market_stall");
        GameRegistry.registerBlock(largeMarketStall, ItemBlockMarketStall.class, "large_market_stall");
        GameRegistry.registerBlock(marketStallPart, "market_stall_part");
        traderNet = new ItemTraderNet();
        GameRegistry.registerItem(traderNet, "trader_net");
        GameRegistry.registerTileEntity(TileMarketStall.class, "bettertradinggtnh_market_stall");
        GameRegistry.registerTileEntity(TileLargeMarketStall.class, "bettertrading_large_market_stall");
    }

    public static void registerRecipes() {
        if (TraderCapture.netEnabled) {
            // Haendlernetz: Faeden, Leine und Stiel
            GameRegistry.addRecipe(
                new ItemStack(traderNet),
                "SSS",
                "SLS",
                " T ",
                'S',
                Items.string,
                'L',
                Items.lead,
                'T',
                Items.stick);
        }
        if (Loader.isModLoaded("gregtech")) {
            registerGregTechRecipes();
        } else {
            registerVanillaRecipe();
        }
    }

    private static void registerVanillaRecipe() {
        GameRegistry.addRecipe(
            new ItemStack(marketStall),
            "RWR",
            "L L",
            "PPP",
            'R',
            new ItemStack(Blocks.wool, 1, 14),
            'W',
            new ItemStack(Blocks.wool, 1, 0),
            'L',
            new ItemStack(Blocks.log2, 1, 1),
            'P',
            new ItemStack(Blocks.planks, 1, 5));
        // Grosser Stand: kleiner Stand mit Regalen und groesserem Dach
        GameRegistry.addRecipe(
            new ItemStack(largeMarketStall),
            "WWW",
            "BSB",
            "PPP",
            'W',
            new ItemStack(Blocks.wool, 1, OreDictionary.WILDCARD_VALUE),
            'B',
            Blocks.bookshelf,
            'S',
            marketStall,
            'P',
            new ItemStack(Blocks.planks, 1, 5));
    }

    /**
     * GregTech (LV-Stufe): Handrezept mit Stahlteilen und GT-Werkzeugen sowie ein Assembler-Rezept mit 30 EU/t.
     */
    private static void registerGregTechRecipes() {
        // Handrezept: Stahlstangen als Pfosten, Stahlschrauben, Schraubenzieher und Hammer
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                new ItemStack(marketStall),
                "RWR",
                "ThT",
                "SPd",
                'R',
                new ItemStack(Blocks.wool, 1, 14),
                'W',
                new ItemStack(Blocks.wool, 1, 0),
                'T',
                "stickSteel",
                'S',
                "screwSteel",
                'P',
                "plateSteel",
                'h',
                "craftingToolHardHammer",
                'd',
                "craftingToolScrewdriver"));
        GameRegistry.addRecipe(
            new ShapedOreRecipe(
                new ItemStack(largeMarketStall),
                "WWW",
                "TST",
                "hBd",
                'W',
                new ItemStack(Blocks.wool, 1, OreDictionary.WILDCARD_VALUE),
                'T',
                "stickSteel",
                'S',
                marketStall,
                'B',
                Blocks.bookshelf,
                'h',
                "craftingToolHardHammer",
                'd',
                "craftingToolScrewdriver"));

        try {
            addAssemblerRecipes();
        } catch (Throwable t) {
            BetterTrading.LOG.warn("Could not register GregTech assembler recipes for the market stalls", t);
        }
    }

    private static void addAssemblerRecipes() throws Exception {
        ItemStack sticks = ore("stickSteel", 4);
        ItemStack plates = ore("plateSteel", 2);
        ItemStack screws = ore("screwSteel", 4);
        if (sticks == null || plates == null || screws == null) {
            BetterTrading.LOG.warn("Steel parts not found in the ore dictionary, skipping assembler recipe");
            return;
        }
        ItemStack[] inputs = { sticks, plates, screws, new ItemStack(Blocks.wool, 3, 14),
            new ItemStack(Blocks.wool, 3, 0), new ItemStack(Blocks.planks, 6, 5) };
        addAssemblerRecipe(new ItemStack(marketStall), inputs);
        addAssemblerRecipe(
            new ItemStack(largeMarketStall),
            new ItemStack(marketStall),
            ore("stickSteel", 2),
            new ItemStack(Blocks.bookshelf, 1),
            new ItemStack(Blocks.wool, 3, OreDictionary.WILDCARD_VALUE));
    }

    private static void addAssemblerRecipe(ItemStack output, ItemStack... inputs) throws Exception {
        Class<?> values = Class.forName("gregtech.api.enums.GTValues");
        Object ra = values.getField("RA")
            .get(null);
        Object builder = ra.getClass()
            .getMethod("stdBuilder")
            .invoke(ra);
        Class<?> bc = builder.getClass();
        builder = bc.getMethod("itemInputs", ItemStack[].class)
            .invoke(builder, (Object) inputs);
        builder = bc.getMethod("itemOutputs", ItemStack[].class)
            .invoke(builder, (Object) new ItemStack[] { output });
        builder = bc.getMethod("duration", int.class)
            .invoke(builder, 200); // 10 Sekunden
        builder = bc.getMethod("eut", int.class)
            .invoke(builder, 30); // LV

        Field mapField = Class.forName("gregtech.api.recipe.RecipeMaps")
            .getField("assemblerRecipes");
        Object map = mapField.get(null);
        Class<?> iRecipeMap = Class.forName("gregtech.api.interfaces.IRecipeMap");
        Method addTo = bc.getMethod("addTo", iRecipeMap);
        addTo.invoke(builder, map);
    }

    private static ItemStack ore(String name, int amount) {
        List<ItemStack> ores = OreDictionary.getOres(name);
        if (ores.isEmpty()) return null;
        ItemStack stack = ores.get(0)
            .copy();
        stack.stackSize = amount;
        if (stack.getItemDamage() == OreDictionary.WILDCARD_VALUE) stack.setItemDamage(0);
        return stack;
    }
}
