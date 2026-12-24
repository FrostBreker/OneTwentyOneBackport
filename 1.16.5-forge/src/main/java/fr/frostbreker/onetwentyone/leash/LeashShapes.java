package fr.frostbreker.onetwentyone.leash;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.mounts.CamelMount;
import fr.frostbreker.onetwentyone.util.Siblings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.BoatEntity;
import net.minecraft.entity.passive.horse.AbstractChestedHorseEntity;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.entity.passive.horse.LlamaEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraftforge.registries.ForgeRegistries;

/** Where leashes are tied on each animal. */
public final class LeashShapes {
    private LeashShapes() {
    }

    private static boolean is(Entity entity, ResourceLocation type) {
        return type.equals(ForgeRegistries.ENTITIES.getKey(entity.getType()));
    }

    public static boolean hasFourRopes(Entity entity) {
        return entity instanceof BoatEntity || is(entity, Siblings.SNIFFER) || entity instanceof AbstractHorseEntity && !(entity instanceof LlamaEntity);
    }

    public static Vector3d one(Entity entity, float partialTick) {
        return entity instanceof BoatEntity ? new Vector3d(0.0D, 0.88D * entity.getBbHeight(), 0.64D * entity.getBbWidth()) : entity.getLeashOffset();
    }

    public static Vector3d[] four(Entity entity) {
        if (entity instanceof BoatEntity) {
            return corners(entity, 0.0D, 0.64D, 0.382D, 0.88D);
        } else if (entity instanceof CamelMount || is(entity, Siblings.CAMEL)) {
            return corners(entity, 0.02D, 0.48D, 0.25D, 0.82D);
        } else if (entity instanceof AbstractChestedHorseEntity) {
            return corners(entity, 0.04D, 0.41D, 0.18D, 0.73D);
        } else if (is(entity, Siblings.SNIFFER)) {
            return corners(entity, -0.01D, 0.63D, 0.38D, 1.15D);
        } else if (entity instanceof HappyGhast) {
            return corners(entity, -0.03125D, 0.4375D, 0.46875D, 0.03125D);
        }
        return corners(entity, 0.04D, 0.52D, 0.23D, 0.87D);
    }

    private static Vector3d[] corners(Entity entity, double shift, double length, double width, double height) {
        double z = length * entity.getBbWidth();
        double x = width * entity.getBbWidth();
        double y = height * entity.getBbHeight();
        double middle = shift * entity.getBbWidth();
        return new Vector3d[]{new Vector3d(-x, y, z + middle), new Vector3d(-x, y, middle - z), new Vector3d(x, y, middle - z), new Vector3d(x, y, z + middle)};
    }
}
