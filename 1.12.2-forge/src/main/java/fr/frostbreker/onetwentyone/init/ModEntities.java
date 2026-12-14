package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.EntityArmadillo;
import fr.frostbreker.onetwentyone.entity.EntityBogged;
import fr.frostbreker.onetwentyone.entity.EntityBreeze;
import fr.frostbreker.onetwentyone.entity.EntityWindCharge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModEntities {
    private ModEntities() {}

    @SubscribeEvent
    public static void registerEntities(RegistryEvent.Register<EntityEntry> event) {
        int id = 0;
        event.getRegistry().registerAll(
                EntityEntryBuilder.create().entity(EntityWindCharge.class).id(OneTwentyOneMod.id("wind_charge"), id++)
                        .name("wind_charge").tracker(64, 10, true).build(),
                EntityEntryBuilder.create().entity(EntityBreeze.class).id(OneTwentyOneMod.id("breeze"), id++)
                        .name("breeze").tracker(64, 3, true).egg(0xAF94DF, 0x9166DF).build(),
                EntityEntryBuilder.create().entity(EntityBogged.class).id(OneTwentyOneMod.id("bogged"), id++)
                        .name("bogged").tracker(64, 3, true).egg(0x8A9C72, 0x314D1B).build(),
                EntityEntryBuilder.create().entity(EntityArmadillo.class).id(OneTwentyOneMod.id("armadillo"), id++)
                        .name("armadillo").tracker(64, 3, true).egg(0xAD716D, 0x824848).build()
        );
    }
}
