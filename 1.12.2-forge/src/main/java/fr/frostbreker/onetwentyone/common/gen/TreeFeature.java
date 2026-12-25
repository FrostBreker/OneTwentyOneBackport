package fr.frostbreker.onetwentyone.common.gen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.J8;
import net.minecraft.block.BlockOldLog;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenBirchTree;
import net.minecraft.world.gen.feature.WorldGenTrees;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * A tree of the later versions. The game of this version grows the oaks and the birches in the same shape, so it does; the trees with a trunk of two by two
 * blocks are made here, because the wood can be another one.
 */
final class TreeFeature extends GenFeature<TreeFeature.Config> {
    TreeFeature() {
        super(Config::new);
    }

    static final class Config {
        private final StateProvider trunk;
        private final StateProvider leaves;
        private final String shape;
        private final int baseHeight;
        private final int randomA;
        private final int randomB;
        private final JsonArray decorators;

        private Config(JsonObject json) {
            JsonObject placer = json.getAsJsonObject("trunk_placer");
            this.trunk = StateProvider.parse(json.get("trunk_provider"));
            this.leaves = StateProvider.parse(json.get("leaves_provider"));
            this.shape = Gen.type(placer, "type");
            this.baseHeight = placer.get("base_height").getAsInt();
            this.randomA = placer.get("height_rand_a").getAsInt();
            this.randomB = placer.get("height_rand_b").getAsInt();
            this.decorators = json.getAsJsonArray("decorators");
        }
    }

    @Override
    public boolean place(FeaturePlaceContext<Config> context) {
        Config config = context.config();
        World level = context.level();
        Random random = context.random();
        BlockPos origin = context.origin();
        if (config.shape.equals("dark_oak_trunk_placer")) {
            return new Thick(level, random, config).grow(origin);
        }
        WorldGenAbstractTree tree;
        if (config.shape.equals("fancy_trunk_placer")) {
            tree = new WorldGenBigTree(false);
        } else {
            IBlockState log = config.trunk.getState(random, origin);
            boolean birch = log.getBlock() == Blocks.LOG && log.getValue(BlockOldLog.VARIANT) == BlockPlanks.EnumType.BIRCH;
            tree = birch ? new WorldGenBirchTree(false, false) : new WorldGenTrees(false);
        }
        tree.setDecorationDefaults();
        if (!tree.generate(level, random, origin)) {
            return false;
        }
        // The decorators of these trees only look at the foot.
        TreeDecorators.place(config.decorators, level, random, J8.listOf(origin), J8.listOf());
        return true;
    }

    /** The shape of a dark oak. */
    private static final class Thick {
        private final World level;
        private final Random random;
        private final Config config;
        private final Set<BlockPos> logs = new HashSet<>();
        private final Set<BlockPos> leaves = new HashSet<>();

        private Thick(World level, Random random, Config config) {
            this.level = level;
            this.random = random;
            this.config = config;
        }

        private boolean isFree(BlockPos pos) {
            IBlockState state = this.level.getBlockState(pos);
            return C.isAir(state) || state.getMaterial() == Material.LEAVES || state.getMaterial().isReplaceable() || state.getMaterial() == Material.PLANTS;
        }

        private boolean grow(BlockPos origin) {
            int height = this.config.baseHeight + this.random.nextInt(this.config.randomA + 1) + this.random.nextInt(this.config.randomB + 1);
            if (origin.getY() < 1 || origin.getY() + height + 1 > 255 || !this.hasRoom(origin, height)) {
                return false;
            }
            BlockPos ground = origin.down();
            for (BlockPos soil : new BlockPos[]{ground, ground.east(), ground.south(), ground.south().east()}) {
                if (this.level.getBlockState(soil).getMaterial() == Material.GRASS && this.level.getBlockState(soil).getBlock() == Blocks.GRASS) {
                    this.level.setBlockState(soil, Blocks.DIRT.getDefaultState(), 2 | 16);
                }
            }
            this.trunk(origin, height);
            TreeDecorators.place(this.config.decorators, this.level, this.random, byHeight(this.logs), byHeight(this.leaves));
            return true;
        }

        private boolean hasRoom(BlockPos origin, int height) {
            IBlockState soil = this.level.getBlockState(origin.down());
            if (soil.getMaterial() != Material.GRASS && soil.getMaterial() != Material.GROUND) {
                return false;
            }
            for (int y = 0; y <= height + 1; y++) {
                int size = y < 1 ? 0 : y >= height - 1 ? 2 : 1;
                for (BlockPos pos : BlockPos.getAllInBox(origin.add(-size, y, -size), origin.add(size, y, size))) {
                    if (!this.isFree(pos) && !this.level.getBlockState(pos).getBlock().isWood(this.level, pos)) {
                        return false;
                    }
                }
            }
            return true;
        }

        private static List<BlockPos> byHeight(Set<BlockPos> blocks) {
            List<BlockPos> sorted = new ArrayList<>(blocks);
            sorted.sort(Comparator.<BlockPos>comparingInt(BlockPos::getY).thenComparing(Comparator.naturalOrder()));
            return sorted;
        }

        private void trunk(BlockPos origin, int height) {
            EnumFacing lean = EnumFacing.Plane.HORIZONTAL.random(this.random);
            int straight = height - this.random.nextInt(4);
            int steps = 2 - this.random.nextInt(3);
            BlockPos top = origin;
            for (int y = 0; y < height; y++) {
                if (y >= straight && steps > 0) {
                    top = top.offset(lean);
                    steps--;
                }
                BlockPos pos = top.up(y);
                if (C.isAir(this.level.getBlockState(pos)) || this.isFree(pos)) {
                    this.log(pos);
                    this.log(pos.east());
                    this.log(pos.south());
                    this.log(pos.east().south());
                }
            }
            int crown = height - 1;
            List<BlockPos> branches = new ArrayList<>();
            for (int x = -1; x <= 2; x++) {
                for (int z = -1; z <= 2; z++) {
                    if ((x < 0 || x > 1 || z < 0 || z > 1) && this.random.nextInt(3) == 0) {
                        for (int down = this.random.nextInt(3) + 2; down > 0; down--) {
                            this.log(origin.add(x, crown - down, z));
                        }
                        branches.add(top.add(x, crown, z));
                    }
                }
            }
            this.crown(top.up(crown));
            for (BlockPos branch : branches) {
                this.row(branch, 2, -1, false);
                this.row(branch, 1, 0, false);
            }
        }

        private void log(BlockPos pos) {
            if (this.isFree(pos)) {
                this.level.setBlockState(pos, this.config.trunk.getState(this.random, pos), 2 | 16);
                this.logs.add(pos);
            }
        }

        private void crown(BlockPos pos) {
            this.row(pos, 2, -1, true);
            this.row(pos, 3, 0, true);
            this.row(pos, 2, 1, true);
            if (this.random.nextBoolean()) {
                this.row(pos, 0, 2, true);
            }
        }

        private void row(BlockPos center, int radius, int y, boolean thick) {
            int extra = thick ? 1 : 0;
            for (int x = -radius; x <= radius + extra; x++) {
                for (int z = -radius; z <= radius + extra; z++) {
                    BlockPos pos = center.add(x, y, z);
                    if (!isCut(x, y, z, radius, thick) && this.isFree(pos)) {
                        this.level.setBlockState(pos, this.config.leaves.getState(this.random, pos), 2 | 16);
                        this.leaves.add(pos);
                    }
                }
            }
        }

        /** The corners without leaves. */
        private static boolean isCut(int x, int y, int z, int radius, boolean thick) {
            if (y == 0 && thick && (x == -radius || x >= radius) && (z == -radius || z >= radius)) {
                return true;
            }
            int dx = thick ? Math.min(Math.abs(x), Math.abs(x - 1)) : Math.abs(x);
            int dz = thick ? Math.min(Math.abs(z), Math.abs(z - 1)) : Math.abs(z);
            return y == -1 && !thick ? dx == radius && dz == radius : y == 1 && dx + dz > radius * 2 - 2;
        }
    }
}
