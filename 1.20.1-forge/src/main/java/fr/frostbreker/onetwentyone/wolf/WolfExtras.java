package fr.frostbreker.onetwentyone.wolf;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.network.WolfSyncPacket;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.network.PacketDistributor;

import javax.annotation.Nullable;

/** What a wolf of 1.21 has more than the older one: a coat and an armor. Every wolf has this interface through a mixin. */
public interface WolfExtras {
    /** The coat, or null as long as nobody chose one. */
    @Nullable
    WolfVariant onetwentyone$getVariant();

    void onetwentyone$setVariant(WolfVariant variant);

    WolfVoice onetwentyone$getVoice();

    void onetwentyone$setVoice(WolfVoice voice);

    ItemStack onetwentyone$getArmor();

    void onetwentyone$setArmor(ItemStack armor);

    static WolfVariant variant(Wolf wolf) {
        WolfVariant variant = ((WolfExtras) wolf).onetwentyone$getVariant();
        return variant == null ? WolfVariant.PALE : variant;
    }

    static ItemStack armor(Wolf wolf) {
        return ((WolfExtras) wolf).onetwentyone$getArmor();
    }

    static boolean hasArmor(Wolf wolf) {
        return armor(wolf).is(ModItems.WOLF_ARMOR.get());
    }

    static void setVariant(Wolf wolf, WolfVariant variant) {
        ((WolfExtras) wolf).onetwentyone$setVariant(variant);
        sync(wolf);
    }

    static void setArmor(Wolf wolf, ItemStack armor) {
        ((WolfExtras) wolf).onetwentyone$setArmor(armor);
        sync(wolf);
    }

    static WolfSyncPacket packet(Wolf wolf) {
        return new WolfSyncPacket(wolf.getId(), variant(wolf), armor(wolf));
    }

    /** Tells the clients that see the wolf about its coat and its armor. */
    static void sync(Wolf wolf) {
        if (!wolf.level().isClientSide) {
            ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> wolf), packet(wolf));
        }
    }

    static boolean absorbs(Wolf wolf, DamageSource source) {
        return hasArmor(wolf) && !(source.is(DamageTypes.FELL_OUT_OF_WORLD) || source.is(DamageTypes.GENERIC_KILL) || source.is(DamageTypes.CRAMMING)
                || source.is(DamageTypes.DROWN) || source.is(DamageTypes.DRY_OUT) || source.is(DamageTypes.FREEZE) || source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypes.INDIRECT_MAGIC) || source.is(DamageTypes.MAGIC) || source.is(DamageTypes.OUTSIDE_BORDER)
                || source.is(DamageTypes.STARVE) || source.is(DamageTypes.THORNS) || source.is(DamageTypes.WITHER));
    }

    /** 0 for a whole armor, up to 3 for one that is nearly broken. */
    static int cracks(ItemStack armor) {
        if (!armor.isDamageableItem()) {
            return 0;
        }
        float left = (float) (armor.getMaxDamage() - armor.getDamageValue()) / armor.getMaxDamage();
        return left < 0.32F ? 3 : left < 0.69F ? 2 : left < 0.95F ? 1 : 0;
    }

    static void sprinkle(Wolf wolf, ItemLike item) {
        if (wolf.level() instanceof ServerLevel level) {
            level.sendParticles(new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(item)), wolf.getX(), wolf.getY() + 1.0D, wolf.getZ(), 20, 0.2D, 0.1D, 0.2D, 0.1D);
        }
    }
}
