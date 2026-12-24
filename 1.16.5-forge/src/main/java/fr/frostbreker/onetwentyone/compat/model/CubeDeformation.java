package fr.frostbreker.onetwentyone.compat.model;

/** Growth of a model box on each side. */
public final class CubeDeformation {
    public static final CubeDeformation NONE = new CubeDeformation(0.0F);
    final float growth;

    public CubeDeformation(float growth) {
        this.growth = growth;
    }

    public CubeDeformation extend(float value) {
        return new CubeDeformation(this.growth + value);
    }
}
