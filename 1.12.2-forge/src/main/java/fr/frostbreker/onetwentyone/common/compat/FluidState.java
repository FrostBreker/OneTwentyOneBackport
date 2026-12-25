package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;

/** The fluid of a block. In 1.12.2 only the liquid blocks have one. */
public final class FluidState {
    private final Material material;
    private final boolean source;

    private FluidState(Material material, boolean source) {
        this.material = material;
        this.source = source;
    }

    public static FluidState of(IBlockState state) {
        Material material = state.getMaterial();
        if (!(state.getBlock() instanceof BlockLiquid)) {
            return new FluidState(material.isLiquid() ? material : Material.AIR, material.isLiquid());
        }
        return new FluidState(material, state.getValue(BlockLiquid.LEVEL) == 0);
    }

    public boolean isEmpty() {
        return this.material == Material.AIR;
    }

    public boolean isSource() {
        return this.source;
    }

    public boolean isWater() {
        return this.material == Material.WATER;
    }

    public boolean isLava() {
        return this.material == Material.LAVA;
    }
}
