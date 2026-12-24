package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.material.MaterialColor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.function.Function;

@Mixin(AbstractBlock.Properties.class)
public interface PropertiesAccessor {
    @Accessor("materialColor")
    void onetwentyone$setColor(Function<BlockState, MaterialColor> color);
}
