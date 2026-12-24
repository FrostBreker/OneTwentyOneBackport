package fr.frostbreker.onetwentyone.rule;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.mixin.BooleanRuleInvoker;
import fr.frostbreker.onetwentyone.mixin.DispenserBlockAccessor;
import fr.frostbreker.onetwentyone.mixin.IntegerRuleInvoker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameRules.BooleanValue;
import net.minecraft.world.level.GameRules.Category;
import net.minecraft.world.level.GameRules.IntegerValue;
import net.minecraft.world.level.GameRules.Key;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.phys.Vec3;

/** The game rules that came between 1.20.2 and 1.21.11. */
public final class WorldRules {
    public static final String FEATURE = "onetwentyone:game_rules";
    public static final Key<BooleanValue> PEARLS_VANISH_ON_DEATH = rule("enderPearlsVanishOnDeath", Category.PLAYER, BooleanRuleInvoker.create(true));
    public static final Key<IntegerValue> PORTAL_DELAY = rule("playersNetherPortalDefaultDelay", Category.PLAYER, IntegerRuleInvoker.create(80));
    public static final Key<IntegerValue> PORTAL_CREATIVE_DELAY = rule("playersNetherPortalCreativeDelay", Category.PLAYER, IntegerRuleInvoker.create(0));
    public static final Key<BooleanValue> PROJECTILES_BREAK_BLOCKS = rule("projectilesCanBreakBlocks", Category.DROPS, BooleanRuleInvoker.create(true));
    public static final Key<IntegerValue> FIRE_RADIUS = rule("fireSpreadRadiusAroundPlayer", Category.UPDATES, IntegerRuleInvoker.create(128));
    public static final Key<BooleanValue> TNT_EXPLODES = rule("tntExplodes", Category.MISC, BooleanRuleInvoker.create(true));
    public static final Key<BooleanValue> ALLOW_NETHER = rule("allowEnteringNetherUsingPortals", Category.MISC, BooleanRuleInvoker.create(true));
    public static final Key<BooleanValue> COMMAND_BLOCKS = rule("commandBlocksEnabled", Category.MISC, BooleanRuleInvoker.create(true));
    public static final Key<BooleanValue> PVP = rule("pvp", Category.PLAYER, BooleanRuleInvoker.create(true));
    public static final Key<BooleanValue> SPAWN_MONSTERS = rule("spawnMonsters", Category.SPAWNING, BooleanRuleInvoker.create(true));
    public static final Key<BooleanValue> SPAWNERS = rule("spawnerBlocksEnabled", Category.MISC, BooleanRuleInvoker.create(true));

    private WorldRules() {
    }

    private static <T extends GameRules.Value<T>> Key<T> rule(String name, Category category, GameRules.Type<T> type) {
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
    public static boolean allows(Level level, Key<BooleanValue> rule) {
        return level.isClientSide || !isEnabled() || level.getGameRules().getBoolean(rule);
    }

    public static int portalDelay(Level level, boolean creative) {
        return isEnabled() ? level.getGameRules().getInt(creative ? PORTAL_CREATIVE_DELAY : PORTAL_DELAY) : creative ? 1 : 80;
    }

    /** Fire far from every player stands still. */
    public static boolean canFireSpread(Level level, BlockPos pos) {
        int radius = isEnabled() ? level.getGameRules().getInt(FIRE_RADIUS) : -1;
        return radius == -1 || level.players().stream().anyMatch(player -> !player.isSpectator() && player.distanceToSqr(Vec3.atCenterOf(pos)) < (double) radius * radius);
    }

    public static void setup() {
        for (Item item : new Item[]{Items.TNT, Items.FLINT_AND_STEEL}) {
            DispenseItemBehavior usual = DispenserBlockAccessor.getRegistry().get(item);
            DispenserBlock.registerBehavior(item, (source, stack) -> {
                BlockPos front = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
                boolean isTnt = item == Items.TNT || item == Items.FLINT_AND_STEEL && source.getLevel().getBlockState(front).getBlock() instanceof TntBlock;
                if (isTnt && !allows(source.getLevel(), TNT_EXPLODES)) {
                    source.getLevel().levelEvent(LevelEvent.SOUND_DISPENSER_FAIL, source.getPos(), 0);
                    return stack;
                }
                return usual.dispense(source, stack);
            });
        }
    }
}
