package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;

import java.util.Random;

/** The quiet sounds of sand, dead bushes and dry grass. Called on the client only. */
public final class DesertSounds {
    private DesertSounds() {
    }

    public static void sand(World level, BlockPos pos, Random random) {
        if (random.nextInt(2100) == 0 && level.getBlockState(pos.above()).is(Blocks.AIR) && isInDesert(level, pos)) {
            play(level, pos, ModSounds.SAND_IDLE.get());
        }
    }

    private static boolean isTerracotta(Block block) {
        String name = block.getRegistryName().getPath();
        return name.endsWith("terracotta") && !name.contains("glazed");
    }

    public static void deadBush(World level, BlockPos pos, Random random) {
        if (random.nextInt(130) == 0) {
            BlockState ground = level.getBlockState(pos.below());
            boolean badlands = ground.is(Blocks.RED_SAND) || isTerracotta(ground.getBlock());
            if ((!badlands || random.nextInt(3) == 0) && isDryGround(level, pos.below())) {
                play(level, pos, ModSounds.DEADBUSH_IDLE.get());
            }
        }
    }

    public static void dryGrass(World level, BlockPos pos, Random random) {
        if (random.nextInt(200) == 0 && isDryGround(level, pos.below())) {
            ClientPlayerEntity player = Minecraft.getInstance().player;
            if (player != null) {
                level.playSound(player, player, ModSounds.DRY_GRASS_AMBIENT.get(), SoundCategory.AMBIENT, 1.0F, 1.0F);
            }
        }
    }

    private static void play(World level, BlockPos pos, SoundEvent sound) {
        level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), sound, SoundCategory.AMBIENT, 1.0F, 1.0F, false);
    }

    private static boolean isDryGround(World level, BlockPos ground) {
        return level.getBlockState(ground).is(SpringToLife.DRY_VEGETATION_SOUNDS) && level.getBlockState(ground.below()).is(SpringToLife.DRY_VEGETATION_SOUNDS);
    }

    /** Sand has to be found eight blocks away on every side. */
    private static boolean isInDesert(World level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!hasOpenSand(level, pos.relative(direction, 8))) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasOpenSand(World level, BlockPos pos) {
        int surface = level.getHeight(Heightmap.Type.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1;
        if (Math.abs(surface - pos.getY()) <= 5) {
            return level.isEmptyBlock(new BlockPos(pos.getX(), surface + 1, pos.getZ())) && level.getBlockState(new BlockPos(pos.getX(), surface, pos.getZ())).is(SpringToLife.SAND_SOUNDS);
        }
        BlockState above = level.getBlockState(pos.above(6));
        for (int y = 5; y > -5; y--) {
            BlockState state = level.getBlockState(pos.above(y));
            if (above.isAir() && state.is(SpringToLife.SAND_SOUNDS)) {
                return true;
            }
            above = state;
        }
        return false;
    }
}
