package com.bettertrading.block;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.world.World;

/** Platziert den Stand: 1 links, 1 rechts, 2 bzw. 3 tief (vom Spieler weg), 3 hoch. */
public class ItemBlockMarketStall extends ItemBlock {

    private final StallLayout layout;

    public ItemBlockMarketStall(Block block) {
        super(block);
        layout = ((BlockMarketStall) block).layout;
    }

    private static boolean isFree(World world, int x, int y, int z, int f, List<int[]> cells) {
        for (int[] c : cells) {
            int px = x + StallLayout.dx(c[0], c[2], f);
            int py = y + c[1];
            int pz = z + StallLayout.dz(c[0], c[2], f);
            if (!world.getBlock(px, py, pz)
                .isReplaceable(world, px, py, pz)) return false;
        }
        return true;
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        int f = StallLayout.facingFromYaw(player.rotationYaw);

        if (y + 2 >= world.getHeight() || !isFree(world, x, y, z, f, layout.cells)
            || !isFree(world, x, y, z, f, layout.openCells)) {
            return fail(world, player);
        }

        if (!world.setBlock(x, y, z, field_150939_a, f, 3)) return false;
        for (int[] c : layout.openCells) { // Gras u. Ae. aus dem Innenraum entfernen
            world.setBlockToAir(x + StallLayout.dx(c[0], c[2], f), y + c[1], z + StallLayout.dz(c[0], c[2], f));
        }
        for (int[] c : layout.cells) {
            if (StallLayout.isMaster(c)) continue;
            world.setBlock(
                x + StallLayout.dx(c[0], c[2], f),
                y + c[1],
                z + StallLayout.dz(c[0], c[2], f),
                ModBlocks.marketStallPart,
                StallLayout.isLantern(c) ? 1 : 0,
                3);
        }
        field_150939_a.onBlockPlacedBy(world, x, y, z, player, stack);
        return true;
    }

    private boolean fail(World world, EntityPlayer player) {
        if (!world.isRemote) {
            player.addChatMessage(new ChatComponentTranslation("bettertrading.market_stall.no_space", layout.depth));
        }
        return false;
    }
}
