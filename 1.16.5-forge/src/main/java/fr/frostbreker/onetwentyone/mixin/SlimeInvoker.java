package fr.frostbreker.onetwentyone.mixin;

import net.minecraft.entity.monster.SlimeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(SlimeEntity.class)
public interface SlimeInvoker {
    @Invoker
    void callSetSize(int size, boolean heal);
}
