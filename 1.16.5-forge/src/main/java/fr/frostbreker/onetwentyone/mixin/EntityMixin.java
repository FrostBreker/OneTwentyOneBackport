package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.spear.MovingEntity;
import fr.frostbreker.onetwentyone.rule.WorldRules;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers the way made in the last tick, on which the blows of the spears depend, and keeps the way to the Nether closed where a game rule says so. */
@Mixin(Entity.class)
public abstract class EntityMixin implements MovingEntity {
    @Unique
    private Vector3d onetwentyone$lastPlace;
    @Unique
    private Vector3d onetwentyone$speed;

    @Shadow
    public abstract Vector3d position();

    @Shadow
    public World level;

    @Inject(method = "baseTick", at = @At("HEAD"))
    private void onetwentyone$measureSpeed(CallbackInfo info) {
        Vector3d now = this.position();
        this.onetwentyone$speed = this.onetwentyone$lastPlace == null ? Vector3d.ZERO : now.subtract(this.onetwentyone$lastPlace);
        this.onetwentyone$lastPlace = now;
    }

    @Redirect(method = "handleNetherPortal", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;isNetherEnabled()Z"))
    private boolean onetwentyone$netherRule(MinecraftServer server) {
        return server.isNetherEnabled() && (this.level.dimension() == World.NETHER || WorldRules.allows(this.level, WorldRules.ALLOW_NETHER));
    }

    @Override
    public Vector3d onetwentyone$getSpeed() {
        return this.onetwentyone$speed == null ? Vector3d.ZERO : this.onetwentyone$speed;
    }
}
