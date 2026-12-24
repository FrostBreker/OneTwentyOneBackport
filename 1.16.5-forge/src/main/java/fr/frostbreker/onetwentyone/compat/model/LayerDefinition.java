package fr.frostbreker.onetwentyone.compat.model;

/** A part tree with its texture size. */
public final class LayerDefinition {
    private final MeshDefinition mesh;
    private final int width;
    private final int height;

    private LayerDefinition(MeshDefinition mesh, int width, int height) {
        this.mesh = mesh;
        this.width = width;
        this.height = height;
    }

    public static LayerDefinition create(MeshDefinition mesh, int width, int height) {
        return new LayerDefinition(mesh, width, height);
    }

    public ModelPart bakeRoot() {
        return this.mesh.getRoot().bake(this.width, this.height);
    }
}
