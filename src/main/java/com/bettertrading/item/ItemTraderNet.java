package com.bettertrading.item;

import java.util.List;

import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Facing;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import com.bettertrading.BetterTrading;
import com.bettertrading.trade.TraderCapture;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Netz zum Fangen von Haendlern (Rechtsklick, siehe TraderEvents). Rechtsklick auf Boden laesst frei. */
public class ItemTraderNet extends Item {

    @SideOnly(Side.CLIENT)
    private IIcon filledIcon;

    public ItemTraderNet() {
        setUnlocalizedName(BetterTrading.MODID + ".trader_net");
        setTextureName(BetterTrading.MODID + ":trader_net");
        if (TraderCapture.netEnabled) setCreativeTab(CreativeTabs.tabTools);
        setFull3D();
    }

    @Override
    public int getItemStackLimit(ItemStack stack) {
        return TraderCapture.isFilled(stack) ? 1 : 16;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ) {
        if (!TraderCapture.isFilled(stack)) return false;
        if (world.isRemote) return true;
        EntityLiving trader = TraderCapture.create(
            stack,
            world,
            x + Facing.offsetsXForSide[side] + 0.5D,
            y + Facing.offsetsYForSide[side],
            z + Facing.offsetsZForSide[side] + 0.5D,
            player.rotationYaw + 180.0F);
        if (trader == null || !world.getCollidingBoundingBoxes(trader, trader.boundingBox)
            .isEmpty()) return false;
        if (!world.spawnEntityInWorld(trader)) return false;
        if (!player.capabilities.isCreativeMode) stack.setTagCompound(null);
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer player, List lines, boolean advanced) {
        if (TraderCapture.isFilled(stack)) lines.add(TraderCapture.describe(stack));
        else lines.add(
            StatCollector.translateToLocal(
                TraderCapture.netEnabled ? "bettertrading.trader_net.empty" : "bettertrading.trader_net.disabled"));
    }

    /** Abgeschaltet auch nicht in NEI auflisten. */
    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List items) {
        if (TraderCapture.netEnabled) super.getSubItems(item, tab, items);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);
        filledIcon = register.registerIcon(getIconString() + "_filled");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        return TraderCapture.isFilled(stack) ? filledIcon : itemIcon;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return getIconIndex(stack);
    }
}
