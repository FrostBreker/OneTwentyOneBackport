package fr.frostbreker.onetwentyone.ghast.client;

import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.client.audio.TickableSound;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.util.math.MathHelper;

/** The wind in the ears of a rider, louder at speed. */
class GhastRidingSound extends TickableSound {
    private static final float LOUDNESS = 5.0F;
    private final ClientPlayerEntity player;
    private final HappyGhast ghast;

    GhastRidingSound(ClientPlayerEntity player, HappyGhast ghast) {
        super(ModSounds.HAPPY_GHAST_RIDING.get(), ghast.getSoundSource());
        this.player = player;
        this.ghast = ghast;
        this.attenuation = AttenuationType.NONE;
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
        if (this.ghast.removed || this.player.getVehicle() != this.ghast) {
            this.stop();
            return;
        }
        float speed = (float) this.ghast.getDeltaMovement().length();
        this.volume = speed < 0.01F || this.ghast.isUnderWater() ? 0.0F : LOUDNESS * MathHelper.clamp(speed, 0.0F, 1.0F);
    }
}
