package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.block.BlockDispenser;
import net.minecraft.block.BlockPumpkin;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.apache.commons.lang3.tuple.Pair;

import java.util.ArrayList;
import java.util.List;

/** A copper golem appears when a pumpkin is put on a copper block, by hand or by a dispenser. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class GolemBuilding {
    /** The pumpkins of this tick. The game has not finished to place them when it sends the event. */
    private static final List<Pair<World, BlockPos>> PLACED = new ArrayList<>();

    private GolemBuilding() {
    }

    static void setup() {
        Item pumpkin = Item.getItemFromBlock(Blocks.PUMPKIN);
        IBehaviorDispenseItem before = BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.getObject(pumpkin);
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(pumpkin, (source, stack) -> {
            World level = source.getWorld();
            BlockPos pos = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
            if (level.isAirBlock(pos) && CopperAge.canBuildGolem(level, pos)) {
                level.setBlockState(pos, Blocks.PUMPKIN.getDefaultState(), 3);
                CopperAge.buildGolem(level, pos);
                stack.shrink(1);
                level.playEvent(1000, source.getBlockPos(), 0);
                level.playEvent(2000, source.getBlockPos(), Direction.particleData(source.getBlockState().getValue(BlockDispenser.FACING)));
                return stack;
            }
            return before.dispense(source, stack);
        });
    }

    /** The smoke of a dispenser. */
    private static final class Direction {
        static int particleData(EnumFacing facing) {
            return facing.getXOffset() + 1 + (facing.getZOffset() + 1) * 3;
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (!event.getWorld().isRemote && event.getPlacedBlock().getBlock() instanceof BlockPumpkin && CopperAge.canBuildGolem(event.getWorld(), event.getPos())) {
            PLACED.add(Pair.of(event.getWorld(), event.getPos()));
        }
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !PLACED.isEmpty()) {
            PLACED.forEach(place -> CopperAge.buildGolem(place.getLeft(), place.getRight()));
            PLACED.clear();
        }
    }
}
