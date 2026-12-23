package com.bettertrading.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

/** 3 Slots: 0/1 = Bezahlung, 2 = Ergebnis (wird vom Container berechnet). */
public class InventoryTrade implements IInventory {

    public final ItemStack[] stacks = new ItemStack[3];
    private final ContainerMarketStall container;

    public InventoryTrade(ContainerMarketStall container) {
        this.container = container;
    }

    @Override
    public int getSizeInventory() {
        return 3;
    }

    @Override
    public ItemStack getStackInSlot(int i) {
        return stacks[i];
    }

    @Override
    public ItemStack decrStackSize(int i, int amount) {
        if (stacks[i] == null) return null;
        if (i == 2) {
            ItemStack r = stacks[2];
            stacks[2] = null;
            return r;
        }
        ItemStack result;
        if (stacks[i].stackSize <= amount) {
            result = stacks[i];
            stacks[i] = null;
        } else {
            result = stacks[i].splitStack(amount);
            if (stacks[i].stackSize == 0) stacks[i] = null;
        }
        container.recalc();
        return result;
    }

    @Override
    public ItemStack getStackInSlotOnClosing(int i) {
        ItemStack s = stacks[i];
        stacks[i] = null;
        return s;
    }

    @Override
    public void setInventorySlotContents(int i, ItemStack s) {
        stacks[i] = s;
        if (s != null && s.stackSize > getInventoryStackLimit()) s.stackSize = getInventoryStackLimit();
        if (i != 2) container.recalc();
    }

    @Override
    public String getInventoryName() {
        return "container.bettertrading.market_stall";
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
    public void markDirty() {}

    @Override
    public boolean isUseableByPlayer(EntityPlayer p) {
        return true;
    }

    @Override
    public void openInventory() {}

    @Override
    public void closeInventory() {}

    @Override
    public boolean isItemValidForSlot(int i, ItemStack s) {
        return true;
    }
}
