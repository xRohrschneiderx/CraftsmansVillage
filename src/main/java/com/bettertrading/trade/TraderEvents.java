package com.bettertrading.trade;

import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.EntityInteractEvent;

import com.bettertrading.block.BlockMarketStall;
import com.bettertrading.block.ModBlocks;
import com.bettertrading.block.StallLayout;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Rechtsklick auf Haendler: mit dem Netz fangen, im grossen Marktstand dessen Fenster oeffnen. */
public class TraderEvents {

    @SubscribeEvent
    public void onInteract(EntityInteractEvent event) {
        EntityPlayer player = event.entityPlayer;
        Entity target = event.target;
        if (!(target instanceof IMerchant)) return;
        ItemStack held = player.getCurrentEquippedItem();
        if (held != null && held.getItem() == ModBlocks.traderNet && TraderCapture.isUsableEmpty(held)) {
            // vor dem Dorfbewohner reagieren, sonst wuerde sich sein Handelsfenster oeffnen
            event.setCanceled(true);
            player.swingItem();
            if (!player.worldObj.isRemote && TraderCapture.canCapture(target)) {
                give(player, held, TraderCapture.capture(held, (EntityLiving) target));
            }
        } else if (!player.isSneaking()) {
            int[] stall = stallAround(target);
            if (stall == null) return;
            event.setCanceled(true);
            BlockMarketStall.openGui(player.worldObj, stall[0], stall[1], stall[2], player);
        }
    }

    private static void give(EntityPlayer player, ItemStack held, ItemStack filled) {
        if (filled == null) return;
        if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
            player.inventory.setInventorySlotContents(player.inventory.currentItem, filled);
        } else if (!player.inventory.addItemStackToInventory(filled)) {
            player.dropPlayerItemWithRandomChoice(filled, false);
        }
    }

    /** Hauptblock des grossen Stands, in dessen Mitte das Wesen steht, oder null. */
    private static int[] stallAround(Entity e) {
        World w = e.worldObj;
        int x = MathHelper.floor_double(e.posX), y = MathHelper.floor_double(e.posY + 0.1D),
            z = MathHelper.floor_double(e.posZ);
        for (int f = 0; f < 4; f++) {
            int mx = x - StallLayout.dx(0, 1, f), mz = z - StallLayout.dz(0, 1, f);
            Block b = w.getBlock(mx, y, mz);
            if (b == ModBlocks.largeMarketStall && (w.getBlockMetadata(mx, y, mz) & 3) == f) {
                return new int[] { mx, y, mz };
            }
        }
        return null;
    }
}
