package fr.frostbreker.onetwentyone.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.frostbreker.onetwentyone.client.model.Parts;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(ModelPart.class)
public abstract class ModelPartMixin implements Parts {
    @Shadow
    @Final
    private Map<String, ModelPart> children;
    /** How much larger than usual the part is: nothing is 0, so that a part of another mod stays as it was. */
    @Unique
    private float onetwentyone$x;
    @Unique
    private float onetwentyone$y;
    @Unique
    private float onetwentyone$z;
    @Unique
    private boolean onetwentyone$skipDraw;
    @Unique
    private PartPose onetwentyone$firstPose;

    @Override
    public void onetwentyone$grow(float x, float y, float z) {
        this.onetwentyone$x += x;
        this.onetwentyone$y += y;
        this.onetwentyone$z += z;
    }

    @Override
    public void onetwentyone$resetScale() {
        this.onetwentyone$x = 0.0F;
        this.onetwentyone$y = 0.0F;
        this.onetwentyone$z = 0.0F;
    }

    @Override
    public void onetwentyone$setSkipDraw(boolean skip) {
        this.onetwentyone$skipDraw = skip;
    }

    @Override
    public void onetwentyone$setFirstPose(PartPose pose) {
        this.onetwentyone$firstPose = pose;
    }

    @Override
    public PartPose onetwentyone$getFirstPose() {
        return this.onetwentyone$firstPose;
    }

    @Override
    public ModelPart onetwentyone$getChildOrNull(String name) {
        return this.children.get(name);
    }

    @Inject(method = "translateAndRotate", at = @At("TAIL"))
    private void onetwentyone$scale(PoseStack pose, CallbackInfo info) {
        if (this.onetwentyone$x != 0.0F || this.onetwentyone$y != 0.0F || this.onetwentyone$z != 0.0F) {
            pose.scale(1.0F + this.onetwentyone$x, 1.0F + this.onetwentyone$y, 1.0F + this.onetwentyone$z);
        }
    }

    @Inject(method = "compile", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$skip(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha, CallbackInfo info) {
        if (this.onetwentyone$skipDraw) {
            info.cancel();
        }
    }
}
