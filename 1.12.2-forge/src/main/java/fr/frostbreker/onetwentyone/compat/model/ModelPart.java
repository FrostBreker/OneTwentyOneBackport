package fr.frostbreker.onetwentyone.compat.model;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.stream.Stream;

/** A model part that knows its children by name and its first pose, and that can grow, like the ones of later versions. */
@SideOnly(Side.CLIENT)
public final class ModelPart extends ModelRenderer {
    private static final ModelBase OWNER = new ModelBase() {
    };
    private final PartPose first;
    private final Map<String, ModelPart> named = new LinkedHashMap<>();
    /** How much larger than usual the part is. */
    private float growX;
    private float growY;
    private float growZ;
    private boolean skipDraw;

    ModelPart(int texWidth, int texHeight, PartPose first) {
        super(OWNER, 0, 0);
        this.setTextureSize(texWidth, texHeight);
        this.first = first;
        this.loadPose(first);
    }

    /** One box, with its own place in the texture. */
    void box(float[] b) {
        this.setTextureOffset((int) b[0], (int) b[1]);
        this.cubeList.add(new ModelBox(this, (int) b[0], (int) b[1], b[2], b[3], b[4], (int) b[5], (int) b[6], (int) b[7], b[8], b[9] != 0.0F));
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

    public @Nullable ModelPart getChildOrNull(String name) {
        return this.named.get(name);
    }

    /** A direct child, or an empty part: a part that hangs from another part is drawn with its parent. */
    public ModelPart childOrEmpty(String name) {
        ModelPart child = this.named.get(name);
        return child != null ? child : new ModelPart(64, 64, PartPose.ZERO);
    }

    /** The first part with this name in the whole tree. */
    public @Nullable ModelPart find(String name) {
        if (name.equals("root")) {
            return this;
        }
        return this.getAllParts().map(part -> part.named.get(name)).filter(Objects::nonNull).findFirst().orElse(null);
    }

    public Stream<ModelPart> getAllParts() {
        return Stream.concat(Stream.of(this), this.named.values().stream().flatMap(ModelPart::getAllParts));
    }

    public void forEachPart(Consumer<ModelPart> action) {
        action.accept(this);
        this.named.values().forEach(part -> part.forEachPart(action));
    }

    public PartPose restPose() {
        return this.first;
    }

    public void resetPose() {
        this.loadPose(this.first);
        this.growX = 0.0F;
        this.growY = 0.0F;
        this.growZ = 0.0F;
    }

    /** Puts every part of the tree back to its first pose. */
    public void resetAll() {
        this.forEachPart(ModelPart::resetPose);
    }

    public void loadPose(PartPose pose) {
        this.setRotationPoint(pose.x, pose.y, pose.z);
        this.rotateAngleX = pose.xRot;
        this.rotateAngleY = pose.yRot;
        this.rotateAngleZ = pose.zRot;
    }

    public void copyFrom(ModelRenderer other) {
        ModelBase.copyModelAngles(other, this);
    }

    public void grow(float x, float y, float z) {
        this.growX += x;
        this.growY += y;
        this.growZ += z;
    }

    /** Leaves out the boxes of this part, but not its children. */
    public void setSkipDraw(boolean skip) {
        this.skipDraw = skip;
    }

    /** Moves what is drawn next to the place of this part. */
    public void moveTo(float scale) {
        this.postRender(scale);
        if (this.growX != 0.0F || this.growY != 0.0F || this.growZ != 0.0F) {
            GlStateManager.scale(1.0F + this.growX, 1.0F + this.growY, 1.0F + this.growZ);
        }
    }

    @Override
    public void render(float scale) {
        if (this.isHidden || !this.showModel) {
            return;
        }
        if (this.growX == 0.0F && this.growY == 0.0F && this.growZ == 0.0F && !this.skipDraw) {
            super.render(scale);
            return;
        }
        GlStateManager.pushMatrix();
        this.moveTo(scale);
        if (!this.skipDraw) {
            BufferBuilder buffer = Tessellator.getInstance().getBuffer();
            for (ModelBox box : this.cubeList) {
                box.render(buffer, scale);
            }
        }
        for (ModelPart part : this.named.values()) {
            part.render(scale);
        }
        GlStateManager.popMatrix();
    }
}
