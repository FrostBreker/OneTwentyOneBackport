package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.BlockPane;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

/** Bars or panes of the mod. */
public class ModPane extends BlockPane implements Props.HasProps {
    private final Props props;

    public ModPane(Props props) {
        super(props.material, true);
        this.props = props;
        props.apply(this);
        this.setSoundType(props.sound);
    }

    @Override
    public Props props() {
        return this.props;
    }

    @Override
    public MapColor getMapColor(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.props.color;
    }
}
