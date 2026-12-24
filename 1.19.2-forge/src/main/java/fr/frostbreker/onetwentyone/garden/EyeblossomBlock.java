package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Bee;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

/** A flower that opens at night and closes at dawn, and tells its neighbors. The open one poisons the bees. */
public class EyeblossomBlock extends FlowerBlock {
    private final boolean open;

    public EyeblossomBlock(boolean open, Properties properties) {
        super(() -> open ? MobEffects.BLINDNESS : MobEffects.CONFUSION, (open ? 11 : 7) * 20, properties);
        this.open = open;
    }

    private static Block flower(boolean open) {
        return (open ? PaleGarden.OPEN_EYEBLOSSOM : PaleGarden.CLOSED_EYEBLOSSOM).get();
    }

    /** True when the flower does not agree with the hour. A world without nights changes nothing. */
    static boolean mustChange(Level level, boolean open) {
        return NightTime.hasNights(level) && NightTime.isNight(level) != open;
    }

    static SoundEvent longSound(boolean open) {
        return (open ? ModSounds.EYEBLOSSOM_OPEN_LONG : ModSounds.EYEBLOSSOM_CLOSE_LONG).get();
    }

    static void sendParticle(ServerLevel level, BlockPos pos, RandomSource random, boolean open) {
        Vec3 center = Vec3.atCenterOf(pos);
        double distance = 0.5D + random.nextDouble();
        Vec3 target = center.add(new Vec3(random.nextDouble() - 0.5D, random.nextDouble() + 1.0D, random.nextDouble() - 0.5D).scale(distance));
        level.sendParticles(new TrailParticleOption(target, open ? Creaking.ORANGE : Creaking.GRAY, (int) (20.0D * distance)), center.x, center.y, center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (this.open && random.nextInt(700) == 0 && level.getBlockState(pos.below()).is(PaleGarden.PALE_MOSS_BLOCK.get())) {
            level.playLocalSound(pos.getX(), pos.getY(), pos.getZ(), ModSounds.EYEBLOSSOM_IDLE.get(), SoundSource.AMBIENT, 1.0F, 1.0F, false);
        }
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (this.change(state, level, pos, random)) {
            level.playSound(null, pos, longSound(!this.open), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (this.change(state, level, pos, random)) {
            level.playSound(null, pos, (this.open ? ModSounds.EYEBLOSSOM_CLOSE : ModSounds.EYEBLOSSOM_OPEN).get(), SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    private boolean change(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!mustChange(level, this.open)) {
            return false;
        }
        level.setBlock(pos, flower(!this.open).defaultBlockState(), 3);
        level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(state));
        sendParticle(level, pos, random, !this.open);
        for (BlockPos near : BlockPos.betweenClosed(pos.offset(-3, -2, -3), pos.offset(3, 2, 3))) {
            if (level.getBlockState(near) == state) {
                double distance = Math.sqrt(pos.distSqr(near));
                level.scheduleTick(near.immutable(), this, Mth.nextInt(random, (int) (distance * 5.0D), (int) (distance * 10.0D)));
            }
        }
        return true;
    }

    @Override
    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (this.open && !level.isClientSide && level.getDifficulty() != Difficulty.PEACEFUL && entity instanceof Bee bee && !bee.hasEffect(MobEffects.POISON)) {
            bee.addEffect(new MobEffectInstance(MobEffects.POISON, 25));
        }
    }
}
