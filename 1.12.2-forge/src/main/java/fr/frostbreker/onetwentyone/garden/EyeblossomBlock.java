package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.common.block.LaterPlantBlock;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** A flower that opens at night and closes at dawn, and tells its neighbors. */
public class EyeblossomBlock extends LaterPlantBlock {
    private static final VoxelShape SHAPE = VoxelShape.box(5.0D, 0.0D, 5.0D, 11.0D, 10.0D, 11.0D);
    private final boolean open;

    public EyeblossomBlock(boolean open, Props properties) {
        super(properties);
        this.open = open;
    }

    private static Block flower(boolean open) {
        return (open ? PaleGarden.OPEN_EYEBLOSSOM : PaleGarden.CLOSED_EYEBLOSSOM).get();
    }

    /** True when the flower does not agree with the hour. A world without nights changes nothing. */
    static boolean mustChange(World level, boolean open) {
        return NightTime.hasNights(level) && NightTime.isNight(level) != open;
    }

    static SoundEvent longSound(boolean open) {
        return (open ? ModSounds.EYEBLOSSOM_OPEN_LONG : ModSounds.EYEBLOSSOM_CLOSE_LONG).get();
    }

    static void sendParticle(WorldServer level, BlockPos pos, Random random, boolean open) {
        Vec3d center = C.atCenterOf(pos);
        double distance = 0.5D + random.nextDouble();
        Vec3d target = center.add(new Vec3d(random.nextDouble() - 0.5D, random.nextDouble() + 1.0D, random.nextDouble() - 0.5D).scale(distance));
        C.sendParticles(level, ModParticles.trail(target, open ? Creaking.ORANGE : Creaking.GRAY, (int) (20.0D * distance)), center.x, center.y, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public VoxelShape getShape(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPE;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void randomDisplayTick(IBlockState state, World level, BlockPos pos, Random random) {
        if (this.open && random.nextInt(700) == 0 && level.getBlockState(pos.down()).getBlock() == PaleGarden.PALE_MOSS_BLOCK.get()) {
            level.playSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.EYEBLOSSOM_IDLE.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
    }

    @Override
    public void randomTick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        if (this.change(state, level, pos, random)) {
            level.playSound(null, pos, longSound(!this.open), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public void tick(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        if (this.change(state, level, pos, random)) {
            level.playSound(null, pos, (this.open ? ModSounds.EYEBLOSSOM_CLOSE : ModSounds.EYEBLOSSOM_OPEN).get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    private boolean change(IBlockState state, WorldServer level, BlockPos pos, Random random) {
        if (!mustChange(level, this.open)) {
            return false;
        }
        level.setBlockState(pos, flower(!this.open).getDefaultState(), 3);
        GameEvent.post(level, GameEvent.BLOCK_CHANGE, pos);
        sendParticle(level, pos, random, !this.open);
        for (BlockPos near : BlockPos.getAllInBox(pos.add(-3, -2, -3), pos.add(3, 2, 3))) {
            if (level.getBlockState(near) == state) {
                double distance = Math.sqrt(pos.distanceSq(near));
                level.scheduleUpdate(near, this, MathHelper.getInt(random, (int) (distance * 5.0D), (int) (distance * 10.0D)));
            }
        }
        return true;
    }
}
