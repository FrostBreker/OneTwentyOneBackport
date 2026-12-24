package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.garden.Creaking;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.init.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

public final class ModEvents {
    private ModEvents() {
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBusEvents {
        @SubscribeEvent
        public static void onEntityAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.BREEZE.get(), BreezeEntity.createAttributes().build());
            event.put(PaleGarden.CREAKING.get(), Creaking.createAttributes().build());
            event.put(ModEntities.BOGGED.get(), BoggedEntity.createAttributes().build());
            event.put(ModEntities.ARMADILLO.get(), ArmadilloEntity.createAttributes().build());
        }

        @SubscribeEvent
        public static void onSpawnPlacements(SpawnPlacementRegisterEvent event) {
            event.register(ModEntities.ARMADILLO.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    ArmadilloEntity::checkSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
            event.register(ModEntities.BOGGED.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
            event.register(PaleGarden.CREAKING.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
            event.register(ModEntities.BREEZE.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Monster::checkMonsterSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeBusEvents {

        /**
         * Handles waxing 1.21 Copper blocks with Honeycomb and scraping wax/oxidation with an Axe.
         */
        @SubscribeEvent
        public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
            Level level = event.getLevel();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            ItemStack stack = event.getItemStack();
            Player player = event.getEntity();

            if (stack.is(Items.HONEYCOMB)) {
                Optional<Block> waxed = CopperWeatheringHelper.getWaxed(state.getBlock());
                if (waxed.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, waxed.get());
                        level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
                        level.levelEvent(player, 3003, pos, 0);
                        Progress.grantVanilla(player, "husbandry/wax_on");
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                }
            } else if (stack.getItem() instanceof AxeItem) {
                boolean isDimmedBulb = state.getBlock() instanceof CopperBulbBlock && state.getValue(CopperBulbBlock.LIT)
                        && CopperWeatheringHelper.isOxidized(state.getBlock());
                Optional<Block> unwaxed = CopperWeatheringHelper.getUnwaxed(state.getBlock());
                if (unwaxed.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, unwaxed.get());
                        level.playSound(null, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
                        level.levelEvent(player, 3004, pos, 0);
                        Progress.grantVanilla(player, "husbandry/wax_off");
                        if (isDimmedBulb) {
                            Progress.grant(player, "adventure/lighten_up");
                        }
                        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                    return;
                }

                Optional<Block> prevOx = CopperWeatheringHelper.getPreviousOxidation(state.getBlock());
                if (prevOx.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, prevOx.get());
                        level.playSound(null, pos, SoundEvents.AXE_SCRAPE, SoundSource.BLOCKS, 1.0F, 1.0F);
                        level.levelEvent(player, 3005, pos, 0);
                        if (isDimmedBulb) {
                            Progress.grant(player, "adventure/lighten_up");
                        }
                        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                }
            }
        }

        private static void replaceCopperBlock(Level level, BlockPos pos, BlockState oldState, Block newBlock) {
            if (oldState.getBlock() instanceof DoorBlock && newBlock instanceof DoorBlock) {
                BlockPos lowerPos = oldState.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                BlockState lowerOld = level.getBlockState(lowerPos);
                BlockState upperOld = level.getBlockState(lowerPos.above());
                level.setBlock(lowerPos, newBlock.withPropertiesOf(lowerOld), 18);
                level.setBlock(lowerPos.above(), newBlock.withPropertiesOf(upperOld), 18);
            } else {
                level.setBlock(pos, newBlock.withPropertiesOf(oldState), 11);
            }
        }
    }
}
