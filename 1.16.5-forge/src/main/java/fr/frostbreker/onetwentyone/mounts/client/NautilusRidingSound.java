package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.client.audio.TickableSound;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;

/** The water that rushes past the rider of a nautilus. */
class NautilusRidingSound extends TickableSound {
    private static final float LOUDNESS = 5.0F;
    private final ClientPlayerEntity player;
    private final AbstractNautilus nautilus;

    NautilusRidingSound(ClientPlayerEntity player, AbstractNautilus nautilus) {
        super(ModSounds.NAUTILUS_RIDING.get(), nautilus.getSoundSource());
        this.player = player;
        this.nautilus = nautilus;
        this.attenuation = AttenuationType.NONE;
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
        if (this.nautilus.removed || this.player.getVehicle() != this.nautilus) {
            this.stop();
            return;
        }
        float speed = (float) this.nautilus.getDeltaMovement().length();
        this.volume = speed < 0.01F || !this.nautilus.isUnderWater() ? 0.0F : LOUDNESS * MathHelper.clamp(speed, 0.0F, 1.0F);
    }
}
