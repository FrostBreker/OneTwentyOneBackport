package fr.frostbreker.onetwentyone.rule;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockTNT;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.CommandBlockBaseLogic;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.DimensionType;
import net.minecraft.world.Explosion;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.ExplosionEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.WeakHashMap;

/** What the new game rules keep from happening. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class RuleEvents {
    private static final int FIRE_WAITS = 30;
    private static final int PORTAL_COOLS = 4;
    /** How long the players are in their portals. */
    private static final Map<EntityPlayer, Integer> IN_PORTAL = new WeakHashMap<>();
    /** TNT that was about to be lit: the game takes the block away after it asked for the lit one. */
    private static final Map<World, Set<BlockPos>> SAVED_TNT = new WeakHashMap<>();
    private static final Set<World> QUIET_WORLDS = Collections.newSetFromMap(new WeakHashMap<>());

    private RuleEvents() {
    }

    // ---- TNT ----

    @SubscribeEvent
    public static void onLight(PlayerInteractEvent.RightClickBlock event) {
        World level = event.getWorld();
        ItemStack stack = event.getItemStack();
        if (!level.isRemote && level.getBlockState(event.getPos()).getBlock() instanceof BlockTNT && !WorldRules.allows(level, WorldRules.TNT_EXPLODES)
                && (Later.is(stack, Items.FLINT_AND_STEEL) || Later.is(stack, Items.FIRE_CHARGE))) {
            event.getEntityPlayer().sendStatusMessage(new TextComponentTranslation("block.onetwentyone.tnt.disabled"), true);
            event.setCanceled(true);
            event.setCancellationResult(EnumActionResult.PASS);
        }
    }

    @SubscribeEvent
    public static void onPrimed(EntityJoinWorldEvent event) {
        if (event.getEntity() instanceof EntityTNTPrimed tnt && !event.getWorld().isRemote && tnt.ticksExisted == 0
                && !WorldRules.allows(event.getWorld(), WorldRules.TNT_EXPLODES)) {
            BlockPos pos = new BlockPos(tnt.posX, tnt.posY, tnt.posZ);
            if (event.getWorld().getBlockState(pos).getBlock() instanceof BlockTNT) {
                SAVED_TNT.computeIfAbsent(event.getWorld(), level -> new LinkedHashSet<>()).add(pos);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Start event) {
        Entity exploder = ObfuscationReflectionHelper.getPrivateValue(Explosion.class, event.getExplosion(), "field_77283_e");
        if ((exploder instanceof EntityTNTPrimed || exploder instanceof EntityMinecartTNT) && !WorldRules.allows(event.getWorld(), WorldRules.TNT_EXPLODES)) {
            event.setCanceled(true);
        }
    }

    private static void restoreTnt(World level) {
        Set<BlockPos> places = SAVED_TNT.remove(level);
        if (places != null) {
            boolean restoring = level.captureBlockSnapshots;
            // Without this the block would light itself again beside a signal.
            level.captureBlockSnapshots = true;
            places.stream().filter(level::isAirBlock).forEach(pos -> level.setBlockState(pos, Blocks.TNT.getDefaultState(), 2));
            level.capturedBlockSnapshots.clear();
            level.captureBlockSnapshots = restoring;
            places.forEach(pos -> level.notifyBlockUpdate(pos, Blocks.AIR.getDefaultState(), level.getBlockState(pos), 2));
        }
    }

    // ---- the Nether ----

    private static boolean isInPortal(Entity entity) {
        return ObfuscationReflectionHelper.<Boolean, Entity>getPrivateValue(Entity.class, entity, "field_71087_bX");
    }

    @SubscribeEvent
    public static void onTravel(EntityTravelToDimensionEvent event) {
        Entity entity = event.getEntity();
        if (event.getDimension() == DimensionType.NETHER.getId() && !WorldRules.allows(entity.world, WorldRules.ALLOW_NETHER) && isInPortal(entity)) {
            event.setCanceled(true);
        }
    }

    /** The game counts to 80, or to 1 in creative mode. Its counter is kept from the end until the time of the rule is over. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        EntityPlayer player = event.player;
        if (event.phase != TickEvent.Phase.START || player.world.isRemote) {
            return;
        }
        int waited = IN_PORTAL.getOrDefault(player, 0);
        if (!isInPortal(player)) {
            if (waited > 0) {
                IN_PORTAL.put(player, Math.max(0, waited - PORTAL_COOLS));
            }
            return;
        }
        IN_PORTAL.put(player, waited + 1);
        boolean isReady = waited >= WorldRules.portalDelay(player.world, player.capabilities.disableDamage);
        ObfuscationReflectionHelper.setPrivateValue(Entity.class, player, isReady ? player.getMaxInPortalTime() : -1, "field_82153_h");
    }

    // ---- command blocks, players, monsters ----

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onCommand(CommandEvent event) {
        if (event.getSender() instanceof CommandBlockBaseLogic && !WorldRules.allows(event.getSender().getEntityWorld(), WorldRules.COMMAND_BLOCKS)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        Entity attacker = event.getSource().getTrueSource();
        if (event.getEntity() instanceof EntityPlayer && attacker instanceof EntityPlayer && attacker != event.getEntity()
                && !WorldRules.allows(attacker.world, WorldRules.PVP)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onSpawner(LivingSpawnEvent.CheckSpawn event) {
        if (event.getSpawner() != null && !WorldRules.allows(event.getWorld(), WorldRules.SPAWNERS)) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onWorldTick(TickEvent.WorldTickEvent event) {
        if (!(event.world instanceof WorldServer level)) {
            return;
        }
        if (event.phase == TickEvent.Phase.START) {
            holdFire(level);
            if (!WorldRules.allows(level, WorldRules.SPAWN_MONSTERS) && ObfuscationReflectionHelper.<Boolean, World>getPrivateValue(World.class, level, "field_72985_G")) {
                QUIET_WORLDS.add(level);
                ObfuscationReflectionHelper.setPrivateValue(World.class, level, false, "field_72985_G");
            }
            return;
        }
        if (QUIET_WORLDS.remove(level)) {
            ObfuscationReflectionHelper.setPrivateValue(World.class, level, true, "field_72985_G");
        }
        restoreTnt(level);
    }

    // ---- fire ----

    /** Fire spreads only when its turn comes: the turns of the fire that is too far away are put off. */
    private static void holdFire(WorldServer level) {
        TreeSet<NextTickListEntry> turns = ObfuscationReflectionHelper.getPrivateValue(WorldServer.class, level, "field_73065_O");
        List<NextTickListEntry> late = null;
        for (NextTickListEntry turn : turns) {
            if (turn.scheduledTime > level.getTotalWorldTime() + 1L) {
                break;
            }
            if (turn.getBlock() == Blocks.FIRE && !WorldRules.canFireSpread(level, turn.position)) {
                late = late == null ? new ArrayList<>() : late;
                late.add(turn);
            }
        }
        if (late != null) {
            Set<NextTickListEntry> known = ObfuscationReflectionHelper.getPrivateValue(WorldServer.class, level, "field_73064_N");
            for (NextTickListEntry turn : late) {
                turns.remove(turn);
                known.remove(turn);
                level.scheduleUpdate(turn.position, turn.getBlock(), FIRE_WAITS + level.rand.nextInt(10));
            }
        }
    }
}
