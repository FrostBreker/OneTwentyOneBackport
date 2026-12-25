package fr.frostbreker.onetwentyone.common.block;

import net.minecraft.block.BlockButtonWood;
import net.minecraft.block.SoundType;

public class ModButton extends BlockButtonWood {
    public ModButton() {
        this.setHardness(0.5F);
        this.setSoundType(SoundType.WOOD);
    }
}
