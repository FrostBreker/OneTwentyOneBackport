package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.mounts.CamelMount;
import fr.frostbreker.onetwentyone.util.Siblings;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractChestedHorse;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Llama;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/** Where leashes are tied on each animal. */
public final class LeashShapes {
    private LeashShapes() {
    }

    private static boolean is(Entity entity, ResourceLocation type) {
        return type.equals(ForgeRegistries.ENTITY_TYPES.getKey(entity.getType()));
    }

    public static boolean hasFourRopes(Entity entity) {
        return entity instanceof Boat || is(entity, Siblings.SNIFFER) || entity instanceof AbstractHorse && !(entity instanceof Llama);
    }

    public static Vec3 one(Entity entity, float partialTick) {
        return entity instanceof Boat ? new Vec3(0.0D, 0.88D * entity.getBbHeight(), 0.64D * entity.getBbWidth()) : entity.getLeashOffset();
    }

    public static Vec3[] four(Entity entity) {
        if (entity instanceof Boat) {
            return corners(entity, 0.0D, 0.64D, 0.382D, 0.88D);
        } else if (entity instanceof CamelMount || is(entity, Siblings.CAMEL)) {
            return corners(entity, 0.02D, 0.48D, 0.25D, 0.82D);
        } else if (entity instanceof AbstractChestedHorse) {
            return corners(entity, 0.04D, 0.41D, 0.18D, 0.73D);
        } else if (is(entity, Siblings.SNIFFER)) {
            return corners(entity, -0.01D, 0.63D, 0.38D, 1.15D);
        } else if (entity instanceof HappyGhast) {
            return corners(entity, -0.03125D, 0.4375D, 0.46875D, 0.03125D);
        }
        return corners(entity, 0.04D, 0.52D, 0.23D, 0.87D);
    }

    private static Vec3[] corners(Entity entity, double shift, double length, double width, double height) {
        double z = length * entity.getBbWidth();
        double x = width * entity.getBbWidth();
        double y = height * entity.getBbHeight();
        double middle = shift * entity.getBbWidth();
        return new Vec3[]{new Vec3(-x, y, z + middle), new Vec3(-x, y, middle - z), new Vec3(x, y, middle - z), new Vec3(x, y, z + middle)};
    }
}
