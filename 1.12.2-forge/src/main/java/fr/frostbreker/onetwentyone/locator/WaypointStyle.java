package fr.frostbreker.onetwentyone.locator;

import fr.frostbreker.onetwentyone.common.compat.J8;
import net.minecraft.util.math.MathHelper;

import java.util.List;
import java.util.Locale;

/** The icons of a waypoint, from near to far. */
public enum WaypointStyle {
    DEFAULT(128, "default_0", "default_1", "default_2", "default_3"),
    BOWTIE(64, "bowtie", "default_0", "default_1", "default_2", "default_3");

    private static final float FAR = 332.0F;
    private final float near;
    private final List<String> icons;

    WaypointStyle(float near, String... icons) {
        this.near = near;
        this.icons = J8.listOf(icons);
    }

    public String icon(float distance) {
        if (distance < this.near) {
            return this.icons.get(0);
        }
        int last = this.icons.size() - 1;
        return this.icons.get(distance >= FAR ? last : 1 + MathHelper.floor((distance - this.near) / (FAR - this.near) * (last - 1)));
    }

    public String id() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
