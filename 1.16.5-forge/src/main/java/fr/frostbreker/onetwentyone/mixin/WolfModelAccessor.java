package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.client.renderer.entity.model.WolfModel;
import net.minecraft.client.renderer.model.ModelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The parts of the model, to put others in their place. */
@Mixin(WolfModel.class)
public interface WolfModelAccessor {
    @Mutable
    @Accessor("head")
    void onetwentyone$setHead(ModelRenderer part);

    @Mutable
    @Accessor("realHead")
    void onetwentyone$setRealHead(ModelRenderer part);

    @Mutable
    @Accessor("body")
    void onetwentyone$setBody(ModelRenderer part);

    @Mutable
    @Accessor("upperBody")
    void onetwentyone$setUpperBody(ModelRenderer part);

    @Mutable
    @Accessor("leg0")
    void onetwentyone$setLeg0(ModelRenderer part);

    @Mutable
    @Accessor("leg1")
    void onetwentyone$setLeg1(ModelRenderer part);

    @Mutable
    @Accessor("leg2")
    void onetwentyone$setLeg2(ModelRenderer part);

    @Mutable
    @Accessor("leg3")
    void onetwentyone$setLeg3(ModelRenderer part);

    @Mutable
    @Accessor("tail")
    void onetwentyone$setTail(ModelRenderer part);

    @Mutable
    @Accessor("realTail")
    void onetwentyone$setRealTail(ModelRenderer part);
}
