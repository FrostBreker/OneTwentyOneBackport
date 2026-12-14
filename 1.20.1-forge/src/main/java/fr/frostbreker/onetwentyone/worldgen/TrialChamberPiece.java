package fr.frostbreker.onetwentyone.worldgen;

import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.block.VaultBlock;
import fr.frostbreker.onetwentyone.block.entity.TrialSpawnerBlockEntity;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModStructures;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;

/**
 * Procedural underground Trial Chamber hall: Tuff Bricks, Copper Bulbs, Copper Grates,
 * Trial Spawners (Breeze, Bogged, Skeleton), Normal Vaults, and an Ominous Vault.
 */
public class TrialChamberPiece extends StructurePiece {
    private static final int WIDTH = 19;
    private static final int HEIGHT = 10;
    private static final int DEPTH = 23;

    public TrialChamberPiece(int x, int y, int z) {
        super(ModStructures.TRIAL_CHAMBER_PIECE.get(), 0,
                new BoundingBox(x, y, z, x + WIDTH - 1, y + HEIGHT - 1, z + DEPTH - 1));
        this.setOrientation(Direction.NORTH);
    }

    public TrialChamberPiece(StructurePieceSerializationContext context, CompoundTag tag) {
        super(ModStructures.TRIAL_CHAMBER_PIECE.get(), tag);
    }

    @Override
    protected void addAdditionalSaveData(StructurePieceSerializationContext context, CompoundTag tag) {
    }

    @Override
    public void postProcess(WorldGenLevel level, StructureManager structureManager, ChunkGenerator generator,
                            RandomSource random, BoundingBox box, ChunkPos chunkPos, BlockPos pos) {
        BlockState tuffBricks = ModBlocks.TUFF_BRICKS.get().defaultBlockState();
        BlockState polishedTuff = ModBlocks.POLISHED_TUFF.get().defaultBlockState();
        BlockState chiseledTuff = ModBlocks.CHISELED_TUFF_BRICKS.get().defaultBlockState();
        BlockState waxedCopper = Blocks.WAXED_COPPER_BLOCK.defaultBlockState();
        BlockState waxedOxidizedCopper = Blocks.WAXED_OXIDIZED_COPPER.defaultBlockState();
        BlockState copperGrate = ModBlocks.WAXED_COPPER_GRATE.get().defaultBlockState();
        BlockState litBulb = ModBlocks.WAXED_COPPER_BULB.get().defaultBlockState().setValue(CopperBulbBlock.LIT, true);
        BlockState air = Blocks.AIR.defaultBlockState();

        // Hollow out chamber shell
        this.generateBox(level, box, 0, 0, 0, WIDTH - 1, HEIGHT - 1, DEPTH - 1, tuffBricks, air, false);

        // Floor pattern (polished tuff + waxed copper trim)
        this.generateBox(level, box, 1, 0, 1, WIDTH - 2, 0, DEPTH - 2, polishedTuff, polishedTuff, false);
        this.generateBox(level, box, 3, 0, 3, WIDTH - 4, 0, DEPTH - 4, waxedOxidizedCopper, waxedOxidizedCopper, false);
        this.generateBox(level, box, 4, 0, 4, WIDTH - 5, 0, DEPTH - 5, tuffBricks, tuffBricks, false);

        // Ceiling ribs & Copper Bulbs
        for (int z = 3; z < DEPTH - 2; z += 4) {
            this.generateBox(level, box, 1, HEIGHT - 2, z, WIDTH - 2, HEIGHT - 2, z, waxedCopper, waxedCopper, false);
            this.placeBlock(level, litBulb, 4, HEIGHT - 2, z, box);
            this.placeBlock(level, litBulb, WIDTH / 2, HEIGHT - 2, z, box);
            this.placeBlock(level, litBulb, WIDTH - 5, HEIGHT - 2, z, box);
        }

        // Four corner pillars with Chiseled Tuff & Copper Grates
        int[] px = {3, WIDTH - 4};
        int[] pz = {4, DEPTH - 5};
        for (int x : px) {
            for (int z : pz) {
                this.generateBox(level, box, x, 1, z, x, HEIGHT - 2, z, chiseledTuff, chiseledTuff, false);
                this.placeBlock(level, copperGrate, x, 3, z, box);
                this.placeBlock(level, litBulb, x, 5, z, box);
            }
        }

        // Raised back dais for the Ominous Vault
        this.generateBox(level, box, 6, 1, DEPTH - 6, WIDTH - 7, 1, DEPTH - 3, polishedTuff, polishedTuff, false);
        this.placeBlock(level, ModBlocks.VAULT.get().defaultBlockState()
                .setValue(VaultBlock.FACING, Direction.SOUTH)
                .setValue(VaultBlock.OMINOUS, true), WIDTH / 2, 2, DEPTH - 4, box);

        // Side Normal Vaults
        this.placeBlock(level, ModBlocks.VAULT.get().defaultBlockState()
                .setValue(VaultBlock.FACING, Direction.EAST)
                .setValue(VaultBlock.OMINOUS, false), 1, 1, DEPTH / 2, box);
        this.placeBlock(level, ModBlocks.VAULT.get().defaultBlockState()
                .setValue(VaultBlock.FACING, Direction.WEST)
                .setValue(VaultBlock.OMINOUS, false), WIDTH - 2, 1, DEPTH / 2, box);

        // Trial Spawners: Breeze (center), Bogged (left), Skeleton (right)
        placeTrialSpawner(level, box, WIDTH / 2, 1, DEPTH / 2, "breeze");
        placeTrialSpawner(level, box, 5, 1, 8, "bogged");
        placeTrialSpawner(level, box, WIDTH - 6, 1, 8, "skeleton");

        // Supply chest near entrance with an Ominous Bottle & supplies
        BlockPos chestPos = this.getWorldPos(WIDTH / 2, 1, 2);
        if (box.isInside(chestPos)) {
            level.setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 2);
            BlockEntity be = level.getBlockEntity(chestPos);
            if (be instanceof ChestBlockEntity chest) {
                chest.setItem(0, new ItemStack(ModItems.OMINOUS_BOTTLE.get()));
                chest.setItem(1, new ItemStack(ModItems.WIND_CHARGE.get(), 4));
                chest.setItem(2, new ItemStack(Items.GOLDEN_CARROT, 6));
                chest.setItem(3, new ItemStack(Items.ARROW, 16));
                chest.setItem(4, new ItemStack(Items.TORCH, 12));
            }
        }
    }

    private void placeTrialSpawner(WorldGenLevel level, BoundingBox box, int x, int y, int z, String mobKind) {
        BlockPos worldPos = this.getWorldPos(x, y, z);
        if (box.isInside(worldPos)) {
            level.setBlock(worldPos, ModBlocks.TRIAL_SPAWNER.get().defaultBlockState(), 2);
            BlockEntity be = level.getBlockEntity(worldPos);
            if (be instanceof TrialSpawnerBlockEntity spawner) {
                spawner.setMobKind(mobKind);
            }
        }
    }
}
