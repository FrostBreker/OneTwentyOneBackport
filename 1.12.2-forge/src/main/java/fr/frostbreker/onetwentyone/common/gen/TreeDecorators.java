package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.garden.CreakingHeartBlock;
import fr.frostbreker.onetwentyone.garden.CreakingHeartBlockEntity;
import fr.frostbreker.onetwentyone.garden.CreakingHeartState;
import fr.frostbreker.onetwentyone.garden.HangingMossBlock;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.block.BlockVine;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** What grows on and around the trees. */
public final class TreeDecorators {
    private TreeDecorators() {
    }

    /** The logs and the leaves are sorted by height. */
    public static void place(JsonArray decorators, World level, Random random, List<BlockPos> logs, List<BlockPos> leaves) {
        for (JsonElement element : decorators) {
            JsonObject o = element.getAsJsonObject();
            String type = Gen.type(o, "type");
            switch (type) {
                case "onetwentyone:attached_to_logs" -> attach(o, level, random, logs);
                case "onetwentyone:place_on_ground" -> scatter(o, level, random, logs);
                case "onetwentyone:pale_moss" -> {
                    if (!logs.isEmpty() && random.nextFloat() < o.get("ground_probability").getAsFloat()) {
                        GenFeatures.placeHere("pale_moss_patch", level, random, logs.get(0).up());
                    }
                    hangMoss(level, random, logs, o.get("trunk_probability").getAsFloat());
                    hangMoss(level, random, leaves, o.get("leaves_probability").getAsFloat());
                }
                case "onetwentyone:creaking_heart" -> hideHeart(level, random, logs, o.get("probability").getAsFloat());
                case "trunk_vine" -> vines(level, random, logs);
                case "beehive" -> {
                    // No bees in this version.
                }
                default -> throw new IllegalStateException("Unknown tree decorator " + type);
            }
        }
    }

    private static List<BlockPos> shuffled(List<BlockPos> list, Random random) {
        List<BlockPos> copy = new ArrayList<>(list);
        Collections.shuffle(copy, random);
        return copy;
    }

    /** Blocks on the sides of some logs: mushrooms on a fallen trunk. */
    private static void attach(JsonObject o, World level, Random random, List<BlockPos> logs) {
        float probability = o.get("probability").getAsFloat();
        StateProvider provider = StateProvider.parse(o.get("block_provider"));
        JsonArray directions = o.getAsJsonArray("directions");
        for (BlockPos log : shuffled(logs, random)) {
            EnumFacing direction = EnumFacing.byName(directions.get(random.nextInt(directions.size())).getAsString());
            BlockPos pos = log.offset(direction);
            if (random.nextFloat() <= probability && C.isAir(level.getBlockState(pos))) {
                level.setBlockState(pos, provider.getState(random, pos), 2 | 16);
            }
        }
    }

    /** Blocks on the ground around the foot of a tree: leaf litter. */
    private static void scatter(JsonObject o, World level, Random random, List<BlockPos> logs) {
        if (logs.isEmpty()) {
            return;
        }
        int radius = o.get("radius").getAsInt();
        int height = o.get("height").getAsInt();
        StateProvider provider = StateProvider.parse(o.get("block_state_provider"));
        int bottom = logs.get(0).getY();
        int minX = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        for (BlockPos log : logs) {
            if (log.getY() == bottom) {
                minX = Math.min(minX, log.getX());
                minZ = Math.min(minZ, log.getZ());
                maxX = Math.max(maxX, log.getX());
                maxZ = Math.max(maxZ, log.getZ());
            }
        }
        for (int i = o.get("tries").getAsInt(); i > 0; i--) {
            BlockPos ground = new BlockPos(MathHelper.getInt(random, minX - radius, maxX + radius), MathHelper.getInt(random, bottom - height, bottom + height),
                    MathHelper.getInt(random, minZ - radius, maxZ + radius));
            BlockPos above = ground.up();
            if (level.isAirBlock(above) && level.getBlockState(ground).isOpaqueCube()
                    && C.getHeight(level, Heightmap.MOTION_BLOCKING_NO_LEAVES, above.getX(), above.getZ()) <= above.getY()) {
                level.setBlockState(above, provider.getState(random, above), 2 | 16);
            }
        }
    }

    private static void hangMoss(World level, Random random, List<BlockPos> blocks, float probability) {
        IBlockState tip = PaleGarden.PALE_HANGING_MOSS.get().getDefaultState();
        for (BlockPos block : blocks) {
            if (random.nextFloat() < probability && level.isAirBlock(block.down())) {
                BlockPos pos = block.down();
                while (level.isAirBlock(pos.down()) && random.nextFloat() >= 0.5F) {
                    level.setBlockState(pos, tip.withProperty(HangingMossBlock.TIP, false), 2 | 16);
                    pos = pos.down();
                }
                level.setBlockState(pos, tip, 2 | 16);
            }
        }
    }

    /** Hides a heart in a tree, where logs cover all its sides. */
    private static void hideHeart(World level, Random random, List<BlockPos> logs, float probability) {
        if (random.nextFloat() >= probability) {
            return;
        }
        for (BlockPos log : shuffled(logs, random)) {
            if (Arrays.stream(EnumFacing.values()).allMatch(side -> level.getBlockState(log.offset(side)).getBlock().isWood(level, log.offset(side)))) {
                level.setBlockState(log, PaleGarden.CREAKING_HEART.get().getDefaultState().withProperty(CreakingHeartBlock.STATE, CreakingHeartState.DORMANT), 2 | 16);
                if (level.getTileEntity(log) instanceof CreakingHeartBlockEntity heart) {
                    heart.setNatural();
                }
                return;
            }
        }
    }

    private static void vines(World level, Random random, List<BlockPos> logs) {
        for (BlockPos log : logs) {
            for (EnumFacing side : EnumFacing.Plane.HORIZONTAL) {
                BlockPos pos = log.offset(side);
                if (random.nextInt(3) > 0 && level.isAirBlock(pos)) {
                    level.setBlockState(pos, Blocks.VINE.getDefaultState().withProperty(BlockVine.getPropertyFor(side.getOpposite()), true), 2 | 16);
                }
            }
        }
    }
}
