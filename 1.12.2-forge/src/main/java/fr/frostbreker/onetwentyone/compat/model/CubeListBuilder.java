package fr.frostbreker.onetwentyone.compat.model;

import java.util.ArrayList;
import java.util.List;

/** The boxes of a model part, with the calls of the later versions. */
public final class CubeListBuilder {
    final List<float[]> boxes = new ArrayList<>();
    private int u;
    private int v;
    private boolean mirror;

    public static CubeListBuilder create() {
        return new CubeListBuilder();
    }

    public CubeListBuilder texOffs(int u, int v) {
        this.u = u;
        this.v = v;
        return this;
    }

    public CubeListBuilder mirror() {
        return this.mirror(true);
    }

    public CubeListBuilder mirror(boolean value) {
        this.mirror = value;
        return this;
    }

    public CubeListBuilder addBox(float x, float y, float z, float width, float height, float depth) {
        return this.addBox(x, y, z, width, height, depth, CubeDeformation.NONE);
    }

    public CubeListBuilder addBox(float x, float y, float z, float width, float height, float depth, CubeDeformation deformation) {
        this.boxes.add(new float[]{this.u, this.v, x, y, z, width, height, depth, deformation.growth, this.mirror ? 1.0F : 0.0F});
        return this;
    }
}
