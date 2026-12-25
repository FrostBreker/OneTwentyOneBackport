package fr.frostbreker.onetwentyone.water;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.util.SpawnEggs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.lang.reflect.Method;

/** The young squids of 1.21.2. The game has no dolphins and no salmon that swim yet. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class WaterLife {
    public static final String FEATURE = "onetwentyone:young_water_animals";
    public static final String YOUNG = "young_water_animal";
    private static final int YOUNGEST = -24000;
    private static final float CHANCE = 0.05F;
    private static final float SCALE = 0.5F;
    private static final Method SET_SIZE = ObfuscationReflectionHelper.findMethod(Entity.class, "func_70105_a", void.class, float.class, float.class);

    private WaterLife() {
    }

    public static void register() {
        BackportCapabilities.registerFeature(FEATURE);
    }

    public static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    public static boolean isYoung(Entity entity) {
        return entity instanceof EntitySquid && Extras.of(entity).waterAge < 0;
    }

    public static float scale(Entity entity) {
        return isYoung(entity) ? SCALE : 1.0F;
    }

    /** Squids keep their size, so the size of the grown ones is known. */
    private static void resize(Entity squid) {
        try {
            SET_SIZE.invoke(squid, 0.8F * scale(squid), 0.8F * scale(squid));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void setAge(EntitySquid squid, int age) {
        boolean before = isYoung(squid);
        Extras.of(squid).waterAge = Math.min(0, age);
        if (isYoung(squid) != before) {
            resize(squid);
            if (!squid.world.isRemote) {
                ModNetwork.sendValue(squid, YOUNG, age < 0 ? 1 : 0);
            }
        }
    }

    public static void makeYoung(EntitySquid squid) {
        setAge(squid, YOUNGEST);
    }

    @SubscribeEvent
    public static void onSpawn(LivingSpawnEvent.SpecialSpawn event) {
        if (event.getEntity() instanceof EntitySquid squid && isEnabled() && squid.getRNG().nextFloat() < CHANCE) {
            makeYoung(squid);
        }
    }

    /** The age came with the saved data, the size did not. */
    @SubscribeEvent
    public static void onJoin(EntityJoinWorldEvent event) {
        if (isYoung(event.getEntity())) {
            resize(event.getEntity());
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (isYoung(event.getTarget()) && event.getEntityPlayer() instanceof EntityPlayerMP player) {
            ModNetwork.sendValue(event.getTarget(), YOUNG, 1, player);
        }
    }

    @SubscribeEvent
    public static void onUpdate(LivingEvent.LivingUpdateEvent event) {
        if (!event.getEntity().world.isRemote && isYoung(event.getEntity()) && event.getEntityLiving().isEntityAlive()) {
            setAge((EntitySquid) event.getEntity(), Extras.of(event.getEntity()).waterAge + 1);
        }
    }

    /** The egg of a squid on a squid gives a young one. */
    @SubscribeEvent
    public static void onEgg(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof EntitySquid parent) || !new ResourceLocation("squid").equals(SpawnEggs.mobOf(event.getItemStack())) || !isEnabled()) {
            return;
        }
        if (!event.getWorld().isRemote) {
            EntitySquid young = new EntitySquid(event.getWorld());
            young.setLocationAndAngles(parent.posX, parent.posY, parent.posZ, 0.0F, 0.0F);
            Extras.of(young).waterAge = YOUNGEST;
            if (event.getItemStack().hasDisplayName()) {
                young.setCustomNameTag(event.getItemStack().getDisplayName());
            }
            event.getWorld().spawnEntity(young);
            C.consume(event.getItemStack(), event.getEntityPlayer());
        }
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
    }
}
