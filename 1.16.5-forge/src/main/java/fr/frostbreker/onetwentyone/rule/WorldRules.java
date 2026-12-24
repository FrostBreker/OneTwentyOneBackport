package fr.frostbreker.onetwentyone.rule;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.mixin.BooleanRuleInvoker;
import fr.frostbreker.onetwentyone.mixin.DispenserBlockAccessor;
import fr.frostbreker.onetwentyone.mixin.IntegerRuleInvoker;
import net.minecraft.block.DispenserBlock;
import net.minecraft.block.TNTBlock;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.GameRules.BooleanValue;
import net.minecraft.world.GameRules.Category;
import net.minecraft.world.GameRules.IntegerValue;
import net.minecraft.world.GameRules.RuleKey;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;

/** The game rules that came between 1.20.2 and 1.21.11. */
public final class WorldRules {
    private static final int DISPENSER_FAILS = 1001;
    public static final String FEATURE = "onetwentyone:game_rules";
    public static final RuleKey<BooleanValue> PEARLS_VANISH_ON_DEATH = rule("enderPearlsVanishOnDeath", Category.PLAYER, BooleanRuleInvoker.create(true));
    public static final RuleKey<IntegerValue> PORTAL_DELAY = rule("playersNetherPortalDefaultDelay", Category.PLAYER, IntegerRuleInvoker.create(80));
    public static final RuleKey<IntegerValue> PORTAL_CREATIVE_DELAY = rule("playersNetherPortalCreativeDelay", Category.PLAYER, IntegerRuleInvoker.create(0));
    public static final RuleKey<BooleanValue> PROJECTILES_BREAK_BLOCKS = rule("projectilesCanBreakBlocks", Category.DROPS, BooleanRuleInvoker.create(true));
    public static final RuleKey<IntegerValue> FIRE_RADIUS = rule("fireSpreadRadiusAroundPlayer", Category.UPDATES, IntegerRuleInvoker.create(128));
    public static final RuleKey<BooleanValue> TNT_EXPLODES = rule("tntExplodes", Category.MISC, BooleanRuleInvoker.create(true));
    public static final RuleKey<BooleanValue> ALLOW_NETHER = rule("allowEnteringNetherUsingPortals", Category.MISC, BooleanRuleInvoker.create(true));
    public static final RuleKey<BooleanValue> COMMAND_BLOCKS = rule("commandBlocksEnabled", Category.MISC, BooleanRuleInvoker.create(true));
    public static final RuleKey<BooleanValue> PVP = rule("pvp", Category.PLAYER, BooleanRuleInvoker.create(true));
    public static final RuleKey<BooleanValue> SPAWN_MONSTERS = rule("spawnMonsters", Category.SPAWNING, BooleanRuleInvoker.create(true));
    public static final RuleKey<BooleanValue> SPAWNERS = rule("spawnerBlocksEnabled", Category.MISC, BooleanRuleInvoker.create(true));

    private WorldRules() {
    }

    private static <T extends GameRules.RuleValue<T>> RuleKey<T> rule(String name, Category category, GameRules.RuleType<T> type) {
        return GameRules.register(name, category, type);
    }

    /** Loads the class: the rules must exist before a world does. */
    public static void register() {
        BackportCapabilities.registerFeature(FEATURE);
    }

    private static boolean isEnabled() {
        return BackportCapabilities.isFeatureEnabled(FEATURE);
    }

    /** Whether nothing speaks against it: only a rule that was switched off does. */
    public static boolean allows(World level, RuleKey<BooleanValue> rule) {
        return level.isClientSide || !isEnabled() || level.getGameRules().getBoolean(rule);
    }

    public static int portalDelay(World level, boolean creative) {
        return isEnabled() ? level.getGameRules().getInt(creative ? PORTAL_CREATIVE_DELAY : PORTAL_DELAY) : creative ? 1 : 80;
    }

    /** Fire far from every player stands still. */
    public static boolean canFireSpread(World level, BlockPos pos) {
        int radius = isEnabled() ? level.getGameRules().getInt(FIRE_RADIUS) : -1;
        return radius == -1 || level.players().stream().anyMatch(player -> !player.isSpectator() && player.distanceToSqr(Vector3d.atCenterOf(pos)) < (double) radius * radius);
    }

    public static void setup() {
        for (Item item : new Item[]{Items.TNT, Items.FLINT_AND_STEEL}) {
            IDispenseItemBehavior usual = DispenserBlockAccessor.getRegistry().get(item);
            DispenserBlock.registerBehavior(item, (source, stack) -> {
                BlockPos front = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
                boolean isTnt = item == Items.TNT || item == Items.FLINT_AND_STEEL && source.getLevel().getBlockState(front).getBlock() instanceof TNTBlock;
                if (isTnt && !allows(source.getLevel(), TNT_EXPLODES)) {
                    source.getLevel().levelEvent(DISPENSER_FAILS, source.getPos(), 0);
                    return stack;
                }
                return usual.dispense(source, stack);
            });
        }
    }
}
