package fr.frostbreker.onetwentyone.event;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.block.CopperWeatheringHelper;
import fr.frostbreker.onetwentyone.entity.ArmadilloEntity;
import fr.frostbreker.onetwentyone.entity.BoggedEntity;
import fr.frostbreker.onetwentyone.entity.BreezeEntity;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModStructures;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.DoorBlock;
import net.minecraft.entity.EntityClassification;
import net.minecraft.entity.passive.WolfEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.state.properties.DoubleBlockHalf;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.MobSpawnInfo;
import net.minecraft.world.gen.GenerationStage;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BiomeLoadingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Optional;

public final class ModEvents {
    public static final String WOLF_ARMOR_TAG = "onetwentyone_wolf_armor";

    private ModEvents() {}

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
        @SubscribeEvent
        public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
            World level = event.getWorld();
            BlockPos pos = event.getPos();
            BlockState state = level.getBlockState(pos);
            ItemStack stack = event.getItemStack();
            PlayerEntity player = event.getPlayer();

            if (stack.getItem() == Items.HONEYCOMB) {
                Optional<Block> waxed = CopperWeatheringHelper.getWaxed(state.getBlock());
                if (waxed.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, waxed.get());
                        level.playSound(null, pos, SoundEvents.HONEY_BLOCK_PLACE, SoundCategory.BLOCKS, 1.0F, 1.2F);
                        if (!player.abilities.instabuild) stack.shrink(1);
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(ActionResultType.sidedSuccess(level.isClientSide));
                }
            } else if (stack.getItem() instanceof AxeItem) {
                Optional<Block> unwaxed = CopperWeatheringHelper.getUnwaxed(state.getBlock());
                if (unwaxed.isPresent()) {
                    if (!level.isClientSide) {
                        replaceCopperBlock(level, pos, state, unwaxed.get());
                        level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundCategory.BLOCKS, 1.0F, 1.2F);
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
                        level.playSound(null, pos, SoundEvents.AXE_STRIP, SoundCategory.BLOCKS, 1.0F, 1.0F);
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
                level.setBlock(lowerPos, CopperWeatheringHelper.copyProperties(lowerOld, newBlock), 18);
                level.setBlock(lowerPos.above(), CopperWeatheringHelper.copyProperties(upperOld, newBlock), 18);
            } else {
                level.setBlock(pos, CopperWeatheringHelper.copyProperties(oldState, newBlock), 11);
            }
        }

        @SubscribeEvent
        public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
            if (!(event.getTarget() instanceof WolfEntity)) return;
            WolfEntity wolf = (WolfEntity) event.getTarget();
            PlayerEntity player = event.getPlayer();
            if (!wolf.isTame() || wolf.isBaby() || !wolf.isOwnedBy(player)) return;

            ItemStack held = event.getItemStack();
            CompoundNBT data = wolf.getPersistentData();
            boolean hasArmor = data.contains(WOLF_ARMOR_TAG);

            if (!hasArmor && held.getItem() == ModItems.WOLF_ARMOR.get()) {
                if (!event.getWorld().isClientSide) {
                    ItemStack copy = held.copy();
                    copy.setCount(1);
                    data.put(WOLF_ARMOR_TAG, copy.save(new CompoundNBT()));
                    ModNetwork.syncWolfArmorToTracking(wolf, copy);
                    if (!player.abilities.instabuild) held.shrink(1);
                    wolf.playSound(SoundEvents.ARMOR_EQUIP_GENERIC, 1.0F, 1.0F);
                }
                event.setCanceled(true);
                event.setCancellationResult(ActionResultType.sidedSuccess(event.getWorld().isClientSide));
            } else if (hasArmor && held.getItem() == ModItems.ARMADILLO_SCUTE.get()) {
                ItemStack armor = ItemStack.of(data.getCompound(WOLF_ARMOR_TAG));
                if (armor.isDamaged()) {
                    if (!event.getWorld().isClientSide) {
                        armor.setDamageValue(Math.max(0, armor.getDamageValue() - 8));
                        data.put(WOLF_ARMOR_TAG, armor.save(new CompoundNBT()));
                        ModNetwork.syncWolfArmorToTracking(wolf, armor);
                        if (!player.abilities.instabuild) held.shrink(1);
                        wolf.playSound(SoundEvents.ANVIL_USE, 0.6F, 1.4F);
                    }
                    event.setCanceled(true);
                    event.setCancellationResult(ActionResultType.sidedSuccess(event.getWorld().isClientSide));
                }
            } else if (hasArmor && held.getItem() == Items.SHEARS) {
                if (!event.getWorld().isClientSide) {
                    ItemStack armor = ItemStack.of(data.getCompound(WOLF_ARMOR_TAG));
                    data.remove(WOLF_ARMOR_TAG);
                    ModNetwork.syncWolfArmorToTracking(wolf, ItemStack.EMPTY);
                    wolf.spawnAtLocation(armor);
                    wolf.playSound(SoundEvents.SHEEP_SHEAR, 1.0F, 1.0F);
                    held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(event.getHand()));
                }
                event.setCanceled(true);
                event.setCancellationResult(ActionResultType.sidedSuccess(event.getWorld().isClientSide));
            }
        }

        @SubscribeEvent
        public static void onLivingDamage(LivingDamageEvent event) {
            if (!(event.getEntity() instanceof WolfEntity) || event.getEntity().level.isClientSide) return;
            WolfEntity wolf = (WolfEntity) event.getEntity();
            CompoundNBT data = wolf.getPersistentData();
            if (!data.contains(WOLF_ARMOR_TAG) || event.getSource().isBypassArmor()) return;

            ItemStack armor = ItemStack.of(data.getCompound(WOLF_ARMOR_TAG));
            int dmg = Math.max(1, (int) Math.ceil(event.getAmount()));
            int rem = armor.getMaxDamage() - armor.getDamageValue();
            if (dmg < rem) {
                armor.setDamageValue(armor.getDamageValue() + dmg);
                data.put(WOLF_ARMOR_TAG, armor.save(new CompoundNBT()));
                ModNetwork.syncWolfArmorToTracking(wolf, armor);
                event.setCanceled(true);
                wolf.playSound(SoundEvents.SHIELD_BLOCK, 0.8F, 1.2F);
            } else {
                data.remove(WOLF_ARMOR_TAG);
                ModNetwork.syncWolfArmorToTracking(wolf, ItemStack.EMPTY);
                wolf.playSound(SoundEvents.ITEM_BREAK, 1.0F, 1.0F);
                event.setAmount(Math.max(0.0F, event.getAmount() - rem));
            }
        }

        @SubscribeEvent
        public static void onStartTracking(PlayerEvent.StartTracking event) {
            if (event.getTarget() instanceof WolfEntity && event.getPlayer() instanceof ServerPlayerEntity) {
                WolfEntity wolf = (WolfEntity) event.getTarget();
                CompoundNBT data = wolf.getPersistentData();
                if (data.contains(WOLF_ARMOR_TAG)) {
                    ModNetwork.syncWolfArmorToPlayer((ServerPlayerEntity) event.getPlayer(), wolf, ItemStack.of(data.getCompound(WOLF_ARMOR_TAG)));
                }
            }
        }

        @SubscribeEvent
        public static void onBiomeLoad(BiomeLoadingEvent event) {
            Biome.Category cat = event.getCategory();
            if (cat == Biome.Category.SAVANNA) {
                event.getSpawns().getSpawner(EntityClassification.CREATURE)
                        .add(new MobSpawnInfo.Spawners(ModEntities.ARMADILLO.get(), 10, 2, 3));
            }
            if (cat == Biome.Category.MESA) {
                // Vanilla 1.21: badlands, eroded badlands and wooded badlands spawn armadillos (weight 6, 1-2)
                event.getSpawns().getSpawner(EntityClassification.CREATURE)
                        .add(new MobSpawnInfo.Spawners(ModEntities.ARMADILLO.get(), 6, 1, 2));
            }
            if (cat == Biome.Category.SWAMP) {
                event.getSpawns().getSpawner(EntityClassification.MONSTER)
                        .add(new MobSpawnInfo.Spawners(ModEntities.BOGGED.get(), 30, 4, 4));
            }
            if (cat != Biome.Category.NETHER && cat != Biome.Category.THEEND && cat != Biome.Category.NONE) {
                if (ModStructures.TRIAL_CHAMBER_CONFIGURED != null) {
                    event.getGeneration().addFeature(GenerationStage.Decoration.UNDERGROUND_STRUCTURES, ModStructures.TRIAL_CHAMBER_CONFIGURED);
                }
            }
        }
    }
}
