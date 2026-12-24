package fr.frostbreker.onetwentyone.compat.model;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import fr.frostbreker.onetwentyone.client.model.Parts;
import net.minecraft.client.renderer.model.ModelRenderer;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Stream;

/** A model part that knows its children by name and its first pose, and that can grow, like the ones of later versions. */
public final class ModelPart extends ModelRenderer implements Parts {
    private final PartPose first;
    private final Map<String, ModelPart> named = new LinkedHashMap<>();
    /** How much larger than usual the part is. */
    private float growX;
    private float growY;
    private float growZ;
    private boolean skipDraw;

    ModelPart(int texWidth, int texHeight, PartPose first) {
        super(texWidth, texHeight, 0, 0);
        this.first = first;
        this.loadPose(first);
    }

    void addNamedChild(String name, ModelPart child) {
        this.named.put(name, child);
        this.addChild(child);
    }

    public ModelPart getChild(String name) {
        ModelPart child = this.named.get(name);
        if (child == null) {
            throw new IllegalArgumentException("Can't find part " + name);
        }
        return child;
    }

    public Stream<ModelPart> getAllParts() {
        return Stream.concat(Stream.of(this), this.named.values().stream().flatMap(ModelPart::getAllParts));
    }

    public void loadPose(PartPose pose) {
        this.x = pose.x;
        this.y = pose.y;
        this.z = pose.z;
        this.xRot = pose.xRot;
        this.yRot = pose.yRot;
        this.zRot = pose.zRot;
    }

    @Override
    public void onetwentyone$grow(float x, float y, float z) {
        this.growX += x;
        this.growY += y;
        this.growZ += z;
    }

    @Override
    public void onetwentyone$resetScale() {
        this.growX = 0.0F;
        this.growY = 0.0F;
        this.growZ = 0.0F;
    }

    @Override
    public void onetwentyone$setSkipDraw(boolean skip) {
        this.skipDraw = skip;
    }

    @Override
    public PartPose onetwentyone$getFirstPose() {
        return this.first;
    }

    @Override
    public ModelPart onetwentyone$getChildOrNull(String name) {
        return this.named.get(name);
    }

    @Override
    public void translateAndRotate(MatrixStack stack) {
        super.translateAndRotate(stack);
        if (this.growX != 0.0F || this.growY != 0.0F || this.growZ != 0.0F) {
            stack.scale(1.0F + this.growX, 1.0F + this.growY, 1.0F + this.growZ);
        }
    }

    @Override
    public void render(MatrixStack stack, IVertexBuilder buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        if (!this.skipDraw) {
            super.render(stack, buffer, light, overlay, red, green, blue, alpha);
        } else if (this.visible) {
            stack.pushPose();
            this.translateAndRotate(stack);
            this.named.values().forEach(part -> part.render(stack, buffer, light, overlay, red, green, blue, alpha));
            stack.popPose();
        }
    }
}
