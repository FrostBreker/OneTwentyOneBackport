package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** The quiet sounds of sand, dead bushes and dry grass. Called on the client only. */
public final class DesertSounds {
    private DesertSounds() {
    }

    public static void sand(Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(2100) == 0 && level.getBlockState(pos.above()).is(Blocks.AIR) && isInDesert(level, pos)) {
            play(level, pos, ModSounds.SAND_IDLE.get());
        }
    }

    public static void deadBush(Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(130) == 0) {
            BlockState ground = level.getBlockState(pos.below());
            boolean badlands = ground.is(Blocks.RED_SAND) || ground.is(BlockTags.TERRACOTTA);
            if ((!badlands || random.nextInt(3) == 0) && isDryGround(level, pos.below())) {
                play(level, pos, ModSounds.DEADBUSH_IDLE.get());
            }
        }
    }

    public static void dryGrass(Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(200) == 0 && isDryGround(level, pos.below())) {
            LocalPlayer player = Minecraft.getInstance().player;
            if (player != null) {
                level.playSound(player, player, ModSounds.DRY_GRASS_AMBIENT.get(), SoundSource.AMBIENT, 1.0F, 1.0F);
            }
        }
    }

    private static void play(Level level, BlockPos pos, SoundEvent sound) {
        level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), sound, SoundSource.AMBIENT, 1.0F, 1.0F, false);
    }

    private static boolean isDryGround(Level level, BlockPos ground) {
        return level.getBlockState(ground).is(SpringToLife.DRY_VEGETATION_SOUNDS) && level.getBlockState(ground.below()).is(SpringToLife.DRY_VEGETATION_SOUNDS);
    }

    /** Sand has to be found eight blocks away on every side. */
    private static boolean isInDesert(Level level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            if (!hasOpenSand(level, pos.relative(direction, 8))) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasOpenSand(Level level, BlockPos pos) {
        int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, pos.getX(), pos.getZ()) - 1;
        if (Math.abs(surface - pos.getY()) <= 5) {
            return level.isEmptyBlock(pos.atY(surface + 1)) && level.getBlockState(pos.atY(surface)).is(SpringToLife.SAND_SOUNDS);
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
