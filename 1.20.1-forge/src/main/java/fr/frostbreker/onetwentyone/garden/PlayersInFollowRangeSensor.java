package fr.frostbreker.onetwentyone.garden;

import com.google.common.collect.ImmutableSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.sensing.Sensor;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Finds the players as far as the follow range of the mob. The sensor of the game stops at 16 blocks. */
public class PlayersInFollowRangeSensor extends Sensor<LivingEntity> {
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_PLAYERS, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER);
    }

    @Override
    protected void doTick(ServerLevel level, LivingEntity mob) {
        double range = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        List<Player> players = level.players().stream().filter(EntitySelector.NO_SPECTATORS).filter(player -> mob.closerThan(player, range))
                .sorted(Comparator.comparingDouble(mob::distanceToSqr)).collect(Collectors.toList());
        Brain<?> brain = mob.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, players);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, players.stream().filter(player -> conditions(mob, player, false).test(mob, player)).findFirst());
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_ATTACKABLE_PLAYER, players.stream().filter(player -> canAttack(mob, player)).findFirst());
    }

    static boolean canAttack(LivingEntity mob, LivingEntity target) {
        return conditions(mob, target, true).test(mob, target);
    }

    private static TargetingConditions conditions(LivingEntity mob, LivingEntity target, boolean combat) {
        TargetingConditions conditions = (combat ? TargetingConditions.forCombat() : TargetingConditions.forNonCombat()).range(mob.getAttributeValue(Attributes.FOLLOW_RANGE));
        return mob.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target) ? conditions.ignoreInvisibilityTesting() : conditions;
    }
}
