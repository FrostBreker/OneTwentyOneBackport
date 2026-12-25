package fr.frostbreker.onetwentyone.garden.sign;

import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Random;

/** The pale oak signs on the ground and on a wall. */
public final class PaleOakSignBlock {
    private PaleOakSignBlock() {
    }

    /** Known as a class of its own so that the renderer uses the texture of the wood. */
    public static class SignTile extends TileEntitySign {
    }

    private static void setUp(Block block, Props properties) {
        properties.apply(block);
    }

    public static class Standing extends BlockStandingSign {
        public Standing(Props properties) {
            setUp(this, properties);
            this.setSoundType(properties.sound);
            this.disableStats();
        }

        @Override
        public TileEntity createNewTileEntity(World level, int meta) {
            return new SignTile();
        }

        @Override
        public Item getItemDropped(IBlockState state, Random random, int fortune) {
            return PaleGarden.PALE_OAK_SIGN_ITEM.get();
        }

        @Override
        public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
            return new ItemStack(PaleGarden.PALE_OAK_SIGN_ITEM.get());
        }
    }

    public static class Wall extends BlockWallSign {
        public Wall(Props properties) {
            setUp(this, properties);
            this.setSoundType(properties.sound);
            this.disableStats();
        }

        @Override
        public TileEntity createNewTileEntity(World level, int meta) {
            return new SignTile();
        }

        @Override
        public Item getItemDropped(IBlockState state, Random random, int fortune) {
            return PaleGarden.PALE_OAK_SIGN_ITEM.get();
        }

        @Override
        public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
            return new ItemStack(PaleGarden.PALE_OAK_SIGN_ITEM.get());
        }
    }
}
