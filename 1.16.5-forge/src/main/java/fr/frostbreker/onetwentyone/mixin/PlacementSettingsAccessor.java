package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.world.gen.feature.template.PlacementSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(PlacementSettings.class)
public interface PlacementSettingsAccessor {
    @Accessor("keepLiquids")
    void onetwentyone$setKeepLiquids(boolean keep);
}
