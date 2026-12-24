package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.copper.client.CopperParticles;
import fr.frostbreker.onetwentyone.copper.client.EndFlash;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public abstract class LevelRendererMixin {
    @Inject(method = "renderEndSky", at = @At("TAIL"))
    private void onetwentyone$drawFlash(MatrixStack pose, CallbackInfo info) {
        EndFlash.render(pose);
    }

    /** The events of version 1.17 that show particles on copper. */
    @Inject(method = "levelEvent", at = @At("TAIL"))
    private void onetwentyone$copperEvent(PlayerEntity player, int event, BlockPos pos, int data, CallbackInfo info) {
        switch (event) {
            case 3002 -> CopperParticles.show(pos, "electric_spark", ParticleTypes.CRIT);
            case 3003 -> {
                CopperParticles.show(pos, "wax_on", ParticleTypes.HAPPY_VILLAGER);
                Minecraft.getInstance().level.playLocalSound(pos, Cliffs.waxOn(), SoundCategory.BLOCKS, 1.0F, 1.0F, false);
            }
            case 3004 -> CopperParticles.show(pos, "wax_off", ParticleTypes.POOF);
            case 3005 -> CopperParticles.show(pos, "scrape", ParticleTypes.CRIT);
            default -> {
            }
        }
    }
}
