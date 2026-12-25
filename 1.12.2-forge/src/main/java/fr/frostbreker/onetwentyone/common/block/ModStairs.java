package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStairs;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;

public class ModStairs extends BlockStairs {
    private final Block base;

    public ModStairs(IBlockState base) {
        super(base);
        this.base = base.getBlock();
        this.useNeighborBrightness = true;
    }

    public ModStairs(Props props) {
        this(Blocks.STONE.getDefaultState());
        props.apply(this);
        this.setSoundType(props.sound);
    }

    /** The block these stairs are made of. */
    public Block base() {
        return this.base;
    }
}
