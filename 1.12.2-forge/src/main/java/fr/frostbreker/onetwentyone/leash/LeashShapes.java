package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.mounts.CamelMount;
import fr.frostbreker.onetwentyone.util.Siblings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.passive.AbstractChestHorse;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.passive.EntityLlama;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.Vec3d;

/** Where leashes are tied on each animal. */
public final class LeashShapes {
    private LeashShapes() {
    }

    private static boolean is(Entity entity, ResourceLocation type) {
        return type.equals(EntityList.getKey(entity));
    }

    public static boolean hasFourRopes(Entity entity) {
        return entity instanceof EntityBoat || is(entity, Siblings.SNIFFER) || entity instanceof AbstractHorse && !(entity instanceof EntityLlama);
    }

    public static Vec3d one(Entity entity, float partialTick) {
        return entity instanceof EntityBoat ? new Vec3d(0.0D, 0.88D * entity.height, 0.64D * entity.width) : new Vec3d(0.0D, entity.getEyeHeight(), entity.width * 0.4D);
    }

    public static Vec3d[] four(Entity entity) {
        if (entity instanceof EntityBoat) {
            return corners(entity, 0.0D, 0.64D, 0.382D, 0.88D);
        } else if (entity instanceof CamelMount || is(entity, Siblings.CAMEL)) {
            return corners(entity, 0.02D, 0.48D, 0.25D, 0.82D);
        } else if (entity instanceof AbstractChestHorse) {
            return corners(entity, 0.04D, 0.41D, 0.18D, 0.73D);
        } else if (is(entity, Siblings.SNIFFER)) {
            return corners(entity, -0.01D, 0.63D, 0.38D, 1.15D);
        } else if (entity instanceof HappyGhast) {
            return corners(entity, -0.03125D, 0.4375D, 0.46875D, 0.03125D);
        }
        return corners(entity, 0.04D, 0.52D, 0.23D, 0.87D);
    }

    private static Vec3d[] corners(Entity entity, double shift, double length, double width, double height) {
        double z = length * entity.width;
        double x = width * entity.width;
        double y = height * entity.height;
        double middle = shift * entity.width;
        return new Vec3d[]{new Vec3d(-x, y, z + middle), new Vec3d(-x, y, middle - z), new Vec3d(x, y, middle - z), new Vec3d(x, y, z + middle)};
    }
}
