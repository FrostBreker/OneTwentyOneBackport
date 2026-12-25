package fr.frostbreker.onetwentyone.rule;

import java.util.List;
import java.util.ArrayList;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.world.WorldServer;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import javax.annotation.Nullable;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Since 1.21.2 a pearl keeps the chunks on its way loaded, and it may outlive its thrower. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class PearlEvents {
    private static final String OWNER = "onetwentyone_owner";
    /** The chunk where each flying pearl was a tick ago. */
    private static final Map<EntityEnderPearl, ChunkPos> FLYING = new WeakHashMap<>();

    private static final Set<EntityPlayerMP> TELEPORTED = new HashSet<>();

    private PearlEvents() {
    }

    /** The event comes before the way, and only those near the sound hear it: it waits for the end of the tick. */
    @SubscribeEvent
    public static void onTeleport(EnderTeleportEvent event) {
        if (event.getEntity() instanceof EntityPlayerMP player) {
            TELEPORTED.add(player);
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !TELEPORTED.isEmpty()) {
            for (EntityPlayerMP player : TELEPORTED) {
                player.world.playSound(null, player.posX, player.posY, player.posZ, ModSounds.PLAYER_TELEPORT.get(), SoundCategory.PLAYERS, 1.0F, 1.0F);
            }
            TELEPORTED.clear();
        }
    }

    private static void setOwner(EntityEnderPearl pearl, @Nullable EntityPlayer owner) {
        ObfuscationReflectionHelper.setPrivateValue(EntityThrowable.class, pearl, owner, "field_70192_c");
        ObfuscationReflectionHelper.setPrivateValue(EntityThrowable.class, pearl, owner == null ? "" : owner.getName(), "field_85053_h");
    }

    /** A pearl whose thrower is dead takes itself away, so that it does not know the thrower until the next life. */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof EntityPlayerMP player && !WorldRules.allows(player.world, WorldRules.PEARLS_VANISH_ON_DEATH)) {
            for (EntityEnderPearl pearl : player.world.getEntities(EntityEnderPearl.class, pearl -> pearl.getThrower() == player)) {
                pearl.getEntityData().setUniqueId(OWNER, player.getUniqueID());
                setOwner(pearl, null);
            }
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (event.phase != TickEvent.Phase.START || !(event.world instanceof WorldServer level)) {
            return;
        }
        // First everything that no pearl needs any more, then what they need: neighbours share chunks.
        List<ChunkPos> left = new ArrayList<>();
        List<ChunkPos> needed = new ArrayList<>();
        for (EntityEnderPearl pearl : level.getEntities(EntityEnderPearl.class, Entity::isEntityAlive)) {
            EntityPlayer owner = pearl.getEntityData().hasUniqueId(OWNER) ? level.getPlayerEntityByUUID(pearl.getEntityData().getUniqueId(OWNER)) : null;
            if (owner != null && owner.isEntityAlive()) {
                pearl.getEntityData().removeTag(OWNER + "Most");
                pearl.getEntityData().removeTag(OWNER + "Least");
                setOwner(pearl, owner);
            }
            if (pearl.getThrower() instanceof EntityPlayerMP || pearl.getEntityData().hasUniqueId(OWNER)) {
                ChunkPos here = new ChunkPos(pearl.getPosition());
                ChunkPos before = FLYING.put(pearl, here);
                needed.add(here);
                if (before != null && !before.equals(here)) {
                    left.add(before);
                }
            }
        }
        FLYING.entrySet().removeIf(entry -> {
            boolean isOver = entry.getKey().world == level && !entry.getKey().isEntityAlive();
            if (isOver) {
                left.add(entry.getValue());
            }
            return isOver;
        });
        left.forEach(chunk -> release(level, chunk));
        needed.forEach(chunk -> around(chunk, level::getChunk));
    }

    private interface Visit {
        void at(int x, int z);
    }

    private static void around(ChunkPos middle, Visit visit) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                visit.at(middle.x + x, middle.z + z);
            }
        }
    }

    /** Lets the game forget the chunks that nobody else needs. */
    private static void release(WorldServer level, ChunkPos middle) {
        around(middle, (x, z) -> {
            Chunk chunk = level.getChunkProvider().getLoadedChunk(x, z);
            if (chunk != null && !level.getPlayerChunkMap().contains(x, z)) {
                level.getChunkProvider().queueUnload(chunk);
            }
        });
    }

    /** The game wants more chunks around an entity than the pearl keeps. */
    @SubscribeEvent
    public static void onCanUpdate(EntityEvent.CanUpdate event) {
        if (event.getEntity() instanceof EntityEnderPearl pearl && FLYING.containsKey(pearl)) {
            event.setCanUpdate(true);
        }
    }
}
