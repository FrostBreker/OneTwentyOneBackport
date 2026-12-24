package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.FlowerBlock;
import net.minecraft.entity.Entity;
import net.minecraft.entity.passive.BeeEntity;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.server.ServerWorld;

import java.util.Random;

/** A flower that opens at night and closes at dawn, and tells its neighbors. The open one poisons the bees. */
public class EyeblossomBlock extends FlowerBlock {
    private final boolean open;

    public EyeblossomBlock(boolean open, Properties properties) {
        super(open ? Effects.BLINDNESS : Effects.CONFUSION, (open ? 11 : 7) * 20, properties);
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

    static void sendParticle(ServerWorld level, BlockPos pos, Random random, boolean open) {
        Vector3d center = Vector3d.atCenterOf(pos);
        double distance = 0.5D + random.nextDouble();
        Vector3d target = center.add(new Vector3d(random.nextDouble() - 0.5D, random.nextDouble() + 1.0D, random.nextDouble() - 0.5D).scale(distance));
        level.sendParticles(new TrailParticleOption(target, open ? Creaking.ORANGE : Creaking.GRAY, (int) (20.0D * distance)), center.x, center.y, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public void animateTick(BlockState state, World level, BlockPos pos, Random random) {
        if (this.open && random.nextInt(700) == 0 && level.getBlockState(pos.below()).is(PaleGarden.PALE_MOSS_BLOCK.get())) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.EYEBLOSSOM_IDLE.get(), SoundCategory.AMBIENT, 1.0F, 1.0F, false);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (this.change(state, level, pos, random)) {
            level.playSound(null, pos, longSound(!this.open), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public void tick(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (this.change(state, level, pos, random)) {
            level.playSound(null, pos, (this.open ? ModSounds.EYEBLOSSOM_CLOSE : ModSounds.EYEBLOSSOM_OPEN).get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        }
    }

    private boolean change(BlockState state, ServerWorld level, BlockPos pos, Random random) {
        if (!mustChange(level, this.open)) {
            return false;
        }
        level.setBlock(pos, flower(!this.open).defaultBlockState(), 3);
        GameEvent.post(level, GameEvent.BLOCK_CHANGE, pos);
        sendParticle(level, pos, random, !this.open);
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-3, -2, -3), pos.offset(3, 2, 3))) {
            if (level.getBlockState(near) == state) {
                double distance = Math.sqrt(pos.distSqr(near));
                Later.scheduleTick(level, near.immutable(), this, MathHelper.nextInt(random, (int) (distance * 5.0D), (int) (distance * 10.0D)));
            }
        }
        return true;
    }

    @Override
    public void entityInside(BlockState state, World level, BlockPos pos, Entity entity) {
        if (this.open && !level.isClientSide && level.getDifficulty() != Difficulty.PEACEFUL && entity instanceof BeeEntity bee && !bee.hasEffect(Effects.POISON)) {
            bee.addEffect(new EffectInstance(Effects.POISON, 25));
        }
    }
}
