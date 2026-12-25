package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.network.BoatLeashPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.block.BlockFence;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.EnumActionResult;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.PlaySoundAtEntityEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * Puts the leashes of 1.21.6 in the place of the old ones. The game still knows who holds a mob, but during the tick of the
 * mob it believes that nobody does, so that its own pull and its own limit of ten blocks stay out.
 */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class LeashEvents {
    /** How long a loaded entity waits for its holder. */
    private static final int LOAD_TICKS = 100;
    private static final List<EntityLiving> HIDDEN = new ArrayList<>();

    private LeashEvents() {
    }

    @SubscribeEvent
    public static void onInteract(PlayerInteractEvent.EntityInteract event) {
        EnumActionResult result = Leashes.interact(event.getTarget(), event.getEntityPlayer(), event.getHand());
        if (result != EnumActionResult.PASS) {
            event.setCancellationResult(result);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onFence(PlayerInteractEvent.RightClickBlock event) {
        if (event.getWorld().getBlockState(event.getPos()).getBlock() instanceof BlockFence && !Leashes.tiedTo(event.getEntityPlayer()).isEmpty()) {
            EnumActionResult result = event.getWorld().isRemote ? EnumActionResult.SUCCESS : Leashes.tieToFence(event.getEntityPlayer(), event.getWorld(), event.getPos());
            if (result != EnumActionResult.PASS) {
                event.setCancellationResult(result);
                event.setCanceled(true);
            } else {
                event.setUseBlock(Event.Result.DENY);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side == Side.SERVER && event.phase == TickEvent.Phase.START) {
            Leashes.rememberStep(event.player);
        }
    }

    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof EntityBoat boat && event.getEntityPlayer() instanceof EntityPlayerMP player) {
            Entity holder = Extras.of(boat).getBoatHolder();
            if (holder != null) {
                ModNetwork.sendTo(player, new BoatLeashPacket(boat.getEntityId(), holder.getEntityId()));
            }
        }
    }

    /** Knots sound like the leash of 1.21.6. */
    @SubscribeEvent
    public static void onSound(PlaySoundAtEntityEvent event) {
        if (event.getSound() == SoundEvents.ENTITY_LEASHKNOT_PLACE) {
            event.setSound(ModSounds.LEAD_TIED.get());
        } else if (event.getSound() == SoundEvents.ENTITY_LEASHKNOT_BREAK) {
            event.setSound(ModSounds.LEAD_UNTIED.get());
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onMobTick(LivingEvent.LivingUpdateEvent event) {
        if (!(event.getEntity() instanceof EntityLiving mob) || mob.world.isRemote || !mob.getLeashed()) {
            return;
        }
        Extras extras = Extras.of(mob);
        if (mob.getLeashHolder() == null && extras.savedHolder != null) {
            findSaved(mob, extras);
            hide(mob);
        } else if (mob.getLeashHolder() != null) {
            if (!mob.isEntityAlive() || mob.getLeashHolder().isDead) {
                Tied.of(mob).untie(true);
            } else {
                if (mob instanceof EntityLlama llama && llama.inCaravan()) {
                    llama.leaveCaravan();
                }
                Leashes.tick(mob);
                if (mob.getLeashed()) {
                    hide(mob);
                }
            }
        }
    }

    private static void hide(EntityLiving mob) {
        TiedMob.setLeashed(mob, false);
        HIDDEN.add(mob);
    }

    /** The holder of a saved leash can come later than what it holds. */
    private static void findSaved(Entity entity, Extras extras) {
        Entity holder = BoatLeash.find((WorldServer) entity.world, extras.savedHolder);
        if (holder != null) {
            Tied.of(entity).tieTo(holder);
        } else if (entity.ticksExisted > LOAD_TICKS) {
            extras.savedHolder = null;
            entity.dropItem(Items.LEAD, 1);
            if (entity instanceof EntityLiving mob) {
                mob.clearLeashed(true, false);
            }
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.world.isRemote) {
            return;
        }
        for (EntityLiving mob : HIDDEN) {
            if (mob.getLeashHolder() != null || Extras.of(mob).savedHolder != null) {
                TiedMob.setLeashed(mob, true);
            }
        }
        HIDDEN.clear();
        for (Entity entity : new ArrayList<>(event.world.loadedEntityList)) {
            if (entity instanceof EntityBoat boat) {
                tickBoat(boat, Extras.of(boat));
            } else if (entity instanceof EntityLeashKnot && entity.ticksExisted % LOAD_TICKS == LOAD_TICKS - 1) {
                Leashes.released(entity);
            }
        }
    }

    private static void tickBoat(EntityBoat boat, Extras extras) {
        Entity holder = extras.getBoatHolder();
        if (holder != null && (holder.isDead || boat.isDead)) {
            Tied.of(boat).untie(true);
        } else if (holder != null) {
            Leashes.tick(boat);
        } else if (extras.savedHolder != null) {
            findSaved(boat, extras);
        }
    }

    /** A boat that breaks lets its leash fall. */
    @SubscribeEvent
    public static void onUnload(WorldEvent.Unload event) {
        HIDDEN.clear();
    }
}
