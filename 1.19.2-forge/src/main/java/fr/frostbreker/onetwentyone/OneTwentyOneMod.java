package fr.frostbreker.onetwentyone;

import com.mojang.logging.LogUtils;
import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.entity.WindChargeProjectile;
import fr.frostbreker.onetwentyone.init.ModBlockEntities;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModCreativeTabs;
import fr.frostbreker.onetwentyone.init.ModEffects;
import fr.frostbreker.onetwentyone.init.ModEnchantments;
import fr.frostbreker.onetwentyone.init.ModEntities;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.init.ModMenuTypes;
import fr.frostbreker.onetwentyone.init.ModPaintings;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.init.ModStructures;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.AbstractProjectileDispenseBehavior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(OneTwentyOneMod.MOD_ID)
public class OneTwentyOneMod {
    public static final String MOD_ID = "onetwentyone";
    public static final Logger LOGGER = LogUtils.getLogger();

    public OneTwentyOneMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        ModBlocks.register(modEventBus);
        ModItems.register(modEventBus);
        fr.frostbreker.onetwentyone.init.ModBannerPatterns.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenuTypes.register(modEventBus);
        ModEntities.register(modEventBus);
        ModEnchantments.register(modEventBus);
        ModEffects.register(modEventBus);
        ModSounds.register(modEventBus);
        ModPaintings.register(modEventBus);
        ModStructures.register(modEventBus);
        ModCreativeTabs.register(modEventBus);

        modEventBus.addListener(this::commonSetup);

        registerFeatures();
    }

    private void registerFeatures() {
        BackportCapabilities.registerFeature("onetwentyone:copper_blocks");
        BackportCapabilities.registerFeature("onetwentyone:tuff_blocks");
        BackportCapabilities.registerFeature("onetwentyone:crafter");
        BackportCapabilities.registerFeature("onetwentyone:mace");
        BackportCapabilities.registerFeature("onetwentyone:wind_charge");
        BackportCapabilities.registerFeature("onetwentyone:trial_chambers");
        BackportCapabilities.registerFeature("onetwentyone:breeze");
        BackportCapabilities.registerFeature("onetwentyone:bogged");
        BackportCapabilities.registerFeature("onetwentyone:armadillo");
        // Disabled mob features stop natural, structure and spawner spawns (handled by FrostBackportLib)
        BackportCapabilities.bindEntity("onetwentyone:breeze", id("breeze"));
        BackportCapabilities.bindEntity("onetwentyone:bogged", id("bogged"));
        BackportCapabilities.bindEntity("onetwentyone:armadillo", id("armadillo"));
        BackportCapabilities.registerFeature("onetwentyone:trims");
        BackportCapabilities.registerFeature("onetwentyone:sherds");
        BackportCapabilities.registerFeature("onetwentyone:music_discs");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ModNetwork.register();
            ModBlocks.initCopperWeathering();
            ModEffects.registerBrewingRecipes();
            ArmorTrimApi.registerPattern(id("bolt"), ModItems.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE);
            ArmorTrimApi.registerPattern(id("flow"), ModItems.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE);
            DispenserBlock.registerBehavior(ModItems.WIND_CHARGE.get(), new AbstractProjectileDispenseBehavior() {
                @Override
                protected Projectile getProjectile(Level level, Position pos, ItemStack stack) {
                    WindChargeProjectile projectile = new WindChargeProjectile(ModEntities.WIND_CHARGE.get(), level);
                    projectile.setPos(pos.x(), pos.y(), pos.z());
                    projectile.setItem(stack);
                    return projectile;
                }
            });
            LOGGER.info("OneTwentyOneBackport initialized with FrostBackportLib!");
        });
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
