package fr.frostbreker.onetwentyone.block;

import net.minecraft.state.EnumProperty;
import net.minecraft.world.gen.feature.jigsaw.JigsawOrientation;

import java.util.Arrays;
import java.util.Optional;

/**
 * The side of the crafter that throws the items, and the side that is up. The first releases of this mod saved only the
 * front, under the same name, so their values are still read.
 */
public final class CrafterOrientation extends EnumProperty<JigsawOrientation> {
    public CrafterOrientation() {
        super("facing", JigsawOrientation.class, Arrays.asList(JigsawOrientation.values()));
    }

    @Override
    public Optional<JigsawOrientation> getValue(String name) {
        return switch (name) {
            case "up" -> Optional.of(JigsawOrientation.UP_SOUTH);
            case "down" -> Optional.of(JigsawOrientation.DOWN_NORTH);
            case "north", "east", "south", "west" -> super.getValue(name + "_up");
            default -> super.getValue(name);
        };
    }
}
