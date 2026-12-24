package fr.frostbreker.onetwentyone.copper;

import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/** The place of a powered shelf in a row of at most three. LEFT is the left end, seen from the front, so it is tied on its right. */
public enum ShelfPart implements StringRepresentable {
    UNCONNECTED, RIGHT, CENTER, LEFT;

    static ShelfPart of(boolean tiedLeft, boolean tiedRight) {
        return tiedLeft ? tiedRight ? CENTER : RIGHT : tiedRight ? LEFT : UNCONNECTED;
    }

    boolean isTiedLeft() {
        return this == RIGHT || this == CENTER;
    }

    boolean isTiedRight() {
        return this == LEFT || this == CENTER;
    }

    @Override
    public String getSerializedName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
