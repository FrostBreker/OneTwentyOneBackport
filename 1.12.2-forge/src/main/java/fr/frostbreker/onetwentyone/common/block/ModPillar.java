package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** Pillars and logs; a log keeps the leaves around it alive. */
public class ModPillar extends BlockRotatedPillar implements Props.HasProps {
    private final Props props;
    private final MapColor top;
    private final boolean wood;

    public ModPillar(Props props) {
        this(props, props.color, false);
    }

    public ModPillar(Props props, MapColor top, boolean wood) {
        super(props.material, props.color);
        this.props = props;
        this.top = top;
        this.wood = wood;
        props.apply(this);
        this.setSoundType(props.sound);
        this.setDefaultState(this.blockState.getBaseState().withProperty(AXIS, EnumFacing.Axis.Y));
    }

    @Override
    public Props props() {
        return this.props;
    }

    @Override
    public MapColor getMapColor(IBlockState state, IBlockAccess level, BlockPos pos) {
        return state.getValue(AXIS) == EnumFacing.Axis.Y ? this.top : this.props.color;
    }

    @Override
    public boolean canSustainLeaves(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.wood;
    }

    @Override
    public boolean isWood(IBlockAccess level, BlockPos pos) {
        return this.wood;
    }
}
