package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.block.Block;
import net.minecraft.util.math.AxisAlignedBB;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** A shape made of boxes, in blocks. */
public final class VoxelShape {
    public static final VoxelShape EMPTY = new VoxelShape(Collections.emptyList());
    public static final VoxelShape BLOCK = new VoxelShape(Collections.singletonList(Block.FULL_BLOCK_AABB));
    private final List<AxisAlignedBB> boxes;
    private final AxisAlignedBB bounds;

    private VoxelShape(List<AxisAlignedBB> boxes) {
        this.boxes = boxes;
        AxisAlignedBB all = null;
        for (AxisAlignedBB box : boxes) {
            all = all == null ? box : all.union(box);
        }
        this.bounds = all == null ? new AxisAlignedBB(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D) : all;
    }

    /** One box, in pixels. */
    public static VoxelShape box(double x1, double y1, double z1, double x2, double y2, double z2) {
        return new VoxelShape(Collections.singletonList(new AxisAlignedBB(x1 / 16.0D, y1 / 16.0D, z1 / 16.0D, x2 / 16.0D, y2 / 16.0D, z2 / 16.0D)));
    }

    public static VoxelShape or(VoxelShape... shapes) {
        List<AxisAlignedBB> all = new ArrayList<>();
        Arrays.stream(shapes).forEach(shape -> all.addAll(shape.boxes));
        return new VoxelShape(Collections.unmodifiableList(all));
    }

    public VoxelShape move(double x, double y, double z) {
        List<AxisAlignedBB> moved = new ArrayList<>();
        this.boxes.forEach(box -> moved.add(box.offset(x, y, z)));
        return new VoxelShape(moved);
    }

    public boolean isEmpty() {
        return this.boxes.isEmpty();
    }

    public List<AxisAlignedBB> boxes() {
        return this.boxes;
    }

    /** The box around the whole shape. */
    public AxisAlignedBB bounds() {
        return this.bounds;
    }
}
