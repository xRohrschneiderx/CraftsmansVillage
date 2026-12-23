package com.bettertrading.block;

import java.util.List;
import java.util.Random;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import com.bettertrading.BetterTrading;
import com.bettertrading.compat.EtFuturum;

/** Unsichtbarer Teilblock beider Marktstaende. Metadata 1 = leuchtet (Laterne). */
public class BlockMarketStallPart extends Block {

    public BlockMarketStallPart() {
        super(Material.wood);
        setBlockName(BetterTrading.MODID + ".market_stall_part");
        setBlockTextureName("planks_big_oak");
        setHardness(2.0F);
        setResistance(5.0F);
        setStepSound(soundTypeWood);
        setHarvestLevel("axe", 0);
        setLightOpacity(0);
    }

    /** Sucht den Hauptblock, zu dem diese Position gehoert. Liefert {x, y, z} oder null. */
    public static int[] findMaster(IBlockAccess world, int x, int y, int z) {
        int[] r = locate(world, x, y, z);
        return r == null ? null : new int[] { r[0], r[1], r[2] };
    }

    /** Aufbau des Stands mit Hauptblock an dieser Position oder null. */
    private static StallLayout layoutAt(IBlockAccess world, int x, int y, int z) {
        Block b = world.getBlock(x, y, z);
        return b instanceof BlockMarketStall ? ((BlockMarketStall) b).layout : null;
    }

    /** Liefert {masterX, masterY, masterZ, lx, ly, lz} oder null. */
    private static int[] locate(IBlockAccess world, int x, int y, int z) {
        for (int my = y - 2; my <= y; my++) {
            for (int mx = x - 2; mx <= x + 2; mx++) {
                for (int mz = z - 2; mz <= z + 2; mz++) {
                    StallLayout layout = layoutAt(world, mx, my, mz);
                    if (layout == null) continue;
                    int f = world.getBlockMetadata(mx, my, mz);
                    for (int[] c : layout.cells) {
                        if (mx + StallLayout.dx(c[0], c[2], f) == x && my + c[1] == y
                            && mz + StallLayout.dz(c[0], c[2], f) == z) {
                            return new int[] { mx, my, mz, c[0], c[1], c[2] };
                        }
                    }
                }
            }
        }
        return null;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int[] r = locate(world, x, y, z);
        StallLayout layout = r == null ? null : layoutAt(world, r[0], r[1], r[2]);
        float[] h = layout == null ? new float[] { 0.0F, 1.0F } : layout.bounds(r[4], r[5]);
        setBlockBounds(0.0F, h[0], 0.0F, 1.0F, h[1], 1.0F);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
        Entity entity) {
        setBlockBoundsBasedOnState(world, x, y, z);
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
    }

    @Override
    public void setBlockBoundsForItemRender() {
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (player.isSneaking()) return false;
        int[] m = findMaster(world, x, y, z);
        return m != null && BlockMarketStall.openGui(world, m[0], m[1], m[2], player);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    public int getLightValue(IBlockAccess world, int x, int y, int z) {
        return world.getBlockMetadata(x, y, z) == 1 ? EtFuturum.lanternLight : 0;
    }

    @Override
    public Item getItemDropped(int meta, Random random, int fortune) {
        return null;
    }

    @Override
    public int quantityDropped(Random random) {
        return 0;
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        int[] m = findMaster(world, x, y, z);
        return new ItemStack(m == null ? ModBlocks.marketStall : world.getBlock(m[0], m[1], m[2]));
    }

    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        int[] m = findMaster(world, x, y, z);
        if (m != null) {
            if (!world.isRemote && !player.capabilities.isCreativeMode) {
                dropBlockAsItem(world, m[0], m[1], m[2], new ItemStack(world.getBlock(m[0], m[1], m[2])));
            }
            world.setBlockToAir(m[0], m[1], m[2]);
        }
        return world.setBlockToAir(x, y, z);
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        // z. B. Explosion: ganzen Stand entfernen
        if (!BlockMarketStall.removing) {
            int[] m = findMaster(world, x, y, z);
            if (m != null) world.setBlockToAir(m[0], m[1], m[2]);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
