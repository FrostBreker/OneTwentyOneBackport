package fr.frostbreker.onetwentyone.ghast.client;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.util.Mth;

/** The wind in the ears of a rider, louder at speed. */
class GhastRidingSound extends AbstractTickableSoundInstance {
    private static final float LOUDNESS = 5.0F;
    private final LocalPlayer player;
    private final HappyGhast ghast;

    GhastRidingSound(LocalPlayer player, HappyGhast ghast) {
        super(ModSounds.HAPPY_GHAST_RIDING.get(), ghast.getSoundSource(), SoundInstance.createUnseededRandom());
        this.player = player;
        this.ghast = ghast;
        this.attenuation = Attenuation.NONE;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
    }

    @Override
    public boolean canPlaySound() {
        return !this.ghast.isSilent();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.ghast.isRemoved() || this.player.getVehicle() != this.ghast) {
            this.stop();
            return;
        }
        float speed = (float) this.ghast.getDeltaMovement().length();
        this.volume = speed < 0.01F || this.ghast.isUnderWater() ? 0.0F : LOUDNESS * Mth.clamp(speed, 0.0F, 1.0F);
    }
}
