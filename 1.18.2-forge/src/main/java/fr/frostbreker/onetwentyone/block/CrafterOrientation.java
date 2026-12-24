package fr.frostbreker.onetwentyone.block;

import net.minecraft.core.FrontAndTop;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import java.util.Arrays;
import java.util.Optional;

/**
 * The side of the crafter that throws the items, and the side that is up. The first releases of this mod saved only the
 * front, under the same name, so their values are still read.
 */
public final class CrafterOrientation extends EnumProperty<FrontAndTop> {
    public CrafterOrientation() {
        super("facing", FrontAndTop.class, Arrays.asList(FrontAndTop.values()));
    }

    @Override
    public Optional<FrontAndTop> getValue(String name) {
        return switch (name) {
            case "up" -> Optional.of(FrontAndTop.UP_SOUTH);
            case "down" -> Optional.of(FrontAndTop.DOWN_NORTH);
            case "north", "east", "south", "west" -> super.getValue(name + "_up");
            default -> super.getValue(name);
        };
    }
}
