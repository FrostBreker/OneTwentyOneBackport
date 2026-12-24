package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.mounts.spear.MovingEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Remembers the way made in the last tick, on which the blows of the spears depend. */
@Mixin(Entity.class)
public abstract class EntityMixin implements MovingEntity {
    @Unique
    private Vec3 onetwentyone$lastPlace;
    @Unique
    private Vec3 onetwentyone$speed;

    @Shadow
    public abstract Vec3 position();

    @Inject(method = "baseTick", at = @At("HEAD"))
    private void onetwentyone$measureSpeed(CallbackInfo info) {
        Vec3 now = this.position();
        this.onetwentyone$speed = this.onetwentyone$lastPlace == null ? Vec3.ZERO : now.subtract(this.onetwentyone$lastPlace);
        this.onetwentyone$lastPlace = now;
    }

    @Override
    public Vec3 onetwentyone$getSpeed() {
        return this.onetwentyone$speed == null ? Vec3.ZERO : this.onetwentyone$speed;
    }
}
