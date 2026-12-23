package com.bettertrading;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.bettertrading.client.GuiMarketStall;
import com.bettertrading.client.GuiTraderStall;
import com.bettertrading.container.ContainerMarketStall;
import com.bettertrading.container.ContainerTraderStall;
import com.bettertrading.tile.TileLargeMarketStall;

import cpw.mods.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler {

    public static final int MARKET_STALL = 0;
    public static final int LARGE_MARKET_STALL = 1;

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == LARGE_MARKET_STALL && te instanceof TileLargeMarketStall)
            return new ContainerTraderStall(player, (TileLargeMarketStall) te);
        return id == MARKET_STALL ? new ContainerMarketStall(player, world, x, y, z) : null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (id == LARGE_MARKET_STALL && te instanceof TileLargeMarketStall)
            return new GuiTraderStall(new ContainerTraderStall(player, (TileLargeMarketStall) te));
        return id == MARKET_STALL ? new GuiMarketStall(new ContainerMarketStall(player, world, x, y, z)) : null;
    }
}
