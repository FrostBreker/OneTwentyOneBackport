package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.block.SoundType;
import net.minecraft.util.SoundEvent;

import java.util.function.Supplier;

/** Sounds of a block that are only looked up when they are played. */
public class ForgeSoundType extends SoundType {
    private final Supplier<SoundEvent> breaking;
    private final Supplier<SoundEvent> step;
    private final Supplier<SoundEvent> place;
    private final Supplier<SoundEvent> hit;
    private final Supplier<SoundEvent> fall;

    public ForgeSoundType(float volume, float pitch, Supplier<SoundEvent> breaking, Supplier<SoundEvent> step, Supplier<SoundEvent> place,
                          Supplier<SoundEvent> hit, Supplier<SoundEvent> fall) {
        super(volume, pitch, null, null, null, null, null);
        this.breaking = breaking;
        this.step = step;
        this.place = place;
        this.hit = hit;
        this.fall = fall;
    }

    @Override
    public SoundEvent getBreakSound() {
        return this.breaking.get();
    }

    @Override
    public SoundEvent getStepSound() {
        return this.step.get();
    }

    @Override
    public SoundEvent getPlaceSound() {
        return this.place.get();
    }

    @Override
    public SoundEvent getHitSound() {
        return this.hit.get();
    }

    @Override
    public SoundEvent getFallSound() {
        return this.fall.get();
    }
}
