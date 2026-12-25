package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.BlockBush;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.IBlockAccess;

/** A small plant on soil. */
public class PlantBlock extends BlockBush {
    private final AxisAlignedBB shape;
    private final Props props;

    public PlantBlock(Props props, AxisAlignedBB shape) {
        super(props.material, props.color);
        this.props = props;
        this.shape = shape;
        props.apply(this);
        this.setSoundType(props.sound);
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        Vec3d offset = state.getOffset(level, pos);
        return this.shape.offset(offset);
    }

    @Override
    public EnumOffsetType getOffsetType() {
        return this.props != null && this.props.offset ? EnumOffsetType.XZ : EnumOffsetType.NONE;
    }
}
