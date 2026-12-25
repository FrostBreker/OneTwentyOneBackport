package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockPlanks;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;

public class ModFenceGate extends BlockFenceGate {
    private final MapColor color;

    public ModFenceGate(Props props) {
        super(BlockPlanks.EnumType.OAK);
        this.color = props.color;
        props.apply(this);
        this.setSoundType(props.sound);
    }

    @Override
    public MapColor getMapColor(IBlockState state, IBlockAccess level, BlockPos pos) {
        return this.color;
    }
}
