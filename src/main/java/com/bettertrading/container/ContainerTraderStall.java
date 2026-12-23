package com.bettertrading.container;

import java.util.Collections;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.bettertrading.tile.TileLargeMarketStall;
import com.bettertrading.trade.MerchantFinder;

/** Fenster des grossen Stands: Handel nur mit dem Haendler in der Mitte, dazu Ein- und Ausgang fuer Gefaesse. */
public class ContainerTraderStall extends ContainerMarketStall {

    public static final int RIGHT_X = 112, CAPTURE_Y = 31, STALL_TRADE_Y = 64, STALL_INV_Y = 98;
    /** Slot-Nummern hinter Handel (0-2) und Spielerinventar (3-38). */
    public static final int SLOT_IN = 39, SLOT_OUT = 40;

    public ContainerTraderStall(EntityPlayer player, TileLargeMarketStall tile) {
        super(player, tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord, RIGHT_X, STALL_TRADE_Y, STALL_INV_Y);
        addSlotToContainer(new StallSlot(tile, TileLargeMarketStall.IN, RIGHT_X + 49, CAPTURE_Y));
        addSlotToContainer(new StallSlot(tile, TileLargeMarketStall.OUT, RIGHT_X + 120, CAPTURE_Y));
    }

    private static class StallSlot extends Slot {

        StallSlot(TileLargeMarketStall tile, int index, int x, int y) {
            super(tile, index, x, y);
        }

        @Override
        public boolean isItemValid(ItemStack s) {
            return inventory.isItemValidForSlot(getSlotIndex(), s);
        }
    }

    /** Der Haendler in der Mitte oder null, wenn der Stand leer ist. */
    public Entry trader() {
        return entries.isEmpty() ? null
            : entries.values()
                .iterator()
                .next();
    }

    @Override
    protected List<Entity> findTraders() {
        TileLargeMarketStall tile = (TileLargeMarketStall) world.getTileEntity(x, y, z);
        Entity e = tile == null ? null : tile.getTrader();
        return e != null && MerchantFinder.isAllowed(e, player) ? Collections.singletonList(e)
            : Collections.emptyList();
    }

    @Override
    protected void onTraderGone() {} // der Spieler hat ihn meist selbst herausgenommen

    @Override
    public ItemStack transferStackInSlot(EntityPlayer p, int index) {
        Slot slot = (Slot) inventorySlots.get(index);
        if (slot == null || !slot.getHasStack()) return null;
        ItemStack stack = slot.getStack();
        boolean fromStall = index == SLOT_IN || index == SLOT_OUT;
        boolean toStall = index >= 3 && !fromStall && ((Slot) inventorySlots.get(SLOT_IN)).isItemValid(stack);
        if (!fromStall && !toStall) return super.transferStackInSlot(p, index);

        ItemStack copy = stack.copy();
        if (fromStall ? !mergeItemStack(stack, 3, 39, false) : !mergeItemStack(stack, SLOT_IN, SLOT_IN + 1, false)) {
            return null;
        }
        if (stack.stackSize == 0) slot.putStack(null);
        else slot.onSlotChanged();
        return copy;
    }
}
