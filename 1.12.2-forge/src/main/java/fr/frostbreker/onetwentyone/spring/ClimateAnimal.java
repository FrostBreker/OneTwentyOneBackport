package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.entity.Extras;
import fr.frostbreker.onetwentyone.network.ClimateSyncPacket;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;

/** The looks of pigs, cows and chickens. They are kept in {@link Extras}. */
public final class ClimateAnimal {
    private ClimateAnimal() {
    }

    public static boolean isFarmAnimal(Entity entity) {
        return entity.getClass() == EntityPig.class || entity.getClass() == EntityCow.class || entity.getClass() == EntityChicken.class;
    }

    public static Climate get(Entity animal) {
        Climate climate = Extras.of(animal).climate;
        return climate == null ? Climate.TEMPERATE : climate;
    }

    public static void set(Entity animal, Climate climate) {
        Extras.of(animal).climate = climate;
        if (!animal.world.isRemote) {
            ModNetwork.sendToTracking(animal, new ClimateSyncPacket(animal.getEntityId(), climate));
        }
    }
}
