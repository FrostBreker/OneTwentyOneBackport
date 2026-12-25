package fr.frostbreker.onetwentyone.ghast.client;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.ghast.HappyGhast;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.client.audio.MovingSound;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The wind in the ears of a rider, louder at speed. */
@SideOnly(Side.CLIENT)
class GhastRidingSound extends MovingSound {
    private static final float LOUDNESS = 5.0F;
    /** The game never starts a sound without any volume. */
    private static final float SILENCE = 0.001F;
    private final EntityPlayerSP player;
    private final HappyGhast ghast;

    GhastRidingSound(EntityPlayerSP player, HappyGhast ghast) {
        super(ModSounds.HAPPY_GHAST_RIDING.get(), ghast.getSoundCategory());
        this.player = player;
        this.ghast = ghast;
        this.attenuationType = AttenuationType.NONE;
        this.repeat = true;
        this.repeatDelay = 0;
        this.volume = SILENCE;
    }

    @Override
    public void update() {
        if (this.ghast.isDead || this.player.getRidingEntity() != this.ghast) {
            this.donePlaying = true;
            return;
        }
        float speed = (float) C.getDeltaMovement(this.ghast).length();
        this.volume = this.ghast.isSilent() || speed < 0.01F || C.isUnderWater(this.ghast) ? SILENCE : LOUDNESS * MathHelper.clamp(speed, 0.0F, 1.0F);
    }
}
