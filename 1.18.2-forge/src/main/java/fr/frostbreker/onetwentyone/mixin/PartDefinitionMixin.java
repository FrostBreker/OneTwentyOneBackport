package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.client.model.Parts;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Each part of a model remembers the pose it was made with. */
@Mixin(PartDefinition.class)
public abstract class PartDefinitionMixin {
    @Shadow
    @Final
    private PartPose partPose;

    @Inject(method = "bake", at = @At("RETURN"))
    private void onetwentyone$remember(int width, int height, CallbackInfoReturnable<ModelPart> info) {
        Parts.of(info.getReturnValue()).onetwentyone$setFirstPose(this.partPose);
    }
}
