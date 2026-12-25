package fr.frostbreker.onetwentyone.wolf;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.network.WolfSyncPacket;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.WorldServer;

/** What a wolf of 1.21 has more than the older one: a coat, a voice and an armor. See {@link Extras}. */
public final class WolfExtras {
    private WolfExtras() {
    }

    public static WolfVariant variant(EntityWolf wolf) {
        WolfVariant variant = Extras.of(wolf).coat;
        return variant == null ? WolfVariant.PALE : variant;
    }

    public static ItemStack armor(EntityWolf wolf) {
        return Extras.of(wolf).wolfArmor;
    }

    public static boolean hasArmor(EntityWolf wolf) {
        return Later.is(armor(wolf), ModItems.WOLF_ARMOR.get());
    }

    public static void setVariant(EntityWolf wolf, WolfVariant variant) {
        Extras.of(wolf).coat = variant;
        sync(wolf);
    }

    public static void setArmor(EntityWolf wolf, ItemStack armor) {
        Extras.of(wolf).wolfArmor = armor;
        sync(wolf);
    }

    public static WolfSyncPacket packet(EntityWolf wolf) {
        return new WolfSyncPacket(wolf.getEntityId(), variant(wolf), armor(wolf));
    }

    /** Tells the clients that see the wolf about its coat and its armor. */
    public static void sync(EntityWolf wolf) {
        if (!wolf.world.isRemote) {
            ModNetwork.sendToTracking(wolf, packet(wolf));
        }
    }

    public static boolean absorbs(EntityWolf wolf, DamageSource source) {
        return hasArmor(wolf) && !(source == DamageSource.OUT_OF_WORLD || source == DamageSource.CRAMMING
                || source == DamageSource.DROWN || source.getDamageType().equals("dryout") || source.getDamageType().equals("freeze") || source == DamageSource.IN_WALL
                || source.getDamageType().equals("indirectMagic") || source == DamageSource.MAGIC
                || source == DamageSource.STARVE || source.getDamageType().equals("thorns") || source == DamageSource.WITHER);
    }

    /** 0 for a whole armor, up to 3 for one that is nearly broken. */
    public static int cracks(ItemStack armor) {
        if (!armor.isItemStackDamageable()) {
            return 0;
        }
        float left = (float) (armor.getMaxDamage() - armor.getItemDamage()) / armor.getMaxDamage();
        return left < 0.32F ? 3 : left < 0.69F ? 2 : left < 0.95F ? 1 : 0;
    }

    public static void sprinkle(EntityWolf wolf, Item item) {
        if (wolf.world instanceof WorldServer level) {
            C.sendParticles(level, ParticleTypes.item(new ItemStack(item)), wolf.posX, wolf.posY + 1.0D, wolf.posZ, 20, 0.2D, 0.1D, 0.2D, 0.1D);
        }
    }
}
