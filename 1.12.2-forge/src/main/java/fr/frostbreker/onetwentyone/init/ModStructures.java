package fr.frostbreker.onetwentyone.init;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.worldgen.TrialChambers;
import net.minecraft.command.CommandLocate;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.terraingen.PopulateChunkEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import javax.annotation.Nullable;

/** The structure of the mod and its place in the generation of the game. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModStructures {
    private static final String NAME = "trial_chambers";

    private ModStructures() {
    }

    public static void setup() {
        MinecraftForge.TERRAIN_GEN_BUS.register(Terrain.class);
    }

    @Nullable
    public static BlockPos nearest(World level, BlockPos from, boolean isNew) {
        return TrialChambers.nearest(level, from, isNew);
    }

    public static boolean isInChambers(World level, BlockPos pos) {
        return TrialChambers.isInside(level, pos);
    }

    /** Only the trial spawners bring monsters to the chambers. */
    @SubscribeEvent
    public static void onSpawnList(WorldEvent.PotentialSpawns event) {
        if (isInChambers(event.getWorld(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    /** Adds the chambers to {@code /locate}. */
    @SubscribeEvent
    public static void onCommand(CommandEvent event) {
        String[] args = event.getParameters();
        if (!(event.getCommand() instanceof CommandLocate) || args.length != 1 || !args[0].equalsIgnoreCase(NAME) && !args[0].equalsIgnoreCase(OneTwentyOneMod.MOD_ID + ":" + NAME)
                || !event.getCommand().checkPermission(event.getSender().getServer(), event.getSender())) {
            return;
        }
        event.setCanceled(true);
        ICommandSender sender = event.getSender();
        BlockPos found = nearest(sender.getEntityWorld(), sender.getPosition(), false);
        TextComponentTranslation message = found == null ? new TextComponentTranslation("commands.locate.failure", NAME)
                : new TextComponentTranslation("commands.locate.success", NAME, found.getX(), found.getZ());
        if (found == null) {
            message.getStyle().setColor(TextFormatting.RED);
        }
        sender.sendMessage(message);
    }

    /** Listens to the generation of the terrain. */
    public static final class Terrain {
        private Terrain() {
        }

        @SubscribeEvent
        public static void onPopulate(PopulateChunkEvent.Populate event) {
            boolean cuts = event.getType() == PopulateChunkEvent.Populate.EventType.LAKE || event.getType() == PopulateChunkEvent.Populate.EventType.LAVA
                    || event.getType() == PopulateChunkEvent.Populate.EventType.DUNGEON;
            if (cuts && TrialChambers.isNear(event.getWorld(), event.getChunkX(), event.getChunkZ())) {
                event.setResult(Event.Result.DENY);
            }
        }
    }
}
