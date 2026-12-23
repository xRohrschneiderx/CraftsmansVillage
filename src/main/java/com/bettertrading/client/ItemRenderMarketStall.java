package com.bettertrading.client;

import java.util.Collections;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

public class ItemRenderMarketStall implements IItemRenderer {

    private final boolean large;

    public ItemRenderMarketStall(boolean large) {
        this.large = large;
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return helper == ItemRendererHelper.INVENTORY_BLOCK || helper == ItemRendererHelper.ENTITY_ROTATION
            || helper == ItemRendererHelper.ENTITY_BOBBING;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(TextureMap.locationBlocksTexture);
        GL11.glPushMatrix();
        switch (type) {
            case INVENTORY:
                GL11.glScalef(0.32F, 0.32F, 0.32F);
                break;
            case ENTITY:
                GL11.glScalef(0.25F, 0.25F, 0.25F);
                break;
            default: // EQUIPPED / EQUIPPED_FIRST_PERSON: Ursprung an der Blockecke
                GL11.glTranslatef(0.5F, 0.5F, 0.5F);
                GL11.glScalef(0.3F, 0.3F, 0.3F);
                break;
        }
        GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
        if (large) {
            GL11.glScalef(0.88F, 0.88F, 0.88F);
            GL11.glTranslated(-0.5, -1.5, -1.42);
            // leer wie nach dem Platzieren; blau-gelb, im Unterschied zum kleinen Stand
            LargeStallModel.renderBlocks(0xF000F0, Collections.emptyList(), 11, 4);
        } else {
            GL11.glTranslated(-0.5, -1.5, -0.92);
            MarketStallModel.render(0xF000F0);
        }
        GL11.glPopMatrix();
    }
}
