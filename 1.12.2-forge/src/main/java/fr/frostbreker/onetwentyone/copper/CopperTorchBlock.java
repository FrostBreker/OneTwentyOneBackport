package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ParticleTypes;
import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.block.BlockTorch;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** Green flame. */
public class CopperTorchBlock extends BlockTorch {
    public CopperTorchBlock() {
        this.setHardness(0.0F);
        this.setLightLevel(14.0F / 15.0F);
        this.setSoundType(SoundType.WOOD);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        EnumFacing facing = state.getValue(FACING);
        double x = pos.getX() + 0.5D;
        double y = pos.getY() + 0.7D;
        double z = pos.getZ() + 0.5D;
        if (facing.getAxis().isHorizontal()) {
            x -= 0.27D * facing.getXOffset();
            y += 0.22D;
            z -= 0.27D * facing.getZOffset();
        }
        C.addParticle(level, ParticleTypes.SMOKE, x, y, z, 0.0D, 0.0D, 0.0D);
        C.addParticle(level, ModParticles.COPPER_FIRE_FLAME, x, y, z, 0.0D, 0.0D, 0.0D);
    }
}
