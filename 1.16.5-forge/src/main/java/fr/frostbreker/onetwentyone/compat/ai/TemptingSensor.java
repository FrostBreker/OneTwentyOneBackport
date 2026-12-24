package fr.frostbreker.onetwentyone.compat.ai;

import com.google.common.collect.ImmutableSet;
import fr.frostbreker.onetwentyone.mounts.MountsOfMayhem;
import net.minecraft.entity.CreatureEntity;
import net.minecraft.entity.ai.brain.memory.MemoryModuleType;
import net.minecraft.entity.ai.brain.sensor.Sensor;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.world.server.ServerWorld;

import java.util.Comparator;
import java.util.Optional;
import java.util.Set;

/** Knows the nearest player with food in a hand. */
public class TemptingSensor extends Sensor<CreatureEntity> {
    private static final double RANGE = 10.0D;
    private final Ingredient food;

    public TemptingSensor(Ingredient food) {
        this.food = food;
    }

    @Override
    protected void doTick(ServerWorld level, CreatureEntity mob) {
        Optional<ServerPlayerEntity> player = level.players().stream()
                .filter(one -> !one.isSpectator() && one.isAlive() && mob.closerThan(one, RANGE) && (this.food.test(one.getMainHandItem()) || this.food.test(one.getOffhandItem())))
                .min(Comparator.comparingDouble(mob::distanceToSqr));
        mob.getBrain().setMemory(MountsOfMayhem.TEMPTING_PLAYER.get(), player.map(one -> (PlayerEntity) one));
    }

    @Override
    public Set<MemoryModuleType<?>> requires() {
        return ImmutableSet.of(MountsOfMayhem.TEMPTING_PLAYER.get());
    }
}
