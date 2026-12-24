package fr.frostbreker.onetwentyone.mixin;

import com.google.gson.JsonElement;
import fr.frostbreker.onetwentyone.event.VanillaAdvancements;
import net.minecraft.advancements.AdvancementManager;
import net.minecraft.profiler.IProfiler;
import net.minecraft.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(AdvancementManager.class)
public abstract class ServerAdvancementManagerMixin {
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/resources/IResourceManager;Lnet/minecraft/profiler/IProfiler;)V", at = @At("HEAD"))
    private void onetwentyone$extendAdvancements(Map<ResourceLocation, JsonElement> advancements, IResourceManager manager, IProfiler profiler, CallbackInfo info) {
        VanillaAdvancements.extend(advancements);
    }
}
