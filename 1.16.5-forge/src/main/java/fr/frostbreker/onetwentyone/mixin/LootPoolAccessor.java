package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.loot.LootEntry;
import net.minecraft.loot.LootPool;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(LootPool.class)
public interface LootPoolAccessor {
    @Accessor
    List<LootEntry> getEntries();

    @Mutable
    @Accessor
    void setEntries(List<LootEntry> entries);
}
