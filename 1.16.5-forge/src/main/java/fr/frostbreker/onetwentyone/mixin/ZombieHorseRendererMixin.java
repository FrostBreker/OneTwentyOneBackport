package fr.frostbreker.onetwentyone.mixin;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.EntityModelSet;
import fr.frostbreker.onetwentyone.mounts.client.ZombieHorseArmorLayer;
import net.minecraft.client.renderer.entity.AbstractHorseRenderer;
import net.minecraft.client.renderer.entity.EntityRendererManager;
import net.minecraft.client.renderer.entity.UndeadHorseRenderer;
import net.minecraft.client.renderer.entity.model.HorseModel;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.passive.horse.AbstractHorseEntity;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** The zombie horse has a new skin and shows its armor. */
@Mixin(UndeadHorseRenderer.class)
public abstract class ZombieHorseRendererMixin extends AbstractHorseRenderer<AbstractHorseEntity, HorseModel<AbstractHorseEntity>> {
    @Unique
    private static final ResourceLocation onetwentyone$SKIN = OneTwentyOneMod.id("textures/entity/horse/horse_zombie.png");

    protected ZombieHorseRendererMixin(EntityRendererManager manager, HorseModel<AbstractHorseEntity> model, float scale) {
        super(manager, model, scale);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void onetwentyone$addArmor(EntityRendererManager manager, CallbackInfo info) {
        this.addLayer(new ZombieHorseArmorLayer(this, EntityModelSet.INSTANCE));
    }

    @Inject(method = "getTextureLocation(Lnet/minecraft/entity/passive/horse/AbstractHorseEntity;)Lnet/minecraft/util/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void onetwentyone$changeSkin(AbstractHorseEntity horse, CallbackInfoReturnable<ResourceLocation> info) {
        if (horse.getType() == EntityType.ZOMBIE_HORSE) {
            info.setReturnValue(onetwentyone$SKIN);
        }
    }
}
