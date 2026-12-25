package fr.frostbreker.onetwentyone.block;

import net.minecraft.util.EnumFacing;
import net.minecraft.util.IStringSerializable;

import java.util.Locale;

/** The side of the crafter that throws the items, and the side that is up. */
public enum CrafterOrientation implements IStringSerializable {
    DOWN_EAST(EnumFacing.DOWN, EnumFacing.EAST),
    DOWN_NORTH(EnumFacing.DOWN, EnumFacing.NORTH),
    DOWN_SOUTH(EnumFacing.DOWN, EnumFacing.SOUTH),
    DOWN_WEST(EnumFacing.DOWN, EnumFacing.WEST),
    UP_EAST(EnumFacing.UP, EnumFacing.EAST),
    UP_NORTH(EnumFacing.UP, EnumFacing.NORTH),
    UP_SOUTH(EnumFacing.UP, EnumFacing.SOUTH),
    UP_WEST(EnumFacing.UP, EnumFacing.WEST),
    WEST_UP(EnumFacing.WEST, EnumFacing.UP),
    EAST_UP(EnumFacing.EAST, EnumFacing.UP),
    NORTH_UP(EnumFacing.NORTH, EnumFacing.UP),
    SOUTH_UP(EnumFacing.SOUTH, EnumFacing.UP);

    private final EnumFacing front;
    private final EnumFacing top;

    CrafterOrientation(EnumFacing front, EnumFacing top) {
        this.front = front;
        this.top = top;
    }

    public EnumFacing front() {
        return this.front;
    }

    public EnumFacing top() {
        return this.top;
    }

    /** The top counts only when the front looks up or down. */
    public static CrafterOrientation of(EnumFacing front, EnumFacing top) {
        for (CrafterOrientation value : values()) {
            if (value.front == front && (value.top == top || front.getAxis() != EnumFacing.Axis.Y)) {
                return value;
            }
        }
        return front == EnumFacing.UP ? UP_SOUTH : DOWN_NORTH;
    }

    @Override
    public String getName() {
        return this.name().toLowerCase(Locale.ROOT);
    }
}
