package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.util.Mth;

/** The water that rushes past the rider of a nautilus. */
class NautilusRidingSound extends AbstractTickableSoundInstance {
    private static final float LOUDNESS = 5.0F;
    private final LocalPlayer player;
    private final AbstractNautilus nautilus;

    NautilusRidingSound(LocalPlayer player, AbstractNautilus nautilus) {
        super(ModSounds.NAUTILUS_RIDING.get(), nautilus.getSoundSource(), SoundInstance.createUnseededRandom());
        this.player = player;
        this.nautilus = nautilus;
        this.attenuation = Attenuation.NONE;
        this.looping = true;
        this.delay = 0;
        this.volume = 0.0F;
    }

    @Override
    public boolean canPlaySound() {
        return !this.nautilus.isSilent();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (this.nautilus.isRemoved() || this.player.getVehicle() != this.nautilus) {
            this.stop();
            return;
        }
        float speed = (float) this.nautilus.getDeltaMovement().length();
        this.volume = speed < 0.01F || !this.nautilus.isUnderWater() ? 0.0F : LOUDNESS * Mth.clamp(speed, 0.0F, 1.0F);
    }
}
