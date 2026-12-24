package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.network.ClimateSyncPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraftforge.network.PacketDistributor;

/** Every animal has this interface through a mixin, but only pigs, cows and chickens use it. */
public interface ClimateAnimal {
    Climate onetwentyone$getClimate();

    void onetwentyone$setClimate(Climate climate);

    static boolean isFarmAnimal(Entity entity) {
        return entity.getType() == EntityType.PIG || entity.getType() == EntityType.COW || entity.getType() == EntityType.CHICKEN;
    }

    static Climate get(Entity animal) {
        Climate climate = ((ClimateAnimal) animal).onetwentyone$getClimate();
        return climate == null ? Climate.TEMPERATE : climate;
    }

    static void set(Animal animal, Climate climate) {
        ((ClimateAnimal) animal).onetwentyone$setClimate(climate);
        if (!animal.level().isClientSide) {
            ModNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> animal), new ClimateSyncPacket(animal.getId(), climate));
        }
    }

    /** A child looks like one of its parents. */
    static void inherit(Animal child, Animal mother, Entity father, RandomSource random) {
        if (child != null && isFarmAnimal(child)) {
            ((ClimateAnimal) child).onetwentyone$setClimate(get(father instanceof ClimateAnimal && random.nextBoolean() ? father : mother));
        }
    }
}
