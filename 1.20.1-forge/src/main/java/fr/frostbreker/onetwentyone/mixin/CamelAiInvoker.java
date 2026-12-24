package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.world.entity.ai.Brain;
import net.minecraft.world.entity.animal.camel.Camel;
import net.minecraft.world.entity.animal.camel.CamelAi;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CamelAi.class)
public interface CamelAiInvoker {
    @Invoker("makeBrain")
    static Brain<?> invokeMakeBrain(Brain<Camel> brain) {
        throw new AssertionError();
    }
}
