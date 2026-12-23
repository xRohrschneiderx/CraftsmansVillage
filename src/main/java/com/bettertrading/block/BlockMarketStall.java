package com.bettertrading.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.bettertrading.BetterTrading;
import com.bettertrading.GuiHandler;
import com.bettertrading.tile.TileLargeMarketStall;
import com.bettertrading.tile.TileMarketStall;

/** Hauptblock des Marktstands. Metadata = Facing. Zeichnet das ganze Modell per TESR. */
public class BlockMarketStall extends Block {

    /** Verhindert Rekursion, waehrend der Stand abgebaut wird. */
    static boolean removing = false;

    public final StallLayout layout;

    public BlockMarketStall(String name, StallLayout layout) {
        super(Material.wood);
        this.layout = layout;
        setBlockName(BetterTrading.MODID + "." + name);
        setBlockTextureName("planks_big_oak");
        setHardness(2.0F);
        setResistance(5.0F);
        setStepSound(soundTypeWood);
        setHarvestLevel("axe", 0);
        setLightOpacity(0);
        setCreativeTab(CreativeTabs.tabDecorations);
        // Hauptblock liegt immer vorne unten: Auslage auf Hoehe einer halben Stufe
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.5F, 1.0F);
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

    /** Oeffnet das Haendlerfenster fuer den Stand mit Hauptblock bei (x, y, z). */
    public static boolean openGui(World world, int x, int y, int z, EntityPlayer player) {
        if (!world.isRemote) {
            boolean large = world.getTileEntity(x, y, z) instanceof TileLargeMarketStall;
            player.openGui(
                BetterTrading.instance,
                large ? GuiHandler.LARGE_MARKET_STALL : GuiHandler.MARKET_STALL,
                world,
                x,
                y,
                z);
        }
        return true;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hitX,
        float hitY, float hitZ) {
        if (player.isSneaking()) return false;
        return openGui(world, x, y, z, player);
    }

    @Override
    public int damageDropped(int meta) {
        return 0;
    }

    @Override
    public boolean hasTileEntity(int metadata) {
        return true;
    }

    @Override
    public TileEntity createTileEntity(World world, int metadata) {
        return layout == StallLayout.LARGE ? new TileLargeMarketStall() : new TileMarketStall();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        if (!removing) {
            removing = true;
            try {
                for (int[] c : layout.cells) {
                    if (StallLayout.isMaster(c)) continue;
                    int px = x + StallLayout.dx(c[0], c[2], meta);
                    int py = y + c[1];
                    int pz = z + StallLayout.dz(c[0], c[2], meta);
                    if (world.getBlock(px, py, pz) == ModBlocks.marketStallPart) {
                        world.setBlockToAir(px, py, pz);
                    }
                }
            } finally {
                removing = false;
            }
        }
        TileEntity te = world.getTileEntity(x, y, z);
        if (!world.isRemote && te instanceof TileLargeMarketStall) {
            TileLargeMarketStall stall = (TileLargeMarketStall) te;
            for (int i = 0; i < stall.getSizeInventory(); i++) {
                ItemStack s = stall.getStackInSlotOnClosing(i);
                if (s != null) dropBlockAsItem(world, x, y, z, s);
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
