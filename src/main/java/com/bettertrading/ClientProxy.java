package com.bettertrading;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;

import com.bettertrading.block.ModBlocks;
import com.bettertrading.client.ItemRenderMarketStall;
import com.bettertrading.client.RenderMarketStall;
import com.bettertrading.tile.TileLargeMarketStall;
import com.bettertrading.tile.TileMarketStall;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.event.FMLInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        ClientRegistry.bindTileEntitySpecialRenderer(TileMarketStall.class, new RenderMarketStall());
        ClientRegistry.bindTileEntitySpecialRenderer(TileLargeMarketStall.class, new RenderMarketStall());
        MinecraftForgeClient
            .registerItemRenderer(Item.getItemFromBlock(ModBlocks.marketStall), new ItemRenderMarketStall(false));
        MinecraftForgeClient
            .registerItemRenderer(Item.getItemFromBlock(ModBlocks.largeMarketStall), new ItemRenderMarketStall(true));
    }

    @Override
    public EntityPlayer getClientPlayer() {
        return Minecraft.getMinecraft().thePlayer;
    }
}
