package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.levelgen.GenerationStep;
import fr.frostbreker.onetwentyone.init.ModStructures;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

public final class ModEvents {
    public static final String WOLF_ARMOR_TAG = "onetwentyone_wolf_armor";

    private ModEvents() {
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ModBusEvents {
        @SubscribeEvent
        public static void onEntityAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.BREEZE.get(), BreezeEntity.createAttributes().build());
            event.put(ModEntities.BOGGED.get(), BoggedEntity.createAttributes().build());
            event.put(ModEntities.ARMADILLO.get(), ArmadilloEntity.createAttributes().build());
        }
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
    public static final class ForgeBusEvents {

        /**
         * Handles waxing 1.21 Copper blocks with Honeycomb and scraping wax/oxidation with an Axe.
         */
        @SubscribeEvent
        public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
            Level level = event.getWorld();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            ItemStack stack = event.getItemStack();
            Player player = event.getPlayer();

            if (stack.is(Items.HONEYCOMB)) {
                Optional<Block> waxed = CopperWeatheringHelper.getWaxed(state.getBlock());
                if (waxed.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, waxed.get());
                        level.playSound(null, pos, SoundEvents.HONEYCOMB_WAX_ON, SoundSource.BLOCKS, 1.0F, 1.0F);
                        level.levelEvent(player, 3003, pos, 0);
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
                }
            } else if (stack.getItem() instanceof AxeItem) {
                Optional<Block> unwaxed = CopperWeatheringHelper.getUnwaxed(state.getBlock());
                if (unwaxed.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, unwaxed.get());
                        level.playSound(null, pos, SoundEvents.AXE_WAX_OFF, SoundSource.BLOCKS, 1.0F, 1.0F);
                        level.levelEvent(player, 3004, pos, 0);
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

        /**
         * Handles equipping, repairing, and shearing Wolf Armor on tamed adult Wolves.
         */
        @SubscribeEvent
        public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
            if (!(event.getTarget() instanceof Wolf wolf) || !wolf.isTame() || wolf.isBaby()) {
                return;
            }
            Player player = event.getPlayer();
            if (!wolf.isOwnedBy(player)) {
                return;
            }

            ItemStack held = event.getItemStack();
            CompoundTag data = wolf.getPersistentData();
            boolean hasArmor = data.contains(WOLF_ARMOR_TAG);

            if (!hasArmor && held.is(ModItems.WOLF_ARMOR.get())) {
                if (!event.getWorld().isClientSide) {
                    ItemStack armorCopy = held.copy();
                    armorCopy.setCount(1);
                    data.put(WOLF_ARMOR_TAG, armorCopy.save(new CompoundTag()));
                    ModNetwork.syncWolfArmorToTracking(wolf, armorCopy);
                    if (!player.getAbilities().instabuild) {
                        held.shrink(1);
                    }
                    wolf.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.sidedSuccess(event.getWorld().isClientSide));
            } else if (hasArmor && held.is(ModItems.ARMADILLO_SCUTE.get())) {
                ItemStack armor = ItemStack.of(data.getCompound(WOLF_ARMOR_TAG));
                if (armor.isDamaged()) {
                    if (!event.getWorld().isClientSide) {
                        armor.setDamageValue(Math.max(0, armor.getDamageValue() - 8));
                        data.put(WOLF_ARMOR_TAG, armor.save(new CompoundTag()));
                        ModNetwork.syncWolfArmorToTracking(wolf, armor);
                        if (!player.getAbilities().instabuild) {
                            held.shrink(1);
                        }
                        wolf.playSound(SoundEvents.ANVIL_USE, 0.6F, 1.4F);
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(InteractionResult.sidedSuccess(event.getWorld().isClientSide));
                }
            } else if (hasArmor && held.is(Items.SHEARS)) {
                if (!event.getWorld().isClientSide) {
                    ItemStack armor = ItemStack.of(data.getCompound(WOLF_ARMOR_TAG));
                    data.remove(WOLF_ARMOR_TAG);
                    ModNetwork.syncWolfArmorToTracking(wolf, ItemStack.EMPTY);
                    wolf.spawnAtLocation(armor);
                    wolf.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                }
                event.setCanceled(true);
                event.setCancellationResult(InteractionResult.sidedSuccess(event.getWorld().isClientSide));
            }
        }

        /**
         * Wolf Armor absorbs incoming damage on tamed Wolves until it breaks.
         */
        @SubscribeEvent
        public static void onLivingDamage(LivingDamageEvent event) {
            if (!(event.getEntity() instanceof Wolf wolf) || wolf.level.isClientSide) {
                return;
            }
            CompoundTag data = wolf.getPersistentData();
            if (!data.contains(WOLF_ARMOR_TAG)) {
                return;
            }
            if (event.getSource().isBypassArmor()) {
                return;
            }

            ItemStack armor = ItemStack.of(data.getCompound(WOLF_ARMOR_TAG));
            int damage = Math.max(1, (int) Math.ceil(event.getAmount()));
            int remainingDurability = armor.getMaxDamage() - armor.getDamageValue();
            if (damage < remainingDurability) {
                armor.setDamageValue(armor.getDamageValue() + damage);
                data.put(WOLF_ARMOR_TAG, armor.save(new CompoundTag()));
                ModNetwork.syncWolfArmorToTracking(wolf, armor);
                event.setCanceled(true);
                wolf.playSound(SoundEvents.SHIELD_BLOCK, 0.8F, 1.2F);
            } else {
                data.remove(WOLF_ARMOR_TAG);
                ModNetwork.syncWolfArmorToTracking(wolf, ItemStack.EMPTY);
                wolf.playSound(SoundEvents.ITEM_BREAK, 1.0F, 1.0F);
                event.setAmount(Math.max(0.0F, event.getAmount() - remainingDurability));
            }
        }

        @SubscribeEvent
        public static void onStartTracking(PlayerEvent.StartTracking event) {
            if (event.getTarget() instanceof Wolf wolf && event.getPlayer() instanceof ServerPlayer serverPlayer) {
                CompoundTag data = wolf.getPersistentData();
                if (data.contains(WOLF_ARMOR_TAG)) {
                    ModNetwork.syncWolfArmorToPlayer(serverPlayer, wolf, ItemStack.of(data.getCompound(WOLF_ARMOR_TAG)));
                }
            }
        }

        @SubscribeEvent
        public static void onBiomeLoad(BiomeLoadingEvent event) {
            Biome.BiomeCategory cat = event.getCategory();
            if (cat == Biome.BiomeCategory.SAVANNA) {
                event.getSpawns().getSpawner(MobCategory.CREATURE)
                        .add(new MobSpawnSettings.SpawnerData(ModEntities.ARMADILLO.get(), 10, 2, 3));
            }
            if (cat == Biome.BiomeCategory.MESA) {
                // Vanilla 1.21: badlands, eroded badlands and wooded badlands spawn armadillos (weight 6, 1-2)
                event.getSpawns().getSpawner(MobCategory.CREATURE)
                        .add(new MobSpawnSettings.SpawnerData(ModEntities.ARMADILLO.get(), 6, 1, 2));
            }
            if (cat == Biome.BiomeCategory.SWAMP) {
                event.getSpawns().getSpawner(MobCategory.MONSTER)
                        .add(new MobSpawnSettings.SpawnerData(ModEntities.BOGGED.get(), 30, 4, 4));
            }
            if (cat != Biome.BiomeCategory.NETHER && cat != Biome.BiomeCategory.THEEND && cat != Biome.BiomeCategory.NONE) {
                if (ModStructures.TRIAL_CHAMBER_PLACED != null) {
                    event.getGeneration().addFeature(GenerationStep.Decoration.UNDERGROUND_STRUCTURES, ModStructures.TRIAL_CHAMBER_PLACED);
                }
            }
        }
    }
}
