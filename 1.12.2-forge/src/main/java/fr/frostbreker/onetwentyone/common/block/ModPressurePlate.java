package fr.frostbreker.onetwentyone.common.block;

import net.minecraft.block.BlockPressurePlate;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;

public class ModPressurePlate extends BlockPressurePlate {
    public ModPressurePlate() {
        super(Material.WOOD, Sensitivity.EVERYTHING);
        this.setHardness(0.5F);
        this.setSoundType(SoundType.WOOD);
    }
}
