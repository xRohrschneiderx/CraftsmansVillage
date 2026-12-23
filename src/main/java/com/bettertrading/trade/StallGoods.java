package com.bettertrading.trade;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * Feste Auslagen des grossen Marktstands fuer alle Haendler aus GT New Horizons.
 * Schreibweise einer Ware: "name", "name@meta", Alternativen mit "|" (die erste vorhandene gewinnt), damit
 * der Stand auch ohne die jeweilige Mod gefuellt ist.
 */
public final class StallGoods {

    /** 3 Kisten vorne, 2 Kisten auf den Seitenbloecken, 9 Regalfaecher. */
    public static final int SLOTS = 14;

    private static final Map<String, String[]> THEMES = new LinkedHashMap<>();
    private static final Map<String, List<ItemStack>> RESOLVED = new LinkedHashMap<>();

    static {
        // ---------- Vanilla ----------
        put(
            "v0",
            "melon_block",
            "pumpkin",
            "hay_block",
            "carrot",
            "potato",
            "wheat",
            "bread",
            "apple",
            "egg",
            "cookie");
        put("v1", "book", "bookshelf", "paper", "enchanted_book", "map", "writable_book", "compass", "clock", "book");
        put(
            "v2",
            "glowstone",
            "redstone",
            "ender_eye",
            "experience_bottle",
            "gold_ingot",
            "ender_pearl",
            "rotten_flesh",
            "glass_bottle",
            "dye@4");
        put(
            "v3",
            "iron_block",
            "coal_block",
            "iron_ingot",
            "iron_sword",
            "iron_pickaxe",
            "iron_helmet",
            "iron_chestplate",
            "diamond",
            "iron_axe",
            "iron_leggings",
            "iron_boots");
        put(
            "v4",
            "porkchop",
            "beef",
            "chicken",
            "cooked_porkchop",
            "cooked_beef",
            "leather",
            "saddle",
            "leather_chestplate",
            "cooked_chicken",
            "leather_boots");

        // ---------- Mods ----------
        // Forestry: Imker, Foerster
        put(
            "v80",
            "Forestry:beeCombs@0|gold_nugget",
            "Forestry:honeyDrop|slime_ball",
            "Forestry:frameUntreated|item_frame",
            "red_flower",
            "yellow_flower",
            "Forestry:frameProven|painting",
            "Forestry:honeyedSlice|bread",
            "Forestry:beeswax|clay_ball",
            "Forestry:propolis|slime_ball",
            "Forestry:royalJelly|sugar",
            "Forestry:frameImpregnated|stick");
        put(
            "v81",
            "log@0",
            "log@2",
            "log@1",
            "sapling@0",
            "sapling@2",
            "planks@0",
            "planks@2",
            "sapling@1",
            "Forestry:grafter|shears",
            "apple",
            "Forestry:grafterProven|iron_axe",
            "planks@1");
        // SGCraft: Tok'ra
        put(
            "v100",
            "SGCraft:stargateRing@0|quartz_block",
            "SGCraft:sgCoreCrystal|diamond",
            "SGCraft:stargateRing@1|lapis_block",
            "SGCraft:sgControllerCrystal|emerald",
            "SGCraft:sgChevronUpgrade|redstone",
            "SGCraft:sgIrisUpgrade|iron_ingot",
            "gold_block",
            "SGCraft:sgCoreCrystal|diamond",
            "ender_eye",
            "SGCraft:sgControllerCrystal|emerald");
        // Thaumcraft: Zauberer, Bankier
        put(
            "v190",
            "Thaumcraft:ItemShard@0|dye@11",
            "Thaumcraft:ItemShard@1|dye@1",
            "Thaumcraft:ItemShard@2|dye@4",
            "Thaumcraft:ItemShard@3|dye@2",
            "Thaumcraft:ItemThaumonomicon|enchanted_book",
            "Thaumcraft:ItemGoggles|golden_helmet",
            "bookshelf",
            "Thaumcraft:ItemInkwell|dye@0",
            "Thaumcraft:ItemResource@6|gold_nugget",
            "Thaumcraft:ItemThaumonomicon|book",
            "Thaumcraft:ItemBathSalts|glowstone_dust",
            "Thaumcraft:WandCap@1|gold_ingot");
        put(
            "v191",
            "gold_block",
            "Thaumcraft:ItemResource@18|gold_nugget",
            "emerald_block",
            "gold_ingot",
            "emerald",
            "Thaumcraft:ItemLootBag@0|chest",
            "gold_nugget",
            "Thaumcraft:ItemLootBag@1|clock",
            "diamond",
            "paper",
            "Thaumcraft:ItemLootBag@2|emerald");
        // Railcraft: Ingenieur
        put(
            "v456",
            "rail",
            "coal",
            "golden_rail",
            "minecart",
            "Railcraft:part.tie|stick",
            "Railcraft:part.rail|iron_ingot",
            "chest_minecart",
            "Railcraft:tool.crowbar|iron_shovel",
            "detector_rail",
            "furnace_minecart",
            "coal_block",
            "activator_rail");
        // Steve's Carts: Weihnachtsmann
        put(
            "v523",
            "StevesCarts:ModuleComponents@50|wool@14",
            "snow",
            "StevesCarts:ModuleComponents@57|wool@13",
            "cookie",
            "cake",
            "sapling@1",
            "snowball",
            "minecart",
            "StevesCarts:ModuleComponents@53|wool@4",
            "milk_bucket",
            "StevesCarts:ModuleComponents@54|jukebox");
        // Forbidden Magic: Ketzer
        put(
            "v666",
            "netherrack",
            "nether_wart",
            "soul_sand",
            "skull@1",
            "blaze_powder",
            "ForbiddenMagic:EldritchOrb|ender_eye",
            "nether_star",
            "ForbiddenMagic:BlinkFocus|blaze_rod",
            "enchanted_book",
            "nether_brick",
            "ghast_tear",
            "obsidian");
        // Witchery: Apotheker
        put(
            "v2435",
            "witchery:garlic|brown_mushroom",
            "red_mushroom",
            "witchery:seedsmandrake|melon_seeds",
            "witchery:seedsbelladonna|nether_wart",
            "witchery:seedssnowbell|pumpkin_seeds",
            "potion@8193",
            "potion@8196",
            "witchery:cauldronbook|book",
            "potion@8194",
            "spider_eye",
            "glass_bottle",
            "potion@8197",
            "speckled_melon");
        // OpenBlocks: Musikhaendler
        put(
            "v6156",
            "jukebox",
            "record_cat",
            "noteblock",
            "record_blocks",
            "record_chirp",
            "record_far",
            "record_mall",
            "record_mellohi",
            "record_stal",
            "record_strad",
            "record_ward",
            "record_wait",
            "record_13",
            "noteblock");
        // Tinkers' Construct: Tinkerer
        put(
            "v78943",
            "TConstruct:Smeltery@2|stonebrick",
            "TConstruct:materials@2|brick",
            "TConstruct:blankPattern@0|planks@0",
            "TConstruct:hammerHead@2|iron_ingot",
            "TConstruct:pickaxeHead@2|flint",
            "TConstruct:manualBook@0|book",
            "TConstruct:binding@2|stick",
            "TConstruct:blankPattern@1|gold_ingot",
            "TConstruct:toolRod@2|stick",
            "TConstruct:swordBlade@2|iron_sword",
            "TConstruct:materials@2|brick",
            "TConstruct:manualBook@1|book");

        // ---------- Haendler mit eigener Entity-Klasse ----------
        // Witchery: Hobgoblin, Daemon
        put(
            "EntityGoblin",
            "iron_ore",
            "coal",
            "gold_ore",
            "stone_pickaxe",
            "flint",
            "cobblestone",
            "iron_pickaxe",
            "bone",
            "gold_nugget",
            "torch",
            "stone_shovel",
            "mossy_cobblestone");
        put(
            "EntityDemon",
            "netherrack",
            "magma_cream",
            "nether_brick",
            "blaze_rod",
            "blaze_powder",
            "fire_charge",
            "witchery:devilstonguecharm|ghast_tear",
            "gold_nugget",
            "quartz_block",
            "nether_wart",
            "ender_pearl",
            "enchanted_book");
        // Amun-Ra: Roboter-Haendler
        put(
            "EntityRobotVillager",
            "iron_block",
            "redstone",
            "redstone_block",
            "GalacticraftCore:item.oxygenTankLightFull|repeater",
            "GalacticraftCore:item.oxygenTankMedFull|comparator",
            "GalacticraftCore:item.oxygenTankHeavyFull|iron_ingot",
            "GalacticraftCore:item.basicItem@13|redstone",
            "GalacticraftCore:item.basicItem@14|quartz",
            "GalacticraftCore:item.oxygenMask|iron_helmet",
            "GalacticraftCore:item.oxygenGear|hopper",
            "GalacticraftCore:item.sensorLens|glass_bottle");
        // Mr. Food
        put(
            "EntityMrFood",
            "harvestcraft:tomatoItem|apple",
            "harvestcraft:cornItem|wheat",
            "harvestcraft:cabbageItem|melon_block",
            "harvestcraft:hamburgerItem|cooked_beef",
            "harvestcraft:supremepizzaItem|bread",
            "cake",
            "harvestcraft:friedchickenItem|cooked_chicken",
            "harvestcraft:strawberrypieItem|pumpkin_pie",
            "harvestcraft:spagettiItem|mushroom_stew",
            "harvestcraft:hotdogItem|baked_potato",
            "harvestcraft:icecreamItem|cookie",
            "harvestcraft:applejuiceItem|golden_apple");
    }

    private StallGoods() {}

    private static void put(String kind, String... goods) {
        THEMES.put(kind, goods);
    }

    public static Iterable<String> kinds() {
        return THEMES.keySet();
    }

    public static boolean isKnown(String kind) {
        return THEMES.containsKey(kind);
    }

    /** Klassenname fuer Haendler mit eigener Auslage, sonst "v" + Beruf bzw. Klassenname. */
    public static String kindOf(Entity e) {
        String cls = e.getClass()
            .getSimpleName();
        if (!isKnown(cls) && e instanceof EntityVillager) return "v" + ((EntityVillager) e).getProfession();
        return cls;
    }

    /** Waren einer Haendlerart; unbekannte Arten bekommen ihre eigenen Angebote, ohne Haendler ist der Stand leer. */
    public static List<ItemStack> goods(String kind, List<ItemStack> offers) {
        if (!isKnown(kind)) return offers;
        List<ItemStack> list = RESOLVED.get(kind);
        if (list == null) {
            list = new ArrayList<>();
            for (String spec : THEMES.get(kind)) {
                ItemStack s = resolve(spec);
                if (s != null) list.add(s);
            }
            RESOLVED.put(kind, list);
        }
        return list;
    }

    private static ItemStack resolve(String spec) {
        for (String option : spec.split("\\|")) {
            int at = option.indexOf('@');
            String name = at < 0 ? option : option.substring(0, at);
            int meta = at < 0 ? 0 : Integer.parseInt(option.substring(at + 1));
            if (name.indexOf(':') < 0) name = "minecraft:" + name;
            if (!Item.itemRegistry.containsKey(name)) continue;
            return new ItemStack((Item) Item.itemRegistry.getObject(name), 1, meta);
        }
        return null;
    }
}
