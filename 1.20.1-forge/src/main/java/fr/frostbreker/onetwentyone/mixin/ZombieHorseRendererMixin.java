package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.mounts.client.ZombieHorseArmorLayer;
import net.minecraft.client.model.HorseModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The zombie horse has a new skin and shows its armor. */
@Mixin(UndeadHorseRenderer.class)
public abstract class ZombieHorseRendererMixin extends AbstractHorseRenderer<AbstractHorse, HorseModel<AbstractHorse>> {
    @Unique
    private static final ResourceLocation onetwentyone$SKIN = OneTwentyOneMod.id("textures/entity/horse/horse_zombie.png");

    protected ZombieHorseRendererMixin(EntityRendererProvider.Context context, HorseModel<AbstractHorse> model, float scale) {
        super(context, model, scale);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onetwentyone$addArmor(EntityRendererProvider.Context context, ModelLayerLocation layer, CallbackInfo info) {
        this.addLayer(new ZombieHorseArmorLayer(this, context.getModelSet()));
    }

    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/animal/horse/AbstractHorse;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$changeSkin(AbstractHorse horse, CallbackInfoReturnable<ResourceLocation> info) {
        if (horse.getType() == EntityType.ZOMBIE_HORSE) {
            info.setReturnValue(onetwentyone$SKIN);
        }
    }
}
