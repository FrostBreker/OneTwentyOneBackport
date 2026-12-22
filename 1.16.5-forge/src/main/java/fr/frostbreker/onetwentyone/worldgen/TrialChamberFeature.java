package fr.frostbreker.onetwentyone.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import com.mojang.serialization.Codec;
import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.tileentity.ChestTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Direction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.ISeedReader;
import net.minecraft.world.gen.ChunkGenerator;
import net.minecraft.world.gen.feature.Feature;
import net.minecraft.world.gen.feature.NoFeatureConfig;

import java.util.Random;

/**
 * Procedural underground Trial Chamber hall for 1.16.5 (generates at Y=12..24).
 */
public class TrialChamberFeature extends Feature<NoFeatureConfig> {
    private static final int WIDTH = 19;
    private static final int HEIGHT = 10;
    private static final int DEPTH = 23;

    public TrialChamberFeature(Codec<NoFeatureConfig> codec) {
        super(codec);
    }

    @Override
    public boolean place(ISeedReader level, ChunkGenerator generator, Random random, BlockPos pos, NoFeatureConfig config) {
        if (!BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers")) return false;
        BlockPos origin = new BlockPos(fit(pos.getX(), WIDTH), 12 + random.nextInt(12), fit(pos.getZ(), DEPTH));

        BlockState tuffBricks = ModBlocks.TUFF_BRICKS.get().defaultBlockState();
        BlockState polishedTuff = ModBlocks.POLISHED_TUFF.get().defaultBlockState();
        BlockState chiseledTuff = ModBlocks.CHISELED_TUFF_BRICKS.get().defaultBlockState();
        BlockState waxedCopper = ModBlocks.WAXED_CHISELED_COPPER.get().defaultBlockState();
        BlockState waxedOxidizedCopper = ModBlocks.WAXED_OXIDIZED_CHISELED_COPPER.get().defaultBlockState();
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
                        if (x >= 4 && x <= WIDTH - 5 && z >= 4 && z <= DEPTH - 5) state = tuffBricks;
                    }
                    level.setBlock(origin.offset(x, y, z), state, 2);
                }
            }
        }

        for (int z = 3; z < DEPTH - 2; z += 4) {
            for (int x = 1; x < WIDTH - 1; x++) level.setBlock(origin.offset(x, HEIGHT - 2, z), waxedCopper, 2);
            level.setBlock(origin.offset(4, HEIGHT - 2, z), litBulb, 2);
            level.setBlock(origin.offset(WIDTH / 2, HEIGHT - 2, z), litBulb, 2);
            level.setBlock(origin.offset(WIDTH - 5, HEIGHT - 2, z), litBulb, 2);
        }

        for (int x : new int[]{3, WIDTH - 4}) {
            for (int z : new int[]{4, DEPTH - 5}) {
                for (int y = 1; y < HEIGHT - 1; y++) level.setBlock(origin.offset(x, y, z), chiseledTuff, 2);
                level.setBlock(origin.offset(x, 3, z), copperGrate, 2);
                level.setBlock(origin.offset(x, 5, z), litBulb, 2);
            }
        }

        for (int x = 6; x <= WIDTH - 7; x++) {
            for (int z = DEPTH - 6; z <= DEPTH - 3; z++) level.setBlock(origin.offset(x, 1, z), polishedTuff, 2);
        }
        level.setBlock(origin.offset(WIDTH / 2, 2, DEPTH - 4), ModBlocks.VAULT.get().defaultBlockState()
                .setValue(VaultBlock.FACING, Direction.SOUTH).setValue(VaultBlock.OMINOUS, true), 2);
        level.setBlock(origin.offset(1, 1, DEPTH / 2), ModBlocks.VAULT.get().defaultBlockState()
                .setValue(VaultBlock.FACING, Direction.EAST).setValue(VaultBlock.OMINOUS, false), 2);
        level.setBlock(origin.offset(WIDTH - 2, 1, DEPTH / 2), ModBlocks.VAULT.get().defaultBlockState()
                .setValue(VaultBlock.FACING, Direction.WEST).setValue(VaultBlock.OMINOUS, false), 2);

        placeSpawner(level, origin.offset(WIDTH / 2, 1, DEPTH / 2), "breeze");
        placeSpawner(level, origin.offset(5, 1, 8), "bogged");
        placeSpawner(level, origin.offset(WIDTH - 6, 1, 8), "skeleton");

        BlockPos chestPos = origin.offset(WIDTH / 2, 1, 2);
        level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
        TileEntity te = level.getBlockEntity(chestPos);
        if (te instanceof ChestTileEntity) {
            ChestTileEntity chest = (ChestTileEntity) te;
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

    private void placeSpawner(ISeedReader level, BlockPos pos, String kind) {
        level.setBlock(pos, ModBlocks.TRIAL_SPAWNER.get().defaultBlockState(), 2);
        TileEntity te = level.getBlockEntity(pos);
        if (te instanceof TrialSpawnerBlockEntity) {
            ((TrialSpawnerBlockEntity) te).setMobKind(kind);
        }
    }
}
