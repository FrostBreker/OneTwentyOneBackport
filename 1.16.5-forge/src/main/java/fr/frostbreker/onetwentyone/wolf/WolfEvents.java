package fr.frostbreker.onetwentyone.wolf;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.entity.AgeableEntity;
import net.minecraft.entity.ILivingEntityData;
import net.minecraft.entity.item.ItemEntity;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IServerWorld;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.AnimalTameEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class WolfEvents {
    private WolfEvents() {
    }

    /** The first wolf of a pack takes the coat of its biome, and the others take the coat of the first. */
    public static ILivingEntityData joinPack(WolfEntity wolf, IServerWorld level, @Nullable ILivingEntityData data) {
        Pack pack = data instanceof Pack known ? known : new Pack(WolfVariant.forBiome(level, wolf.blockPosition()));
        ((WolfExtras) wolf).onetwentyone$setVariant(pack.variant);
        ((WolfExtras) wolf).onetwentyone$setVoice(WolfVoice.random(wolf.getRandom()));
        return pack;
    }

    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event) {
        if (!event.getWorld().isClientSide && event.getEntity() instanceof WolfEntity wolf && ((WolfExtras) wolf).onetwentyone$getVariant() == null) {
            WolfExtras.setVariant(wolf, WolfVariant.forBiome(event.getWorld(), wolf.blockPosition()));
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof WolfEntity wolf && event.getEntity() instanceof ServerPlayerEntity player) {
            ModNetwork.sendTo(player, WolfExtras.packet(wolf));
        }
    }

    @SubscribeEvent
    public static void onTame(AnimalTameEvent event) {
        if (event.getAnimal() instanceof WolfEntity wolf) {
            Progress.grant(event.getTamer(), "husbandry/whole_pack", WolfExtras.variant(wolf).id());
        }
    }

    /** The armor takes the whole blow, even the one that breaks it. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof WolfEntity wolf) || wolf.level.isClientSide || !WolfExtras.absorbs(wolf, event.getSource())) {
            return;
        }
        ItemStack armor = WolfExtras.armor(wolf).copy();
        int cracks = WolfExtras.cracks(armor);
        armor.hurtAndBreak(MathHelper.ceil(event.getAmount()), wolf, broken -> {
            broken.playSound(ModSounds.WOLF_ARMOR_BREAK.get(), 0.8F, 0.8F + broken.getRandom().nextFloat() * 0.4F);
            WolfExtras.sprinkle(wolf, ModItems.WOLF_ARMOR.get());
        });
        if (cracks != WolfExtras.cracks(armor)) {
            wolf.playSound(ModSounds.WOLF_ARMOR_CRACK.get(), 1.0F, 1.0F);
            WolfExtras.sprinkle(wolf, ModItems.ARMADILLO_SCUTE.get());
        }
        WolfExtras.setArmor(wolf, armor);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof WolfEntity wolf && !WolfExtras.armor(wolf).isEmpty()) {
            event.getDrops().add(new ItemEntity(wolf.level, wolf.getX(), wolf.getY(), wolf.getZ(), WolfExtras.armor(wolf).copy()));
            WolfExtras.setArmor(wolf, ItemStack.EMPTY);
        }
    }

    private static final class Pack extends AgeableEntity.AgeableData {
        private final WolfVariant variant;

        private Pack(WolfVariant variant) {
            super(false);
            this.variant = variant;
        }
    }
}
