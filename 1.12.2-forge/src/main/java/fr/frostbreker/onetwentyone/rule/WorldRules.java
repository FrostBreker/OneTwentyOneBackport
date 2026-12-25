package fr.frostbreker.onetwentyone.rule;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.locator.LocatorBar;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockTNT;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** The game rules that came between 1.20.2 and 1.21.11. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class WorldRules {
    private static final int DISPENSER_FAILS = 1001;
    public static final String FEATURE = "onetwentyone:game_rules";
    public static final String PEARLS_VANISH_ON_DEATH = "enderPearlsVanishOnDeath";
    public static final String PORTAL_DELAY = "playersNetherPortalDefaultDelay";
    public static final String PORTAL_CREATIVE_DELAY = "playersNetherPortalCreativeDelay";
    public static final String FIRE_RADIUS = "fireSpreadRadiusAroundPlayer";
    public static final String TNT_EXPLODES = "tntExplodes";
    public static final String ALLOW_NETHER = "allowEnteringNetherUsingPortals";
    public static final String COMMAND_BLOCKS = "commandBlocksEnabled";
    public static final String PVP = "pvp";
    public static final String SPAWN_MONSTERS = "spawnMonsters";
    public static final String SPAWNERS = "spawnerBlocksEnabled";

    private WorldRules() {
    }

    public static void register() {
        BackportCapabilities.registerFeature(FEATURE);
    }

    /** A world keeps the values that it was saved with, and it gets the usual ones for the rules that it does not know. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onLoad(WorldEvent.Load event) {
        if (event.getWorld().isRemote) {
            return;
        }
        GameRules rules = event.getWorld().getGameRules();
        for (String rule : new String[]{PEARLS_VANISH_ON_DEATH, TNT_EXPLODES, ALLOW_NETHER, COMMAND_BLOCKS, PVP, SPAWN_MONSTERS, SPAWNERS, LocatorBar.RULE}) {
            add(rules, rule, "true", GameRules.ValueType.BOOLEAN_VALUE);
        }
        add(rules, PORTAL_DELAY, "80", GameRules.ValueType.NUMERICAL_VALUE);
        add(rules, PORTAL_CREATIVE_DELAY, "0", GameRules.ValueType.NUMERICAL_VALUE);
        add(rules, FIRE_RADIUS, "128", GameRules.ValueType.NUMERICAL_VALUE);
    }

    private static void add(GameRules rules, String name, String usual, GameRules.ValueType type) {
        rules.addGameRule(name, rules.hasRule(name) ? rules.getString(name) : usual, type);
    }

    private static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    /** Whether nothing speaks against it: only a rule that was switched off does. */
    public static boolean allows(World level, String rule) {
        return level.isRemote || !isEnabled() || !level.getGameRules().hasRule(rule) || level.getGameRules().getBoolean(rule);
    }

    /** The ticks that a player waits in a portal to the Nether. */
    public static int portalDelay(World level, boolean creative) {
        return isEnabled() ? level.getGameRules().getInt(creative ? PORTAL_CREATIVE_DELAY : PORTAL_DELAY) : creative ? 1 : 80;
    }

    /** Fire far from every player stands still. */
    static boolean canFireSpread(World level, BlockPos pos) {
        int radius = isEnabled() ? level.getGameRules().getInt(FIRE_RADIUS) : -1;
        return radius == -1 || C.players(level).stream().anyMatch(player -> !player.isSpectator() && C.distanceToSqr(player, C.atCenterOf(pos)) < (double) radius * radius);
    }

    public static void setup() {
        if (isEnabled()) {
            // The game also gives random turns to fire, which nothing can put off. Later versions do not.
            ObfuscationReflectionHelper.setPrivateValue(Block.class, Blocks.FIRE, false, "field_149789_z");
        }
        for (Item item : new Item[]{Item.getItemFromBlock(Blocks.TNT), Items.FLINT_AND_STEEL}) {
            IBehaviorDispenseItem usual = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(item);
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(item, (IBehaviorDispenseItem) (source, stack) -> {
                BlockPos front = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
                boolean isTnt = item != Items.FLINT_AND_STEEL || source.getWorld().getBlockState(front).getBlock() instanceof BlockTNT;
                if (isTnt && !allows(source.getWorld(), TNT_EXPLODES)) {
                    source.getWorld().playEvent(DISPENSER_FAILS, source.getBlockPos(), 0);
                    return stack;
                }
                return usual.dispense(source, stack);
            });
        }
    }
}
