package fr.frostbreker.onetwentyone.command;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The commands that came from 1.20.2 to 1.21.2. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModCommands {
    private ModCommands() {
    }

    @SubscribeEvent
    public static void onCommands(RegisterCommandsEvent event) {
        RandomCommand.register(event.getDispatcher());
        RotateCommand.register(event.getDispatcher());
    }
}
