package fr.frostbreker.onetwentyone.garden;

import com.google.common.collect.ImmutableSet;
import net.minecraft.entity.EntityPredicate;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.ai.brain.Brain;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.EntityPredicates;
import net.minecraft.world.server.ServerWorld;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Finds the players as far as the follow range of the mob. The sensor of the game stops at 16 blocks. */
public class PlayersInFollowRangeSensor extends Sensor<LivingEntity> {
    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MemoryModuleType.NEAREST_PLAYERS, MemoryModuleType.NEAREST_VISIBLE_PLAYER, MemoryModuleType.NEAREST_VISIBLE_TARGETABLE_PLAYER);
    }

    @Override
    protected void doTick(ServerWorld level, LivingEntity mob) {
        double range = mob.getAttributeValue(Attributes.FOLLOW_RANGE);
        List<PlayerEntity> players = level.players().stream().filter(EntityPredicates.NO_SPECTATORS).filter(player -> mob.closerThan(player, range))
                .sorted(Comparator.comparingDouble(mob::distanceToSqr)).collect(Collectors.<PlayerEntity>toList());
        Brain<?> brain = mob.getBrain();
        brain.setMemory(MemoryModuleType.NEAREST_PLAYERS, players);
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_PLAYER, players.stream().filter(player -> conditions(mob, player, false).test(mob, player)).findFirst());
        brain.setMemory(MemoryModuleType.NEAREST_VISIBLE_TARGETABLE_PLAYER, players.stream().filter(player -> canAttack(mob, player)).findFirst());
    }

    static boolean canAttack(LivingEntity mob, LivingEntity target) {
        return conditions(mob, target, true).test(mob, target);
    }

    private static EntityPredicate conditions(LivingEntity mob, LivingEntity target, boolean combat) {
        EntityPredicate conditions = (combat ? new EntityPredicate() : new EntityPredicate().allowInvulnerable().allowSameTeam().allowNonAttackable()).range(mob.getAttributeValue(Attributes.FOLLOW_RANGE));
        return mob.getBrain().isMemoryValue(MemoryModuleType.ATTACK_TARGET, target) ? conditions.ignoreInvisibilityTesting() : conditions;
    }
}
