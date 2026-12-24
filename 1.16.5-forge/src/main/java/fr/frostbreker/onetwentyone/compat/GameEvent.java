package fr.frostbreker.onetwentyone.compat;

import fr.frostbreker.frostbackport.gameevent.GameEventDispatcher;
import fr.frostbreker.frostbackport.gameevent.WildGameEvent;
import fr.frostbreker.frostbackport.gameevent.WildGameEvents;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import javax.annotation.Nullable;

/** What sculk sensors hear. The library carries these events, since this version of the game has none. */
public final class GameEvent {
    public static final WildGameEvent BLOCK_ATTACH = WildGameEvents.BLOCK_ATTACH;
    public static final WildGameEvent BLOCK_CHANGE = WildGameEvents.BLOCK_CHANGE;
    public static final WildGameEvent BLOCK_CLOSE = WildGameEvents.BLOCK_CLOSE;
    public static final WildGameEvent BLOCK_OPEN = WildGameEvents.BLOCK_OPEN;
    public static final WildGameEvent BLOCK_PLACE = WildGameEvents.BLOCK_PLACE;
    public static final WildGameEvent BLOCK_SWITCH = WildGameEvents.BLOCK_ACTIVATE;
    public static final WildGameEvent BLOCK_UNSWITCH = WildGameEvents.BLOCK_DEACTIVATE;
    public static final WildGameEvent CONTAINER_CLOSE = WildGameEvents.CONTAINER_CLOSE;
    public static final WildGameEvent CONTAINER_OPEN = WildGameEvents.CONTAINER_OPEN;
    public static final WildGameEvent EAT = WildGameEvents.EAT;
    public static final WildGameEvent ENTITY_PLACE = WildGameEvents.ENTITY_PLACE;
    public static final WildGameEvent EQUIP = WildGameEvents.EQUIP;
    public static final WildGameEvent EXPLODE = WildGameEvents.EXPLODE;
    public static final WildGameEvent MOB_INTERACT = WildGameEvents.ENTITY_INTERACT;
    public static final WildGameEvent RAVAGER_ROAR = WildGameEvents.ENTITY_ROAR;
    public static final WildGameEvent SHEAR = WildGameEvents.SHEAR;

    private GameEvent() {
    }

    public static void post(World level, @Nullable Entity source, WildGameEvent event, BlockPos pos) {
        if (level instanceof ServerWorld server) {
            GameEventDispatcher.post(server, event, pos, source, null);
        }
    }

    public static void post(World level, WildGameEvent event, BlockPos pos) {
        post(level, null, event, pos);
    }

    public static void post(Entity at, WildGameEvent event, @Nullable Entity source) {
        post(at.level, source, event, at.blockPosition());
    }

    public static void post(Entity at, WildGameEvent event) {
        post(at, event, at);
    }
}
