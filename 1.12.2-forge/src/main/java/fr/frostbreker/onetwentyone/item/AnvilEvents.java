package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.AnvilUpdateEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class AnvilEvents {
    private AnvilEvents() {
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAnvil(AnvilUpdateEvent event) {
        MaceItem.allowOnAnvil(event.getLeft().getItem() instanceof MaceItem ? event.getRight() : ItemStack.EMPTY);
    }
}
