package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.Props;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

public class ModTrapDoor extends BlockTrapDoor {
    public ModTrapDoor() {
        super(Material.WOOD);
        this.setHardness(3.0F);
        this.setSoundType(SoundType.WOOD);
        this.disableStats();
    }

    public ModTrapDoor(Props props) {
        super(props.material);
        props.apply(this);
        this.setSoundType(props.sound);
        this.disableStats();
    }
}
