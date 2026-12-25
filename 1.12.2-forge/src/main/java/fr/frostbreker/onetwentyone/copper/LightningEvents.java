package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockFire;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.passive.EntitySkeletonHorse;
import net.minecraft.init.Blocks;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Optional;
import java.util.Random;

/** Lightning goes to the rods of every age, and cleans copper. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class LightningEvents {
    private LightningEvents() {
    }

    /** Before Caves and Cliffs Backport, which does the same for its rod and its copper. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLightning(EntityJoinWorldEvent event) {
        if (!(event.getEntity() instanceof EntityLightningBolt bolt) || !(event.getWorld() instanceof WorldServer level) || !CopperAge.isEnabled()) {
            return;
        }
        if (isNatural(level, bolt)) {
            BlockPos strike = new BlockPos(bolt);
            BlockPos rod = LightningRodBlock.findRod(level, strike);
            if (rod != null) {
                move(level, bolt, strike, rod.up());
            }
        }
        BlockPos struck = new BlockPos(bolt.posX, bolt.posY - 1.0E-6D, bolt.posZ);
        IBlockState state = level.getBlockState(struck);
        if (state.getBlock() instanceof LightningRodBlock rod) {
            rod.onLightningStrike(state, level, struck);
            struck = struck.offset(state.getValue(LightningRodBlock.FACING).getOpposite());
        }
        if (!Cliffs.isLoaded() || CopperWeatheringHelper.hasTwoParts(level.getBlockState(struck).getBlock())) {
            clean(level, struck);
        }
    }

    /** The game creates the bolts of a storm at whole block coordinates under a rainy sky; commands do not. */
    private static boolean isNatural(WorldServer level, EntityLightningBolt bolt) {
        return bolt.posX == Math.floor(bolt.posX) && bolt.posY == Math.floor(bolt.posY) && bolt.posZ == Math.floor(bolt.posZ)
                && level.isThundering() && level.isRainingAt(new BlockPos(bolt));
    }

    private static void move(WorldServer level, EntityLightningBolt bolt, BlockPos from, BlockPos to) {
        // The constructor of the bolt has already lit fires, and a skeleton trap may stand there. Neither belongs to a rod.
        for (BlockPos pos : BlockPos.getAllInBox(from.add(-1, -1, -1), from.add(1, 1, 1))) {
            IBlockState state = level.getBlockState(pos);
            if (!from.equals(to) && state.getBlock() == Blocks.FIRE && state.getValue(BlockFire.AGE) == 0) {
                level.setBlockToAir(pos);
            }
        }
        for (EntitySkeletonHorse horse : level.getEntitiesWithinAABB(EntitySkeletonHorse.class, new AxisAlignedBB(from))) {
            if (horse.isTrap() && horse.ticksExisted == 0) {
                horse.setDead();
            }
        }
        bolt.setPosition(to.getX() + 0.5D, to.getY(), to.getZ() + 0.5D);
    }

    private static void clean(WorldServer level, BlockPos struck) {
        IBlockState state = level.getBlockState(struck);
        IBlockState first = state;
        for (Optional<Block> before = CopperWeatheringHelper.getPreviousOxidation(first.getBlock()); before.isPresent();
                before = CopperWeatheringHelper.getPreviousOxidation(first.getBlock())) {
            first = Later.withPropertiesOf(before.get(), first);
        }
        if (first != state) {
            level.setBlockState(struck, first);
        }
        if (first != state || CopperWeatheringHelper.getNextOxidation(state.getBlock()).isPresent()) {
            for (int walks = 3 + level.rand.nextInt(3); walks > 0; walks--) {
                cleanAround(level, struck, 1 + level.rand.nextInt(8));
            }
        }
    }

    private static void cleanAround(WorldServer level, BlockPos start, int steps) {
        Random random = level.rand;
        BlockPos pos = start;
        for (int i = 0; i < steps && pos != null; i++) {
            BlockPos next = null;
            for (int tries = 0; tries < 10 && next == null; tries++) {
                BlockPos near = pos.add(random.nextInt(3) - 1, random.nextInt(3) - 1, random.nextInt(3) - 1);
                IBlockState state = level.getBlockState(near);
                Optional<Block> before = CopperWeatheringHelper.getPreviousOxidation(state.getBlock());
                if (before.isPresent()) {
                    level.setBlockState(near, Later.withPropertiesOf(before.get(), state));
                }
                if (before.isPresent() || CopperWeatheringHelper.getNextOxidation(state.getBlock()).isPresent()) {
                    next = near;
                }
            }
            pos = next;
        }
    }
}
