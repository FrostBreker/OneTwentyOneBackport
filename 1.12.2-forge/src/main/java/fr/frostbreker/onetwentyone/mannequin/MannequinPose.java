package fr.frostbreker.onetwentyone.mannequin;

/** The five poses that a mannequin can take. This version of the game has no poses of its own. */
public enum MannequinPose {
    STANDING("standing", 0.6F, 1.8F, 1.62F),
    CROUCHING("crouching", 0.6F, 1.5F, 1.27F),
    SWIMMING("swimming", 0.6F, 0.6F, 0.4F),
    FALL_FLYING("fall_flying", 0.6F, 0.6F, 0.4F),
    SLEEPING("sleeping", 0.2F, 0.2F, 0.2F);

    public final String id;
    final float width;
    final float height;
    final float eyes;

    MannequinPose(String id, float width, float height, float eyes) {
        this.id = id;
        this.width = width;
        this.height = height;
        this.eyes = eyes;
    }

    /** Whether it lies on its belly, its arms before it. */
    public boolean isLying() {
        return this == SWIMMING || this == FALL_FLYING;
    }

    static MannequinPose of(String id) {
        for (MannequinPose pose : values()) {
            if (pose.id.equals(id)) {
                return pose;
            }
        }
        return STANDING;
    }
}
