package fr.frostbreker.onetwentyone.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Procedural underground Trial Chamber hall for 1.18.2.
 */
public class TrialChamberFeature extends Feature<NoneFeatureConfiguration> {
    private static final int WIDTH = 19;
    private static final int HEIGHT = 10;
    private static final int DEPTH = 23;

    public TrialChamberFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> ctx) {
        if (!BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers")) return false;
        WorldGenLevel level = ctx.level();
        BlockPos origin = new BlockPos(fit(ctx.origin().getX(), WIDTH), -24 + ctx.random().nextInt(12),
                fit(ctx.origin().getZ(), DEPTH));

        BlockState tuffBricks = ModBlocks.TUFF_BRICKS.get().defaultBlockState();
        BlockState polishedTuff = ModBlocks.POLISHED_TUFF.get().defaultBlockState();
        BlockState chiseledTuff = ModBlocks.CHISELED_TUFF_BRICKS.get().defaultBlockState();
        BlockState waxedCopper = Blocks.WAXED_COPPER_BLOCK.defaultBlockState();
        BlockState waxedOxidizedCopper = Blocks.WAXED_OXIDIZED_COPPER.defaultBlockState();
        BlockState copperGrate = ModBlocks.WAXED_COPPER_GRATE.get().defaultBlockState();
        BlockState litBulb = ModBlocks.WAXED_COPPER_BULB.get().defaultBlockState().setValue(CopperBulbBlock.LIT, true);
        BlockState air = Blocks.AIR.defaultBlockState();

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                for (int z = 0; z < DEPTH; z++) {
                    boolean shell = x == 0 || x == WIDTH - 1 || y == 0 || y == HEIGHT - 1 || z == 0 || z == DEPTH - 1;
                    BlockState state = shell ? tuffBricks : air;
                    if (y == 0 && x > 0 && x < WIDTH - 1 && z > 0 && z < DEPTH - 1) {
                        state = (x >= 3 && x <= WIDTH - 4 && z >= 3 && z <= DEPTH - 4) ? waxedOxidizedCopper : polishedTuff;
                        if (x >= 4 && x <= WIDTH - 5 && z >= 4 && z <= DEPTH - 5) {
                            state = tuffBricks;
                        }
                    }
                    level.setBlock(origin.offset(x, y, z), state, 2);
                }
            }
        }

        // Ceiling ribs & Copper Bulbs
        for (int z = 3; z < DEPTH - 2; z += 4) {
            for (int x = 1; x < WIDTH - 1; x++) {
                level.setBlock(origin.offset(x, HEIGHT - 2, z), waxedCopper, 2);
            }
            level.setBlock(origin.offset(4, HEIGHT - 2, z), litBulb, 2);
            level.setBlock(origin.offset(WIDTH / 2, HEIGHT - 2, z), litBulb, 2);
            level.setBlock(origin.offset(WIDTH - 5, HEIGHT - 2, z), litBulb, 2);
        }

        // Pillars
        for (int x : new int[]{3, WIDTH - 4}) {
            for (int z : new int[]{4, DEPTH - 5}) {
                for (int y = 1; y < HEIGHT - 1; y++) {
                    level.setBlock(origin.offset(x, y, z), chiseledTuff, 2);
                }
                level.setBlock(origin.offset(x, 3, z), copperGrate, 2);
                level.setBlock(origin.offset(x, 5, z), litBulb, 2);
            }
        }

        // Raised dais + Ominous Vault
        for (int x = 6; x <= WIDTH - 7; x++) {
            for (int z = DEPTH - 6; z <= DEPTH - 3; z++) {
                level.setBlock(origin.offset(x, 1, z), polishedTuff, 2);
            }
        }
        level.setBlock(origin.offset(WIDTH / 2, 2, DEPTH - 4), ModBlocks.VAULT.get().defaultBlockState()
                .setValue(VaultBlock.FACING, Direction.SOUTH).setValue(VaultBlock.OMINOUS, true), 2);

        // Normal Vaults
        level.setBlock(origin.offset(1, 1, DEPTH / 2), ModBlocks.VAULT.get().defaultBlockState()
                .setValue(VaultBlock.FACING, Direction.EAST).setValue(VaultBlock.OMINOUS, false), 2);
        level.setBlock(origin.offset(WIDTH - 2, 1, DEPTH / 2), ModBlocks.VAULT.get().defaultBlockState()
                .setValue(VaultBlock.FACING, Direction.WEST).setValue(VaultBlock.OMINOUS, false), 2);

        // Trial Spawners
        placeSpawner(level, origin.offset(WIDTH / 2, 1, DEPTH / 2), "breeze");
        placeSpawner(level, origin.offset(5, 1, 8), "bogged");
        placeSpawner(level, origin.offset(WIDTH - 6, 1, 8), "skeleton");

        // Supply Chest
        BlockPos chestPos = origin.offset(WIDTH / 2, 1, 2);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        BlockEntity be = level.getBlockEntity(chestPos);
        if (be instanceof ChestBlockEntity chest) {
            chest.setItem(0, new ItemStack(ModItems.OMINOUS_BOTTLE.get()));
            chest.setItem(1, new ItemStack(ModItems.WIND_CHARGE.get(), 4));
            chest.setItem(2, new ItemStack(Items.GOLDEN_CARROT, 6));
            chest.setItem(3, new ItemStack(Items.ARROW, 16));
            chest.setItem(4, new ItemStack(Items.TORCH, 12));
        }

        return true;
    }

    /** A feature may only write to its own chunk and the direct neighbours: keep the far wall in there. */
    private static int fit(int coordinate, int size) {
        return (coordinate & ~15) + Math.min(coordinate & 15, 32 - size);
    }

    private void placeSpawner(WorldGenLevel level, BlockPos pos, String kind) {
        level.setBlock(pos, ModBlocks.TRIAL_SPAWNER.get().defaultBlockState(), 2);
        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TrialSpawnerBlockEntity spawner) {
            spawner.setMobKind(kind);
        }
    }
}
