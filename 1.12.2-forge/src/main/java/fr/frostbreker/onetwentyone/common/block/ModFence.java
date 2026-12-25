package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.BlockFence;

public class ModFence extends BlockFence {
    public ModFence(Props props) {
        super(props.material, props.color);
        props.apply(this);
        this.setSoundType(props.sound);
    }
}
