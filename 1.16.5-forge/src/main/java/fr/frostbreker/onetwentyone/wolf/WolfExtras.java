package fr.frostbreker.onetwentyone.wolf;

import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.network.WolfSyncPacket;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.particles.ItemParticleData;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.DamageSource;
import net.minecraft.util.IItemProvider;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.fml.network.PacketDistributor;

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

    static WolfVariant variant(WolfEntity wolf) {
        WolfVariant variant = ((WolfExtras) wolf).onetwentyone$getVariant();
        return variant == null ? WolfVariant.PALE : variant;
    }

    static ItemStack armor(WolfEntity wolf) {
        return ((WolfExtras) wolf).onetwentyone$getArmor();
    }

    static boolean hasArmor(WolfEntity wolf) {
        return Later.is(armor(wolf), ModItems.WOLF_ARMOR.get());
    }

    static void setVariant(WolfEntity wolf, WolfVariant variant) {
        ((WolfExtras) wolf).onetwentyone$setVariant(variant);
        sync(wolf);
    }

    static void setArmor(WolfEntity wolf, ItemStack armor) {
        ((WolfExtras) wolf).onetwentyone$setArmor(armor);
        sync(wolf);
    }

    static WolfSyncPacket packet(WolfEntity wolf) {
        return new WolfSyncPacket(wolf.getId(), variant(wolf), armor(wolf));
    }

    /** Tells the clients that see the wolf about its coat and its armor. */
    static void sync(WolfEntity wolf) {
        if (!wolf.level.isClientSide) {
            ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> wolf), packet(wolf));
        }
    }

    static boolean absorbs(WolfEntity wolf, DamageSource source) {
        return hasArmor(wolf) && !(source == DamageSource.OUT_OF_WORLD || source == DamageSource.CRAMMING
                || source == DamageSource.DROWN || source == DamageSource.DRY_OUT || source.getMsgId().equals("freeze") || source == DamageSource.IN_WALL
                || source.getMsgId().equals("indirectMagic") || source == DamageSource.MAGIC
                || source == DamageSource.STARVE || source.getMsgId().equals("thorns") || source == DamageSource.WITHER);
    }

    /** 0 for a whole armor, up to 3 for one that is nearly broken. */
    static int cracks(ItemStack armor) {
        if (!armor.isDamageableItem()) {
            return 0;
        }
        float left = (float) (armor.getMaxDamage() - armor.getDamageValue()) / armor.getMaxDamage();
        return left < 0.32F ? 3 : left < 0.69F ? 2 : left < 0.95F ? 1 : 0;
    }

    static void sprinkle(WolfEntity wolf, IItemProvider item) {
        if (wolf.level instanceof ServerWorld level) {
            level.sendParticles(new ItemParticleData(ParticleTypes.ITEM, new ItemStack(item)), wolf.getX(), wolf.getY() + 1.0D, wolf.getZ(), 20, 0.2D, 0.1D, 0.2D, 0.1D);
        }
    }
}
