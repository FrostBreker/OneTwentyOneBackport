package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.client.renderer.entity.model.ChickenModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The parts of the model, to put others in their place. */
@Mixin(ChickenModel.class)
public interface ChickenModelAccessor {
    @Mutable
    @Accessor("head")
    void onetwentyone$setHead(ModelRenderer part);

    @Mutable
    @Accessor("body")
    void onetwentyone$setBody(ModelRenderer part);

    @Mutable
    @Accessor("leg0")
    void onetwentyone$setLeg0(ModelRenderer part);

    @Mutable
    @Accessor("leg1")
    void onetwentyone$setLeg1(ModelRenderer part);

    @Mutable
    @Accessor("wing0")
    void onetwentyone$setWing0(ModelRenderer part);

    @Mutable
    @Accessor("wing1")
    void onetwentyone$setWing1(ModelRenderer part);

    @Mutable
    @Accessor("beak")
    void onetwentyone$setBeak(ModelRenderer part);

    @Mutable
    @Accessor("redThing")
    void onetwentyone$setRedThing(ModelRenderer part);
}
