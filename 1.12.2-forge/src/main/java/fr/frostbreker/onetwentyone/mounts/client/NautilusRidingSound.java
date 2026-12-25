package fr.frostbreker.onetwentyone.mounts.client;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.mounts.nautilus.AbstractNautilus;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The water that rushes past the rider of a nautilus. */
@SideOnly(Side.CLIENT)
class NautilusRidingSound extends MovingSound {
    private static final float LOUDNESS = 5.0F;
    /** The game never starts a sound without any volume. */
    private static final float SILENCE = 0.001F;
    private final EntityPlayerSP player;
    private final AbstractNautilus nautilus;

    NautilusRidingSound(EntityPlayerSP player, AbstractNautilus nautilus) {
        super(ModSounds.NAUTILUS_RIDING.get(), nautilus.getSoundCategory());
        this.player = player;
        this.nautilus = nautilus;
        this.attenuationType = AttenuationType.NONE;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = SILENCE;
    }

    @Override
    public void update() {
        if (this.nautilus.isDead || this.player.getRidingEntity() != this.nautilus) {
            this.donePlaying = true;
            return;
        }
        float speed = (float) C.getDeltaMovement(this.nautilus).length();
        this.volume = this.nautilus.isSilent() || speed < 0.01F || !C.isUnderWater(this.nautilus) ? SILENCE : LOUDNESS * MathHelper.clamp(speed, 0.0F, 1.0F);
    }
}
