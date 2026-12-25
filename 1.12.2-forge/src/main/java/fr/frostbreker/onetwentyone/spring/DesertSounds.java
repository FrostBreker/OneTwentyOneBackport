package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.spring.client.SpringClient;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSand;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** The quiet sounds of sand, dead bushes and dry grass. Called on the client only. */
@SideOnly(Side.CLIENT)
public final class DesertSounds {
    private DesertSounds() {
    }

    /** The game shows the small things of random blocks near the player. It cannot ask sand and dead bushes itself. */
    public static void tick(World level, Entity viewer) {
        Random random = level.rand;
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 1334; i++) {
            int range = i % 2 == 0 ? 16 : 32;
            pos.setPos(MathHelper.floor(viewer.posX) + random.nextInt(range) - random.nextInt(range), MathHelper.floor(viewer.posY) + random.nextInt(range) - random.nextInt(range),
                    MathHelper.floor(viewer.posZ) + random.nextInt(range) - random.nextInt(range));
            IBlockState state = level.getBlockState(pos);
            Block block = state.getBlock();
            if (block == Blocks.SAND) {
                sand(level, pos, random);
            } else if (block == Blocks.DEADBUSH) {
                deadBush(level, pos, random);
            } else if (state.getMaterial() == Material.LEAVES) {
                SpringClient.dropLeaf(state, level, pos, random);
            }
        }
    }

    public static void sand(World level, BlockPos pos, Random random) {
        if (random.nextInt(2100) == 0 && level.getBlockState(pos.up()).getBlock() == Blocks.AIR && isInDesert(level, pos)) {
            play(level, pos, ModSounds.SAND_IDLE.get());
        }
    }

    private static boolean isTerracotta(Block block) {
        String name = block.getRegistryName().getPath();
        return name.endsWith("hardened_clay");
    }

    public static void deadBush(World level, BlockPos pos, Random random) {
        if (random.nextInt(130) == 0) {
            IBlockState ground = level.getBlockState(pos.down());
            boolean badlands = ground.getBlock() == Blocks.SAND && ground.getValue(BlockSand.VARIANT) == BlockSand.EnumType.RED_SAND || isTerracotta(ground.getBlock());
            if ((!badlands || random.nextInt(3) == 0) && isDryGround(level, pos.down())) {
                play(level, pos, ModSounds.DEADBUSH_IDLE.get());
            }
        }
    }

    public static void dryGrass(World level, BlockPos pos, Random random) {
        if (random.nextInt(200) == 0 && isDryGround(level, pos.down())) {
            EntityPlayerSP player = Minecraft.getMinecraft().player;
            if (player != null) {
                level.playSound(player, player.posX, player.posY, player.posZ, ModSounds.DRY_GRASS_AMBIENT.get(), SoundCategory.AMBIENT, 1.0F, 1.0F);
            }
        }
    }

    private static void play(World level, BlockPos pos, SoundEvent sound) {
        level.playSound(pos.getX(), pos.getY(), pos.getZ(), sound, SoundCategory.AMBIENT, 1.0F, 1.0F, false);
    }

    private static boolean isDryGround(World level, BlockPos ground) {
        return C.is(level.getBlockState(ground), SpringToLife.DRY_VEGETATION_SOUNDS) && C.is(level.getBlockState(ground.down()), SpringToLife.DRY_VEGETATION_SOUNDS);
    }

    /** Sand has to be found eight blocks away on every side. */
    private static boolean isInDesert(World level, BlockPos pos) {
        for (EnumFacing direction : EnumFacing.HORIZONTALS) {
            if (!hasOpenSand(level, pos.offset(direction, 8))) {
                return false;
            }
        }
        return true;
    }

    private static boolean hasOpenSand(World level, BlockPos pos) {
        int surface = level.getHeight(pos.getX(), pos.getZ()) - 1;
        if (Math.abs(surface - pos.getY()) <= 5) {
            return level.isAirBlock(new BlockPos(pos.getX(), surface + 1, pos.getZ())) && C.is(level.getBlockState(new BlockPos(pos.getX(), surface, pos.getZ())), SpringToLife.SAND_SOUNDS);
        }
        IBlockState above = level.getBlockState(pos.up(6));
        for (int y = 5; y > -5; y--) {
            IBlockState state = level.getBlockState(pos.up(y));
            if (above.getMaterial() == Material.AIR && C.is(state, SpringToLife.SAND_SOUNDS)) {
                return true;
            }
            above = state;
        }
        return false;
    }
}
