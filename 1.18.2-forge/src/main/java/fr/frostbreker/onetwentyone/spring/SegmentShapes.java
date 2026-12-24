package fr.frostbreker.onetwentyone.spring;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Outlines of the flat plants made of one to four quarters of a block. */
final class SegmentShapes {
    private final VoxelShape[] shapes = new VoxelShape[16];

    SegmentShapes(double height) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape shape = Shapes.empty();
            Direction side = facing;
            for (int amount = 1; amount <= 4; amount++) {
                shape = Shapes.or(shape, quarter(side, height));
                side = side.getCounterClockWise();
                this.shapes[facing.get2DDataValue() * 4 + amount - 1] = Shapes.create(shape.bounds());
            }
        }
    }

    private static VoxelShape quarter(Direction side, double height) {
        double x = side == Direction.EAST || side == Direction.SOUTH ? 8.0D : 0.0D;
        double z = side == Direction.SOUTH || side == Direction.WEST ? 8.0D : 0.0D;
        return Block.box(x, 0.0D, z, x + 8.0D, height, z + 8.0D);
    }

    VoxelShape get(Direction facing, int amount) {
        return this.shapes[facing.get2DDataValue() * 4 + amount - 1];
    }
}
