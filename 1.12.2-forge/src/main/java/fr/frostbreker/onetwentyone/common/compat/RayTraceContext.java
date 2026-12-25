package fr.frostbreker.onetwentyone.common.compat;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.entity.Entity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** A line to follow through the world until something stops it. */
@Desugar
public record RayTraceContext(Vec3d from, Vec3d to, BlockMode block, FluidMode fluid, @Nullable Entity entity) {
    public enum BlockMode {
        COLLIDER, OUTLINE, VISUAL
    }

    public enum FluidMode {
        NONE, SOURCE_ONLY, ANY
    }

    /** What the line meets first. It is never null: a line without an obstacle gives a miss at its end. */
    public static RayTraceResult clip(World level, RayTraceContext line) {
        RayTraceResult hit = level.rayTraceBlocks(line.from, line.to, line.fluid != FluidMode.NONE, line.block != BlockMode.OUTLINE, false);
        if (hit != null) {
            return hit;
        }
        Vec3d way = line.from.subtract(line.to);
        return new RayTraceResult(RayTraceResult.Type.MISS, line.to, EnumFacing.getFacingFromVector((float) way.x, (float) way.y, (float) way.z), new BlockPos(line.to));
    }
}
