package fr.frostbreker.onetwentyone.worldgen;

import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.block.BlockCopperBulb;
import fr.frostbreker.onetwentyone.block.BlockVault;
import fr.frostbreker.onetwentyone.block.tile.TileEntityTrialSpawner;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.IChunkGenerator;
import net.minecraftforge.fml.common.IWorldGenerator;

import java.util.Random;

public class TrialChamberWorldGen implements IWorldGenerator {
    private static final int WIDTH = 19, HEIGHT = 10, DEPTH = 23;

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkGenerator chunkGenerator, IChunkProvider chunkProvider) {
        if (world.provider.getDimension() != 0) return;
        if (!BackportCapabilities.isFeatureEnabled("onetwentyone:trial_chambers")) return;
        if (random.nextInt(180) != 0) return;

        BlockPos origin = new BlockPos(chunkX * 16 + 2, 12 + random.nextInt(12), chunkZ * 16 + 2);
        IBlockState tuffBricks = ModBlocks.TUFF_BRICKS.getDefaultState();
        IBlockState polishedTuff = ModBlocks.POLISHED_TUFF.getDefaultState();
        IBlockState chiseledTuff = ModBlocks.CHISELED_TUFF_BRICKS.getDefaultState();
        IBlockState waxedCopper = ModBlocks.WAXED_CHISELED_COPPER.getDefaultState();
        IBlockState waxedOxCopper = ModBlocks.WAXED_OXIDIZED_CHISELED_COPPER.getDefaultState();
        IBlockState copperGrate = ModBlocks.WAXED_COPPER_GRATE.getDefaultState();
        IBlockState litBulb = ModBlocks.WAXED_COPPER_BULB.getDefaultState().withProperty(BlockCopperBulb.LIT, true);
        IBlockState air = Blocks.AIR.getDefaultState();

        for (int x = 0; x < WIDTH; x++) {
            for (int y = 0; y < HEIGHT; y++) {
                for (int z = 0; z < DEPTH; z++) {
                    boolean shell = x == 0 || x == WIDTH - 1 || y == 0 || y == HEIGHT - 1 || z == 0 || z == DEPTH - 1;
                    IBlockState st = shell ? tuffBricks : air;
                    if (y == 0 && x > 0 && x < WIDTH - 1 && z > 0 && z < DEPTH - 1) {
                        st = (x >= 3 && x <= WIDTH - 4 && z >= 3 && z <= DEPTH - 4) ? waxedOxCopper : polishedTuff;
                        if (x >= 4 && x <= WIDTH - 5 && z >= 4 && z <= DEPTH - 5) st = tuffBricks;
                    }
                    world.setBlockState(origin.add(x, y, z), st, 2);
                }
            }
        }

        for (int z = 3; z < DEPTH - 2; z += 4) {
            for (int x = 1; x < WIDTH - 1; x++) world.setBlockState(origin.add(x, HEIGHT - 2, z), waxedCopper, 2);
            world.setBlockState(origin.add(4, HEIGHT - 2, z), litBulb, 2);
            world.setBlockState(origin.add(WIDTH / 2, HEIGHT - 2, z), litBulb, 2);
            world.setBlockState(origin.add(WIDTH - 5, HEIGHT - 2, z), litBulb, 2);
        }

        for (int x : new int[]{3, WIDTH - 4}) {
            for (int z : new int[]{4, DEPTH - 5}) {
                for (int y = 1; y < HEIGHT - 1; y++) world.setBlockState(origin.add(x, y, z), chiseledTuff, 2);
                world.setBlockState(origin.add(x, 3, z), copperGrate, 2);
                world.setBlockState(origin.add(x, 5, z), litBulb, 2);
            }
        }

        for (int x = 6; x <= WIDTH - 7; x++) {
            for (int z = DEPTH - 6; z <= DEPTH - 3; z++) world.setBlockState(origin.add(x, 1, z), polishedTuff, 2);
        }
        world.setBlockState(origin.add(WIDTH / 2, 2, DEPTH - 4), ModBlocks.VAULT.getDefaultState()
                .withProperty(BlockVault.FACING, EnumFacing.SOUTH).withProperty(BlockVault.OMINOUS, true), 2);
        world.setBlockState(origin.add(1, 1, DEPTH / 2), ModBlocks.VAULT.getDefaultState()
                .withProperty(BlockVault.FACING, EnumFacing.EAST).withProperty(BlockVault.OMINOUS, false), 2);
        world.setBlockState(origin.add(WIDTH - 2, 1, DEPTH / 2), ModBlocks.VAULT.getDefaultState()
                .withProperty(BlockVault.FACING, EnumFacing.WEST).withProperty(BlockVault.OMINOUS, false), 2);

        placeSpawner(world, origin.add(WIDTH / 2, 1, DEPTH / 2), "breeze");
        placeSpawner(world, origin.add(5, 1, 8), "bogged");
        placeSpawner(world, origin.add(WIDTH - 6, 1, 8), "skeleton");

        BlockPos chestPos = origin.add(WIDTH / 2, 1, 2);
        world.setBlockState(chestPos, Blocks.CHEST.getDefaultState(), 2);
        TileEntity te = world.getTileEntity(chestPos);
        if (te instanceof TileEntityChest) {
            TileEntityChest c = (TileEntityChest) te;
            c.setInventorySlotContents(0, new ItemStack(ModItems.OMINOUS_BOTTLE));
            c.setInventorySlotContents(1, new ItemStack(ModItems.WIND_CHARGE, 4));
            c.setInventorySlotContents(2, new ItemStack(Items.GOLDEN_CARROT, 6));
            c.setInventorySlotContents(3, new ItemStack(Items.ARROW, 16));
            c.setInventorySlotContents(4, new ItemStack(Blocks.TORCH, 12));
        }
    }

    private void placeSpawner(World world, BlockPos pos, String kind) {
        world.setBlockState(pos, ModBlocks.TRIAL_SPAWNER.getDefaultState(), 2);
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof TileEntityTrialSpawner) ((TileEntityTrialSpawner) te).setMobKind(kind);
    }
}
