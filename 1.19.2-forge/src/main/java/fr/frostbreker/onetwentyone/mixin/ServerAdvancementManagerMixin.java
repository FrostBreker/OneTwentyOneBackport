package fr.frostbreker.onetwentyone.mixin;

import com.google.gson.JsonElement;
import fr.frostbreker.onetwentyone.event.VanillaAdvancements;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Map;

@Mixin(ServerAdvancementManager.class)
public abstract class ServerAdvancementManagerMixin {
    @Inject(method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V", at = @At("HEAD"))
    private void onetwentyone$extendAdvancements(Map<ResourceLocation, JsonElement> advancements, ResourceManager manager, ProfilerFiller profiler, CallbackInfo info) {
        VanillaAdvancements.extend(advancements);
    }
}
