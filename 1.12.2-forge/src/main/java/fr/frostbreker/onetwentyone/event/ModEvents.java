package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.block.CopperDoorBlock;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.copper.CopperChestBlock;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.Optional;

/** Honeycomb and axes on the copper of the mod. */
@Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID)
public final class ModEvents {
    private ModEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        World level = event.getWorld();
        BlockPos pos = event.getPos();
        IBlockState state = level.getBlockState(pos);
        ItemStack stack = event.getItemStack();
        boolean isAxe = Later.isAxe(stack);
        if (!isAxe && !Cliffs.isWax(stack)) {
            return;
        }
        Optional<Block> waxed = isAxe ? Optional.empty() : CopperWeatheringHelper.getWaxed(state.getBlock());
        Optional<Block> unwaxed = isAxe ? CopperWeatheringHelper.getUnwaxed(state.getBlock()) : Optional.empty();
        Optional<Block> younger = isAxe && !unwaxed.isPresent() ? CopperWeatheringHelper.getPreviousOxidation(state.getBlock()) : Optional.empty();
        if (!waxed.isPresent() && !unwaxed.isPresent() && !younger.isPresent()) {
            return;
        }
        if (!level.isRemote) {
            EntityPlayer player = event.getEntityPlayer();
            boolean isDimmedBulb = isAxe && state.getBlock() instanceof CopperBulbBlock && state.getActualState(level, pos).getValue(CopperBulbBlock.LIT)
                    && CopperWeatheringHelper.isOxidized(state.getBlock());
            replace(level, pos, state, waxed.orElseGet(() -> unwaxed.orElseGet(younger::get)));
            level.playSound(null, pos, waxed.isPresent() ? Cliffs.waxOn() : unwaxed.isPresent() ? Cliffs.axeWaxOff() : Cliffs.axeScrape(), SoundCategory.BLOCKS, 1.0F, 1.0F);
            Cliffs.onFaces(level, pos, waxed.isPresent() ? "WAX_ON" : unwaxed.isPresent() ? "WAX_OFF" : "SCRAPE");
            if (waxed.isPresent()) {
                Progress.grantCliffs(player, "husbandry/wax_on");
                C.consume(stack, player);
            } else {
                if (unwaxed.isPresent()) {
                    Progress.grantCliffs(player, "husbandry/wax_off");
                }
                if (isDimmedBulb) {
                    Progress.grant(player, "adventure/lighten_up");
                }
                C.hurtAndBreak(stack, 1, player, event.getHand());
            }
        }
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
    }

    public static void replace(World level, BlockPos pos, IBlockState state, Block next) {
        IBlockState changed = Later.withPropertiesOf(next, state);
        if (state.getBlock() instanceof BlockDoor) {
            CopperDoorBlock.replace(level, pos, next);
        } else if (state.getBlock() instanceof CopperChestBlock) {
            CopperChestBlock.replace(level, pos, next);
        } else {
            level.setBlockState(pos, changed, 11);
        }
    }
}
