package com.bettertrading.trade;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.IMerchant;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import cpw.mods.fml.common.Loader;

/**
 * Haendler in Items fangen und wieder freilassen. Haendlernetz, Soul Vial (Ender IO) und goldenes Lasso
 * (Extra Utilities) speichern gleich: die Entity-Daten samt "id" liegen direkt im NBT des Items.
 */
public final class TraderCapture {

    public static final String NET = "bettertrading:trader_net";
    private static final String SOUL_VIAL = "EnderIO:itemSoulVessel";
    private static final String LASSO = "ExtraUtilities:golden_lasso";

    /**
     * Das Netz ist nur ein Ersatz: Mit Ender IO oder Extra Utilities ist es aus (kein Rezept, kein Fangen).
     * Volle Netze lassen sich trotzdem noch leeren, damit kein Haendler verloren geht.
     */
    public static boolean netEnabled = true;

    private TraderCapture() {}

    /** Vor dem Registrieren der Items aufrufen. */
    public static void init() {
        netEnabled = !Loader.isModLoaded("EnderIO") && !Loader.isModLoaded("ExtraUtilities");
    }

    /** Gefaess, mit dem gerade ein Haendler gefangen werden kann. */
    public static boolean isUsableEmpty(ItemStack s) {
        return isContainer(s) && !isFilled(s) && (netEnabled || !is(s, NET));
    }

    private static boolean is(ItemStack s, String name) {
        return name.equals(Item.itemRegistry.getNameForObject(s.getItem()));
    }

    /** Netz, Soul Vial oder goldenes Lasso, egal ob leer oder voll. */
    public static boolean isContainer(ItemStack s) {
        return s != null && (is(s, NET) || is(s, SOUL_VIAL) || is(s, LASSO));
    }

    public static boolean isFilled(ItemStack s) {
        return s.hasTagCompound() && s.getTagCompound()
            .hasKey("id");
    }

    /** Gefaess mit einem erwachsenen Haendler darin. */
    public static boolean holdsTrader(ItemStack s) {
        if (!isContainer(s) || !isFilled(s)) return false;
        NBTTagCompound tag = s.getTagCompound();
        Class<?> cls = (Class<?>) EntityList.stringToClassMapping.get(tag.getString("id"));
        return cls != null && IMerchant.class.isAssignableFrom(cls)
            && EntityLiving.class.isAssignableFrom(cls)
            && tag.getInteger("Age") >= 0;
    }

    /** Erwachsener Haendler, der gerade mit niemandem handelt. */
    public static boolean canCapture(Entity e) {
        return e instanceof IMerchant && e instanceof EntityLiving
            && e.isEntityAlive()
            && !((EntityLiving) e).isChild()
            && ((IMerchant) e).getCustomer() == null
            && EntityList.getEntityString(e) != null;
    }

    /** Ein leeres Gefaess derselben Art. */
    public static ItemStack emptied(ItemStack s) {
        return new ItemStack(s.getItem());
    }

    /** Server: nimmt den Haendler aus der Welt und liefert ein gefuelltes Gefaess derselben Art, sonst null. */
    public static ItemStack capture(ItemStack container, EntityLiving e) {
        NBTTagCompound tag = new NBTTagCompound();
        if (!canCapture(e) || !e.writeMountToNBT(tag)) return null;
        ItemStack filled = emptied(container);
        filled.setTagCompound(tag);
        // Das Lasso erkennt seinen Zustand auch an der Metadata: 2 = Dorfbewohner, 1 = anderes
        if (is(container, LASSO)) filled.setItemDamage(e instanceof EntityVillager ? 2 : 1);
        // Vial und Lasso geben beim Freilassen den Item-Namen an das Wesen weiter
        if (!is(container, NET) && e.hasCustomNameTag()) filled.setStackDisplayName(e.getCustomNameTag());
        e.setDead();
        return filled;
    }

    /** Server: erzeugt den gefangenen Haendler an dieser Stelle, ohne ihn schon in die Welt zu setzen. */
    public static EntityLiving create(ItemStack filled, World world, double x, double y, double z, float yaw) {
        if (!holdsTrader(filled)) return null;
        NBTTagCompound tag = (NBTTagCompound) filled.getTagCompound()
            .copy();
        Entity e;
        if (tag.hasKey("isStub")) { // Kreativ-Vials enthalten nur die Art
            e = EntityList.createEntityByName(tag.getString("id"), world);
            if (e instanceof EntityLiving) ((EntityLiving) e).onSpawnWithEgg((IEntityLivingData) null);
        } else {
            tag.setTag("Pos", doubles(x, y, z));
            tag.setTag("Motion", doubles(0, 0, 0));
            tag.setFloat("FallDistance", 0.0F);
            tag.setInteger("Dimension", world.provider.dimensionId);
            e = EntityList.createEntityFromNBT(tag, world);
        }
        if (!(e instanceof EntityLiving)) return null;
        EntityLiving living = (EntityLiving) e;
        living.setLocationAndAngles(x, y, z, yaw, 0.0F);
        living.rotationYawHead = yaw;
        living.renderYawOffset = yaw;
        if (!is(filled, NET) && filled.hasDisplayName()) living.setCustomNameTag(filled.getDisplayName());
        living.func_110163_bv(); // nicht despawnen
        return living;
    }

    private static NBTTagList doubles(double... values) {
        NBTTagList list = new NBTTagList();
        for (double v : values) list.appendTag(new NBTTagDouble(v));
        return list;
    }

    /** Beschreibung fuer den Tooltip, z. B. "Berta (Imker)". */
    public static String describe(ItemStack filled) {
        NBTTagCompound tag = filled.getTagCompound();
        String id = tag.getString("id"), custom = tag.getString("CustomName");
        if (!tag.hasKey("Profession")) {
            return custom.isEmpty() ? StatCollector.translateToLocal("entity." + id + ".name") : custom;
        }
        int profession = tag.getInteger("Profession");
        String key = "bettertrading.profession." + profession;
        String job = StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key)
            : StatCollector.translateToLocalFormatted("bettertrading.profession.other", profession);
        String name = custom.isEmpty()
            ? VillagerNames.forUuid(new UUID(tag.getLong("UUIDMost"), tag.getLong("UUIDLeast")))
            : custom;
        return name + " (" + job + ")";
    }
}
