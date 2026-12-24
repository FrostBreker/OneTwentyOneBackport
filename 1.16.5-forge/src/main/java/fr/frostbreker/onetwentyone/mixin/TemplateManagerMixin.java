package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.worldgen.engine.NewerBlocks;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.world.gen.feature.template.Template;
import net.minecraft.world.gen.feature.template.TemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Rooms that were saved by a later version have blocks that this game does not know by that name. */
@Mixin(TemplateManager.class)
public abstract class TemplateManagerMixin {
    @Unique
    private static final int DATA_VERSION = 2586;

    @Inject(method = "readStructure(Lnet/minecraft/nbt/CompoundNBT;)Lnet/minecraft/world/gen/feature/template/Template;", at = @At("HEAD"))
    private void onetwentyone$renameBlocks(CompoundNBT structure, CallbackInfoReturnable<Template> info) {
        if (structure.getInt("DataVersion") > DATA_VERSION) {
            NewerBlocks.translate(structure);
        }
    }
}
