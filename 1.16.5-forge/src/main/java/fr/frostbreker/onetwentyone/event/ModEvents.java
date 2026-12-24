package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.block.CopperBulbBlock;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.SpawnRules;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.garden.Creaking;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.EntitySpawnPlacementRegistry;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.Heightmap;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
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

        /** Called once all mobs are registered. */
        public static void registerSpawnRules() {
            SpawnRules.register(ModEntities.ARMADILLO.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                    ArmadilloEntity::checkSpawnRules);
            SpawnRules.register(ModEntities.BOGGED.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                    MonsterEntity::checkMonsterSpawnRules);
            SpawnRules.register(PaleGarden.CREAKING.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                    MonsterEntity::checkMonsterSpawnRules);
            SpawnRules.register(ModEntities.BREEZE.get(), EntitySpawnPlacementRegistry.PlacementType.ON_GROUND, Heightmap.Type.MOTION_BLOCKING_NO_LEAVES,
                    MonsterEntity::checkMonsterSpawnRules);
        }
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeBusEvents {

        /**
         * Handles waxing 1.21 Copper blocks with Honeycomb and scraping wax/oxidation with an Axe.
         */
        @SubscribeEvent
        public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
            World level = event.getWorld();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            ItemStack stack = event.getItemStack();
            PlayerEntity player = event.getPlayer();

            if (Later.is(stack, Items.HONEYCOMB)) {
                Optional<Block> waxed = CopperWeatheringHelper.getWaxed(state.getBlock());
                if (waxed.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, waxed.get());
                        level.levelEvent(null, 3003, pos, 0);
                        Progress.grantCliffs(player, "husbandry/wax_on");
                        if (!player.abilities.instabuild) {
                            stack.shrink(1);
                        }
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(ActionResultType.sidedSuccess(level.isClientSide));
                }
            } else if (stack.getItem() instanceof AxeItem) {
                boolean isDimmedBulb = state.getBlock() instanceof CopperBulbBlock && state.getValue(CopperBulbBlock.LIT)
                        && CopperWeatheringHelper.isOxidized(state.getBlock());
                Optional<Block> unwaxed = CopperWeatheringHelper.getUnwaxed(state.getBlock());
                if (unwaxed.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, unwaxed.get());
                        level.playSound(null, pos, Cliffs.axeWaxOff(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                        level.levelEvent(null, 3004, pos, 0);
                        Progress.grantCliffs(player, "husbandry/wax_off");
                        if (isDimmedBulb) {
                            Progress.grant(player, "adventure/lighten_up");
                        }
                        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(ActionResultType.sidedSuccess(level.isClientSide));
                    return;
                }

                Optional<Block> prevOx = CopperWeatheringHelper.getPreviousOxidation(state.getBlock());
                if (prevOx.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, prevOx.get());
                        level.playSound(null, pos, Cliffs.axeScrape(), SoundCategory.BLOCKS, 1.0F, 1.0F);
                        level.levelEvent(null, 3005, pos, 0);
                        if (isDimmedBulb) {
                            Progress.grant(player, "adventure/lighten_up");
                        }
                        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(ActionResultType.sidedSuccess(level.isClientSide));
                }
            }
        }

        private static void replaceCopperBlock(World level, BlockPos pos, BlockState oldState, Block newBlock) {
            if (oldState.getBlock() instanceof DoorBlock && newBlock instanceof DoorBlock) {
                BlockPos lowerPos = oldState.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
                BlockState lowerOld = level.getBlockState(lowerPos);
                BlockState upperOld = level.getBlockState(lowerPos.above());
                level.setBlock(lowerPos, Later.withPropertiesOf(newBlock, lowerOld), 18);
                level.setBlock(lowerPos.above(), Later.withPropertiesOf(newBlock, upperOld), 18);
            } else {
                level.setBlock(pos, Later.withPropertiesOf(newBlock, oldState), 11);
            }
        }
    }
}
