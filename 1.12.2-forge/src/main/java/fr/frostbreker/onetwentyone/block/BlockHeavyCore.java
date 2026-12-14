package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class BlockHeavyCore extends Block {
    private static final AxisAlignedBB SHAPE = new AxisAlignedBB(0.25, 0.0, 0.25, 0.75, 0.5, 0.75);

    public BlockHeavyCore() {
        super(Material.IRON);
        this.setRegistryName(OneTwentyOneMod.id("heavy_core"));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + ".heavy_core");
        this.setCreativeTab(OneTwentyOneMod.TAB);
        this.setHardness(10.0F);
        this.setResistance(1200.0F);
        this.setSoundType(SoundType.ANVIL);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) { return SHAPE; }
    @Override
    public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override
    public boolean isFullCube(IBlockState state) { return false; }
}
