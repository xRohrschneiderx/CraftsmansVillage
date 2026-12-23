package com.bettertrading.client;

import java.util.List;

import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.bettertrading.tile.TileLargeMarketStall;
import com.bettertrading.trade.StallGoods;

public class RenderMarketStall extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partialTicks) {
        int facing = te.getBlockMetadata() & 3;
        int brightness = te.getWorldObj()
            .getLightBrightnessForSkyBlocks(te.xCoord, te.yCoord + 1, te.zCoord, 0);

        bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5, y, z + 0.5);
        GL11.glRotatef(-90.0F * facing, 0.0F, 1.0F, 0.0F);
        // Modell schaut nach -z, steht also mit der Front zum Spieler, wenn facing = Blickrichtung
        GL11.glTranslated(-0.5, 0.0, -0.5);
        if (te instanceof TileLargeMarketStall) {
            TileLargeMarketStall stall = (TileLargeMarketStall) te;
            List<ItemStack> goods = StallGoods.goods(stall.kind, stall.offers);
            // Bis der Server die Dachfarben geschickt hat: rot-weiss
            boolean colored = stall.colorA >= 0 && stall.colorB >= 0;
            LargeStallModel.renderBlocks(brightness, goods, colored ? stall.colorA : 14, colored ? stall.colorB : 0);
            bindTexture(TextureMap.locationItemsTexture);
            LargeStallModel.renderItems(brightness, goods);
        } else {
            MarketStallModel.render(brightness);
        }
        GL11.glPopMatrix();
    }
}
