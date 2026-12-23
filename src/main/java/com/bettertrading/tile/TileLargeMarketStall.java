package com.bettertrading.tile;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.village.MerchantRecipe;
import net.minecraft.village.MerchantRecipeList;

import com.bettertrading.block.StallLayout;
import com.bettertrading.trade.StallGoods;
import com.bettertrading.trade.TraderCapture;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Grosser Marktstand mit zufaelligen Dachfarben. In der Mitte steht hoechstens ein Haendler; er kommt ueber ein
 * gefuelltes Gefaess im Eingang herein und ueber ein leeres wieder heraus. Die Auslage zeigt seine Waren.
 */
public class TileLargeMarketStall extends TileMarketStall implements IInventory {

    public static final int IN = 0, OUT = 1;

    private static final int CHECK_INTERVAL = 20;
    /** So lange darf der Haendler fehlen (Chunk laedt noch), bevor der Stand als leer gilt. */
    private static final int MISSING_TICKS = 20;
    /** Mindestabstand der beiden Dachfarben im RGB-Raum, damit die Streifen erkennbar sind. */
    private static final int MIN_COLOR_DISTANCE = 130;

    /** Wollfarben (Metadata) der Dachstreifen, -1 = noch nicht ausgelost. */
    public int colorA = -1, colorB = -1;
    /** Haendlerart, siehe {@link StallGoods#kindOf}; leer = kein Haendler. */
    public String kind = "";
    /** Verkaufte Items; nur gefuellt, wenn es fuer die Haendlerart keine feste Auslage gibt. */
    public List<ItemStack> offers = new ArrayList<>();

    private final ItemStack[] slots = new ItemStack[2];
    private UUID traderId;
    private EntityLiving trader;
    private int ticks, missing;

    @Override
    public boolean canUpdate() {
        return true;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        if (colorA < 0) {
            rollColors(worldObj.rand);
            sync();
        }
        ticks++;
        if (traderId != null) tickTrader();
        if (slots[IN] != null) processInput();
    }

    private void rollColors(Random rnd) {
        colorA = rnd.nextInt(16);
        do {
            colorB = rnd.nextInt(16);
        } while (colorDistance(colorA, colorB) < MIN_COLOR_DISTANCE);
    }

    private static double colorDistance(int woolA, int woolB) {
        int a = ItemDye.field_150922_c[15 - woolA], b = ItemDye.field_150922_c[15 - woolB];
        int dr = (a >> 16 & 255) - (b >> 16 & 255), dg = (a >> 8 & 255) - (b >> 8 & 255), db = (a & 255) - (b & 255);
        return Math.sqrt(dr * dr + dg * dg + db * db);
    }

    // ------------------------------------------------------------ Haendler in der Mitte

    /** Server: der Haendler in der Mitte oder null. */
    public EntityLiving getTrader() {
        return trader != null && trader.isEntityAlive() ? trader : null;
    }

    private int facing() {
        return getBlockMetadata() & 3;
    }

    private double centerX() {
        return xCoord + StallLayout.dx(0, 1, facing()) + 0.5D;
    }

    private double centerZ() {
        return zCoord + StallLayout.dz(0, 1, facing()) + 0.5D;
    }

    private void tickTrader() {
        if (getTrader() == null || ticks % CHECK_INTERVAL == 0) trader = findTrader();
        if (trader == null) {
            boolean loaded = worldObj.blockExists((int) Math.floor(centerX()), yCoord, (int) Math.floor(centerZ()));
            if (loaded && ++missing > MISSING_TICKS) setTrader(null); // tot, gefangen oder entfernt
            return;
        }
        missing = 0;
        // festhalten: eigene Laufwege abbrechen und zurueck auf den Platz setzen
        trader.getNavigator()
            .clearPathEntity();
        trader.motionX = trader.motionY = trader.motionZ = 0.0D;
        trader.fallDistance = 0.0F;
        if (trader.getDistanceSq(centerX(), yCoord, centerZ()) > 0.001D) {
            trader.setPosition(centerX(), yCoord, centerZ());
        }
        if (ticks % CHECK_INTERVAL == 0) updateDisplay();
    }

    private EntityLiving findTrader() {
        double x = centerX(), z = centerZ();
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(x - 4, yCoord - 4, z - 4, x + 4, yCoord + 4, z + 4);
        for (Object o : worldObj.getEntitiesWithinAABB(EntityLiving.class, box)) {
            EntityLiving e = (EntityLiving) o;
            if (e.isEntityAlive() && e.getUniqueID()
                .equals(traderId)) return e;
        }
        return null;
    }

    private void setTrader(EntityLiving e) {
        trader = e;
        traderId = e == null ? null : e.getUniqueID();
        missing = 0;
        markDirty();
        updateDisplay();
    }

    /** Volles Gefaess: Haendler einsetzen. Leeres Gefaess: Haendler herausnehmen. Ergebnis liegt im Ausgang. */
    private void processInput() {
        ItemStack in = slots[IN];
        if (!isItemValidForSlot(IN, in)) return;
        if (TraderCapture.isFilled(in)) {
            ItemStack empty = TraderCapture.emptied(in);
            if (traderId != null || !fitsOutput(empty)) return;
            EntityLiving e = TraderCapture
                .create(in, worldObj, centerX(), yCoord, centerZ(), facing() * 90.0F + 180.0F);
            if (e == null || !worldObj.spawnEntityInWorld(e)) return;
            finish(empty);
            setTrader(e);
        } else {
            if (getTrader() == null || slots[OUT] != null) return;
            ItemStack filled = TraderCapture.capture(in, trader);
            if (filled == null) return;
            finish(filled);
            setTrader(null);
        }
    }

    private boolean fitsOutput(ItemStack s) {
        ItemStack out = slots[OUT];
        return out == null
            || out.isItemEqual(s) && ItemStack.areItemStackTagsEqual(out, s) && out.stackSize < out.getMaxStackSize();
    }

    private void finish(ItemStack result) {
        decrStackSize(IN, 1);
        if (slots[OUT] == null) slots[OUT] = result;
        else slots[OUT].stackSize++;
        markDirty();
    }

    // ------------------------------------------------------------ Auslage

    private void updateDisplay() {
        String newKind = trader == null ? "" : StallGoods.kindOf(trader);
        List<ItemStack> newOffers = new ArrayList<>();
        if (trader != null && !StallGoods.isKnown(newKind)) {
            EntityPlayer player = worldObj.getClosestPlayer(xCoord, yCoord, zCoord, 64.0D);
            if (player == null) return; // niemand sieht den Stand
            MerchantRecipeList list = ((IMerchant) trader).getRecipes(player);
            for (int i = 0; list != null && i < list.size() && newOffers.size() < StallGoods.SLOTS; i++) {
                ItemStack sold = ((MerchantRecipe) list.get(i)).getItemToSell();
                if (sold != null && sold.getItem() != null) newOffers.add(sold.copy());
            }
        }
        if (newKind.equals(kind) && sameStacks(newOffers, offers)) return;
        kind = newKind;
        offers = newOffers;
        sync();
    }

    private static boolean sameStacks(List<ItemStack> a, List<ItemStack> b) {
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) if (!ItemStack.areItemStacksEqual(a.get(i), b.get(i))) return false;
        return true;
    }

    private void sync() {
        markDirty();
        worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    // ------------------------------------------------------------ Speichern und Senden

    private void writeDisplay(NBTTagCompound tag) {
        tag.setInteger("colorA", colorA);
        tag.setInteger("colorB", colorB);
        tag.setString("kind", kind);
        NBTTagList list = new NBTTagList();
        for (ItemStack s : offers) list.appendTag(s.writeToNBT(new NBTTagCompound()));
        tag.setTag("offers", list);
    }

    private void readDisplay(NBTTagCompound tag) {
        colorA = tag.hasKey("colorA") ? tag.getInteger("colorA") : -1;
        colorB = tag.hasKey("colorB") ? tag.getInteger("colorB") : -1;
        kind = tag.getString("kind");
        List<ItemStack> read = new ArrayList<>();
        NBTTagList list = tag.getTagList("offers", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            ItemStack s = ItemStack.loadItemStackFromNBT(list.getCompoundTagAt(i));
            if (s != null) read.add(s);
        }
        offers = read;
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        writeDisplay(tag);
        for (int i = 0; i < slots.length; i++) {
            if (slots[i] != null) tag.setTag("slot" + i, slots[i].writeToNBT(new NBTTagCompound()));
        }
        if (traderId != null) {
            tag.setLong("occupantMost", traderId.getMostSignificantBits());
            tag.setLong("occupantLeast", traderId.getLeastSignificantBits());
        }
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        readDisplay(tag);
        for (int i = 0; i < slots.length; i++) {
            slots[i] = ItemStack.loadItemStackFromNBT(tag.getCompoundTag("slot" + i));
        }
        traderId = tag.hasKey("occupantMost") ? new UUID(tag.getLong("occupantMost"), tag.getLong("occupantLeast"))
            : null;
        if (traderId == null) { // auch Staende aus Version 1.1.0 starten leer
            kind = "";
            offers = new ArrayList<>();
        }
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeDisplay(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        readDisplay(pkt.func_148857_g());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB.getBoundingBox(xCoord - 3, yCoord, zCoord - 3, xCoord + 4, yCoord + 3, zCoord + 4);
    }

    // ------------------------------------------------------------ Eingang und Ausgang

    @Override
    public int getSizeInventory() {
        return slots.length;
    }

    @Override
    public ItemStack getStackInSlot(int i) {
        return slots[i];
    }

    @Override
    public ItemStack decrStackSize(int i, int amount) {
        if (slots[i] == null) return null;
        ItemStack result = slots[i].splitStack(Math.min(amount, slots[i].stackSize));
        if (slots[i].stackSize <= 0) slots[i] = null;
        markDirty();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int i) {
        ItemStack s = slots[i];
        slots[i] = null;
        return s;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        slots[i] = s;
        markDirty();
    }

    @Override
    public String getInventoryName() {
        return "tile.bettertrading.large_market_stall.name";
    }

    @Override
    public boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public int getInventoryStackLimit() {
        return 64;
    }

    @Override
    public boolean isUseableByPlayer(EntityPlayer p) {
        return worldObj.getTileEntity(xCoord, yCoord, zCoord) == this
            && p.getDistanceSq(xCoord + 0.5D, yCoord + 0.5D, zCoord + 0.5D) <= 64.0D;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    /** Eingang: leere Gefaesse und solche mit einem Haendler. */
    @Override
    public boolean isItemValidForSlot(int i, ItemStack s) {
        return i == IN && (TraderCapture.isUsableEmpty(s) || TraderCapture.holdsTrader(s));
    }
}
