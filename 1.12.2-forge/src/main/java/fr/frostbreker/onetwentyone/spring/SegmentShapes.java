package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.compat.VoxelShape;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.AxisAlignedBB;

/** Outlines of the flat plants made of one to four quarters of a block. */
final class SegmentShapes {
    private final VoxelShape[] shapes = new VoxelShape[16];

    SegmentShapes(double height) {
        for (EnumFacing facing : EnumFacing.HORIZONTALS) {
            VoxelShape shape = VoxelShape.EMPTY;
            EnumFacing side = facing;
            for (int amount = 1; amount <= 4; amount++) {
                shape = VoxelShape.or(shape, quarter(side, height));
                side = side.rotateYCCW();
                this.shapes[facing.getHorizontalIndex() * 4 + amount - 1] = whole(shape.bounds());
            }
        }
    }

    private static VoxelShape whole(AxisAlignedBB box) {
        return VoxelShape.box(box.minX * 16.0D, box.minY * 16.0D, box.minZ * 16.0D, box.maxX * 16.0D, box.maxY * 16.0D, box.maxZ * 16.0D);
    }

    private static VoxelShape quarter(EnumFacing side, double height) {
        double x = side == EnumFacing.EAST || side == EnumFacing.SOUTH ? 8.0D : 0.0D;
        double z = side == EnumFacing.SOUTH || side == EnumFacing.WEST ? 8.0D : 0.0D;
        return VoxelShape.box(x, 0.0D, z, x + 8.0D, height, z + 8.0D);
    }

    VoxelShape get(EnumFacing facing, int amount) {
        return this.shapes[facing.getHorizontalIndex() * 4 + amount - 1];
    }
}
