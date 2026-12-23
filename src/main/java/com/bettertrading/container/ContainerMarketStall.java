package com.bettertrading.container;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;

import com.bettertrading.Config;
import com.bettertrading.block.BlockMarketStall;
import com.bettertrading.network.MessageTraders;
import com.bettertrading.network.Network;
import com.bettertrading.trade.MerchantFinder;
import com.bettertrading.trade.VillageNames;
import com.bettertrading.trade.VillagerNames;

public class ContainerMarketStall extends Container {

    /** Ein Haendler im Fenster. Auf dem Client sind merchant/entity null und recipes eine Kopie. */
    public static class Entry {

        public int id;
        /** Eigener Name (Namensschild) oder Name eines Nicht-Dorfbewohners; leer = Beruf anzeigen. */
        public String name = "";
        /** Vanilla 0-4, andere Mods hoeher, -1 = kein Dorfbewohner */
        public int profession = -1;
        public int distance;
        public MerchantRecipeList recipes;
        public IMerchant merchant;
        public Entity entity;
    }

    /** x-Position des Handelsbereichs (Slots + Inventar) im Fenster. */
    public static final int TRADE_X = 222;
    /** y der Bezahl-/Ergebnis-Slots und der ersten Inventarzeile (unter der Kopfzeile mit dem Dorfnamen). */
    public static final int TRADE_Y = 67, INV_Y = 98;

    /** Name des naechsten Dorfes, leer = kein Dorf in der Naehe. */
    public String villageName = "";

    public final Map<Integer, Entry> entries = new LinkedHashMap<>();
    public final InventoryTrade tradeInv = new InventoryTrade(this);
    public int selMerchant = -1, selIndex = -1;
    /** eingestellter Suchradius und erlaubtes Maximum (Server rechnet damit, Client zeigt ihn an) */
    public int range, maxRange;

    private static final String RANGE_TAG = "bettertradinggtnh_range";

    protected final EntityPlayer player;
    protected final World world;
    protected final int x, y, z;
    private int tick;
    private int lastHash;
    private boolean sent;

    public ContainerMarketStall(EntityPlayer player, World world, int x, int y, int z) {
        this(player, world, x, y, z, TRADE_X, TRADE_Y, INV_Y);
    }

    /** tradeX/tradeY/invY = Lage des Handelsbereichs und des Inventars im Fenster. */
    protected ContainerMarketStall(EntityPlayer player, World world, int x, int y, int z, int tradeX, int tradeY,
        int invY) {
        this.player = player;
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
        InventoryPlayer inv = player.inventory;
        addSlotToContainer(new Slot(tradeInv, 0, tradeX + 36, tradeY));
        addSlotToContainer(new Slot(tradeInv, 1, tradeX + 62, tradeY));
        addSlotToContainer(new SlotResult(tradeInv, 2, tradeX + 120, tradeY));
        for (int i = 0; i < 3; i++) for (int j = 0; j < 9; j++)
            addSlotToContainer(new Slot(inv, j + i * 9 + 9, tradeX + 8 + j * 18, invY + i * 18));
        for (int i = 0; i < 9; i++) addSlotToContainer(new Slot(inv, i, tradeX + 8 + i * 18, invY + 58));

        maxRange = Config.searchRange;
        range = maxRange;
        if (!world.isRemote) {
            NBTTagCompound data = persistentData(player);
            if (data.hasKey(RANGE_TAG)) range = clampRange(data.getInteger(RANGE_TAG));
            rescan();
        }
    }

    /** Spielerdaten, die Tod und Neustart ueberstehen. */
    private static NBTTagCompound persistentData(EntityPlayer p) {
        NBTTagCompound root = p.getEntityData();
        if (!root.hasKey(EntityPlayer.PERSISTED_NBT_TAG))
            root.setTag(EntityPlayer.PERSISTED_NBT_TAG, new NBTTagCompound());
        return root.getCompoundTag(EntityPlayer.PERSISTED_NBT_TAG);
    }

    private int clampRange(int r) {
        return Math.max(1, Math.min(maxRange, r));
    }

    /** Server: Radius setzen, beim Spieler speichern und sofort neu suchen. */
    public void setRange(EntityPlayerMP p, int newRange) {
        newRange = clampRange(newRange);
        if (newRange == range) return;
        range = newRange;
        persistentData(p).setInteger(RANGE_TAG, range);
        rescan();
        sendData();
    }

    private class SlotResult extends Slot {

        SlotResult(InventoryTrade inv, int index, int x, int y) {
            super(inv, index, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack s) {
            return false;
        }

        @Override
        public void onPickupFromSlot(EntityPlayer p, ItemStack stack) {
            onResultTaken(p);
        }
    }

    // ------------------------------------------------------------ Handel

    public Entry selectedEntry() {
        return entries.get(selMerchant);
    }

    public MerchantRecipe currentRecipe() {
        Entry e = selectedEntry();
        if (e == null || e.recipes == null || selIndex < 0 || selIndex >= e.recipes.size()) return null;
        return (MerchantRecipe) e.recipes.get(selIndex);
    }

    private static boolean same(ItemStack have, ItemStack need) {
        if (have == null || need == null) return false;
        if (have.getItem() != need.getItem()) return false;
        if (need.getItemDamage() != 32767 && have.getItemDamage() != need.getItemDamage()) return false;
        if (need.hasTagCompound()) return have.hasTagCompound() && ItemStack.areItemStackTagsEqual(have, need);
        return true;
    }

    private static boolean pays(ItemStack have, ItemStack need) {
        return same(have, need) && have.stackSize >= need.stackSize;
    }

    /** 1 = Slot0 zahlt Preis1, 2 = vertauscht, 0 = passt nicht. */
    private static int matchOrder(MerchantRecipe r, ItemStack a, ItemStack b) {
        ItemStack buy1 = r.getItemToBuy();
        if (!r.hasSecondItemToBuy()) {
            if (b == null && pays(a, buy1)) return 1;
            if (a == null && pays(b, buy1)) return 2;
            return 0;
        }
        ItemStack buy2 = r.getSecondItemToBuy();
        if (pays(a, buy1) && pays(b, buy2)) return 1;
        if (pays(b, buy1) && pays(a, buy2)) return 2;
        return 0;
    }

    /** Berechnet den Ergebnis-Slot (Client und Server identisch). */
    public void recalc() {
        MerchantRecipe r = currentRecipe();
        ItemStack result = null;
        if (r != null && !r.isRecipeDisabled() && matchOrder(r, tradeInv.stacks[0], tradeInv.stacks[1]) != 0) {
            result = r.getItemToSell()
                .copy();
        }
        tradeInv.stacks[2] = result;
    }

    private void onResultTaken(EntityPlayer p) {
        MerchantRecipe r = currentRecipe();
        if (r == null) return;
        int order = matchOrder(r, tradeInv.stacks[0], tradeInv.stacks[1]);
        if (order == 0) return;
        consume(order == 1 ? 0 : 1, r.getItemToBuy());
        if (r.hasSecondItemToBuy()) consume(order == 1 ? 1 : 0, r.getSecondItemToBuy());

        Entry e = selectedEntry();
        if (!world.isRemote) {
            if (e != null && e.merchant != null) {
                e.merchant.setCustomer(p);
                e.merchant.useRecipe(r); // kann bei Dorfbewohnern neue Angebote freischalten
                e.merchant.setCustomer(null);
                e.merchant.func_110297_a_(r.getItemToSell());
            }
        } else {
            r.incrementToolUses();
        }
        recalc();
    }

    private void consume(int slot, ItemStack need) {
        ItemStack s = tradeInv.stacks[slot];
        s.stackSize -= need.stackSize;
        if (s.stackSize <= 0) tradeInv.stacks[slot] = null;
    }

    // ------------------------------------------------------------ Auswahl

    /** Client: Auswahl lokal merken; der Server fuellt die Slots. */
    public void selectLocal(int merchantId, int index) {
        selMerchant = merchantId;
        selIndex = index;
        recalc();
    }

    /** Server: Haendler/Angebot waehlen (index -1 = nur Haendler), Bezahl-Items aus dem Inventar einlegen. */
    public void selectTrade(EntityPlayerMP p, int merchantId, int index) {
        Entry e = entries.get(merchantId);
        if (e == null || index >= e.recipes.size()) return;
        returnInputs(p);
        selMerchant = merchantId;
        selIndex = Math.max(-1, index);
        MerchantRecipe r = currentRecipe();
        if (r != null && !r.isRecipeDisabled()) {
            tradeInv.stacks[0] = fill(r.getItemToBuy());
            if (r.hasSecondItemToBuy()) tradeInv.stacks[1] = fill(r.getSecondItemToBuy());
        }
        recalc();
        detectAndSendChanges();
    }

    private ItemStack fill(ItemStack need) {
        ItemStack[] main = player.inventory.mainInventory;
        int max = need.getMaxStackSize(), total = 0;
        for (int i = 0; i < main.length && total < max; i++) {
            ItemStack s = main[i];
            if (s != null && same(s, need)) {
                int take = Math.min(s.stackSize, max - total);
                s.stackSize -= take;
                total += take;
                if (s.stackSize <= 0) main[i] = null;
            }
        }
        if (total == 0) return null;
        ItemStack out = need.copy();
        out.stackSize = total;
        return out;
    }

    private void returnInputs(EntityPlayer p) {
        for (int i = 0; i < 2; i++) {
            ItemStack s = tradeInv.stacks[i];
            tradeInv.stacks[i] = null;
            if (s != null && !p.inventory.addItemStackToInventory(s) && s.stackSize > 0) {
                p.dropPlayerItemWithRandomChoice(s, false);
            }
        }
        tradeInv.stacks[2] = null;
    }

    @Override
    public void onContainerClosed(EntityPlayer p) {
        super.onContainerClosed(p);
        if (!world.isRemote) returnInputs(p);
    }

    // ------------------------------------------------- Server: Haendlerliste

    private Entry update(Entry e, Entity en) {
        if (e == null) {
            e = new Entry();
            e.id = en.getEntityId();
            e.entity = en;
            e.merchant = (IMerchant) en;
            if (en instanceof EntityVillager) e.profession = ((EntityVillager) en).getProfession();
        }
        if (en instanceof EntityVillager) {
            EntityLiving l = (EntityLiving) en;
            e.name = l.hasCustomNameTag() ? l.getCustomNameTag() : VillagerNames.forUuid(en.getUniqueID());
        } else {
            e.name = en.getCommandSenderName();
        }
        e.distance = (int) Math.round(Math.sqrt(en.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D)));
        e.recipes = e.merchant.getRecipes(player);
        return e;
    }

    /** Haendler, mit denen gehandelt werden kann. Wird schon im Konstruktor aufgerufen. */
    protected List<Entity> findTraders() {
        return MerchantFinder.find(world, x + 0.5D, y + 0.5D, z + 0.5D, player, range);
    }

    /** Der gewaehlte Haendler ist verschwunden. */
    protected void onTraderGone() {
        player.addChatMessage(new ChatComponentTranslation("bettertrading.trader_gone"));
    }

    /** Neu suchen. Bekannte Haendler behalten ihre Position in der Liste, neue kommen ans Ende. */
    private void rescan() {
        Map<Integer, Entity> found = new LinkedHashMap<>();
        for (Entity en : findTraders()) {
            found.put(en.getEntityId(), en);
        }
        Map<Integer, Entry> fresh = new LinkedHashMap<>();
        for (Entry old : entries.values()) {
            Entity en = found.remove(old.id);
            if (en != null) fresh.put(old.id, update(old, en));
        }
        for (Entity en : found.values()) fresh.put(en.getEntityId(), update(null, en));

        if (selMerchant != -1 && !fresh.containsKey(selMerchant)) {
            returnInputs(player);
            selMerchant = -1;
            selIndex = -1;
            onTraderGone();
        }
        entries.clear();
        entries.putAll(fresh);
        villageName = VillageNames.nameNear(world, x, y, z);
        recalc();
    }

    private void sendData() {
        if (!(player instanceof EntityPlayerMP)) return;
        List<MessageTraders.Wire> list = new ArrayList<>();
        int hash = (17 * 31 + range) * 31 + villageName.hashCode();
        for (Entry e : entries.values()) {
            NBTTagCompound tag = e.recipes.getRecipiesAsTags();
            hash = hash * 31 + e.id;
            hash = hash * 31 + tag.hashCode();
            hash = hash * 31 + e.name.hashCode();
            hash = hash * 31 + e.distance;
            list.add(new MessageTraders.Wire(e.id, e.name, e.profession, e.distance, tag));
        }
        if (sent && hash == lastHash) return;
        sent = true;
        lastHash = hash;
        Network.CHANNEL
            .sendTo(new MessageTraders(windowId, range, maxRange, villageName, list), (EntityPlayerMP) player);
    }

    @Override
    public void detectAndSendChanges() {
        super.detectAndSendChanges();
        if (world.isRemote) return;
        if (sent && ++tick % 5 != 0) return;
        rescan();
        sendData();
    }

    // ------------------------------------------------------ Client: Daten

    public void setClientData(MessageTraders data) {
        range = data.range;
        maxRange = data.maxRange;
        villageName = data.villageName;
        entries.clear();
        for (MessageTraders.Wire w : data.traders) {
            Entry e = new Entry();
            e.id = w.id;
            e.name = w.name;
            e.profession = w.profession;
            e.distance = w.distance;
            e.recipes = new MerchantRecipeList(w.recipes);
            entries.put(e.id, e);
        }
        if (!entries.containsKey(selMerchant)) {
            selMerchant = -1;
            selIndex = -1;
        }
        recalc();
    }

    // ------------------------------------------------------------ Standard

    @Override
    public boolean canInteractWith(EntityPlayer p) {
        return world.getBlock(x, y, z) instanceof BlockMarketStall
            && p.getDistanceSq(x + 0.5D, y + 0.5D, z + 0.5D) <= 64.0D;
    }

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        ItemStack copy = null;
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot != null && slot.getHasStack()) {
            ItemStack stack = slot.getStack();
            copy = stack.copy();
            if (index == 2) {
                if (!mergeItemStack(stack, 3, 39, true)) return null;
                slot.onSlotChange(stack, copy);
            } else if (index != 0 && index != 1) {
                if (index < 30) {
                    if (!mergeItemStack(stack, 30, 39, false)) return null;
                } else if (!mergeItemStack(stack, 3, 30, false)) {
                    return null;
                }
            } else if (!mergeItemStack(stack, 3, 39, false)) {
                return null;
            }
            if (stack.stackSize == 0) slot.putStack(null);
            else slot.onSlotChanged();
            if (stack.stackSize == copy.stackSize) return null;
            slot.onPickupFromSlot(p, stack);
        }
        return copy;
    }
}
