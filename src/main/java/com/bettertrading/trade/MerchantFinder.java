package com.bettertrading.trade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.village.MerchantRecipeList;
import net.minecraft.world.World;

/** Sucht Haendler (alle IMerchant, z. B. Dorfbewohner) im Umkreis eines Punktes. */
public final class MerchantFinder {

    private MerchantFinder() {}

    public static boolean isAllowed(Entity e, EntityPlayer player) {
        if (!(e instanceof IMerchant) || !(e instanceof EntityLivingBase)) return false;
        EntityLivingBase living = (EntityLivingBase) e;
        if (!living.isEntityAlive() || living.isChild()) return false;
        MerchantRecipeList list = ((IMerchant) e).getRecipes(player);
        return list != null && !list.isEmpty();
    }

    /** Alle erlaubten Haendler im Radius, sortiert nach Entfernung. */
    public static List<Entity> find(World world, double cx, double cy, double cz, EntityPlayer player, int range) {
        AxisAlignedBB box = AxisAlignedBB
            .getBoundingBox(cx - range, cy - range, cz - range, cx + range, cy + range, cz + range);
        List<?> all = world.getEntitiesWithinAABB(EntityLivingBase.class, box);
        List<Entity> result = new ArrayList<>();
        double r2 = (double) range * range;
        for (Object o : all) {
            Entity e = (Entity) o;
            if (e.getDistanceSq(cx, cy, cz) <= r2 && isAllowed(e, player)) result.add(e);
        }
        Collections.sort(result, Comparator.comparingDouble(e -> e.getDistanceSq(cx, cy, cz)));
        return result;
    }
}
