package fr.frostbreker.onetwentyone;

import fr.frostbreker.frostbackport.api.ArmorTrimApi;
import fr.frostbreker.frostbackport.api.BackportCapabilities;
import fr.frostbreker.onetwentyone.block.tile.TileEntityCrafter;
import fr.frostbreker.onetwentyone.block.tile.TileEntityTrialSpawner;
import fr.frostbreker.onetwentyone.block.tile.TileEntityVault;
import fr.frostbreker.onetwentyone.entity.EntityArmadillo;
import fr.frostbreker.onetwentyone.entity.EntityBogged;
import fr.frostbreker.onetwentyone.entity.EntityWindCharge;
import fr.frostbreker.onetwentyone.gui.ModGuiHandler;
import fr.frostbreker.onetwentyone.init.ModBlocks;
import fr.frostbreker.onetwentyone.init.ModItems;
import fr.frostbreker.onetwentyone.network.ModNetwork;
import fr.frostbreker.onetwentyone.worldgen.TrialChamberWorldGen;
import net.minecraft.block.BlockDispenser;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IProjectile;
import net.minecraft.init.Biomes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.oredict.OreDictionary;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = OneTwentyOneMod.MOD_ID, name = "OneTwentyOneBackport", version = "1.0.2-1.12.2",
        acceptedMinecraftVersions = "[1.12.2]", dependencies = "required-after:frostbackport@[1.0.1,)")
public class OneTwentyOneMod {
    public static final String MOD_ID = "onetwentyone";
    public static final Logger LOGGER = LogManager.getLogger(MOD_ID);

    @Mod.Instance(MOD_ID)
    public static OneTwentyOneMod instance;

    public static final CreativeTabs TAB = new CreativeTabs("onetwentyone") {
        @Override
        public ItemStack createIcon() {
            return new ItemStack(ModItems.MACE);
        }
    };

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        ModNetwork.register();
        GameRegistry.registerTileEntity(TileEntityCrafter.class, id("crafter"));
        GameRegistry.registerTileEntity(TileEntityTrialSpawner.class, id("trial_spawner"));
        GameRegistry.registerTileEntity(TileEntityVault.class, id("vault"));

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

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, new ModGuiHandler());
        ModBlocks.initCopperWeathering();
        fr.frostbreker.onetwentyone.init.ModEffects.registerBrewingRecipes();
        GameRegistry.registerWorldGenerator(new TrialChamberWorldGen(), 10);

        ArmorTrimApi.registerPattern(id("bolt"), () -> ModItems.BOLT_TRIM_TEMPLATE);
        ArmorTrimApi.registerPattern(id("flow"), () -> ModItems.FLOW_TRIM_TEMPLATE);

        net.minecraftforge.common.util.EnumHelper.addEnum(net.minecraft.tileentity.BannerPattern.class,
                "ONETWENTYONE_FLOW", new Class<?>[]{String.class, String.class, ItemStack.class},
                "onetwentyone_flow", "flw", new ItemStack(ModItems.FLOW_BANNER_PATTERN));
        net.minecraftforge.common.util.EnumHelper.addEnum(net.minecraft.tileentity.BannerPattern.class,
                "ONETWENTYONE_GUSTER", new Class<?>[]{String.class, String.class, ItemStack.class},
                "onetwentyone_guster", "gus", new ItemStack(ModItems.GUSTER_BANNER_PATTERN));

        OreDictionary.registerOre("potterySherd", ModItems.FLOW_POTTERY_SHERD);
        OreDictionary.registerOre("potterySherd", ModItems.GUSTER_POTTERY_SHERD);
        OreDictionary.registerOre("potterySherd", ModItems.SCRAPE_POTTERY_SHERD);
        OreDictionary.registerOre("trimTemplate", ModItems.BOLT_TRIM_TEMPLATE);
        OreDictionary.registerOre("trimTemplate", ModItems.FLOW_TRIM_TEMPLATE);

        EntityRegistry.addSpawn(EntityArmadillo.class, 10, 2, 3, EnumCreatureType.CREATURE, Biomes.SAVANNA, Biomes.SAVANNA_PLATEAU, Biomes.MUTATED_SAVANNA, Biomes.MUTATED_SAVANNA_ROCK);
        EntityRegistry.addSpawn(EntityArmadillo.class, 6, 1, 2, EnumCreatureType.CREATURE, Biomes.MESA, Biomes.MESA_ROCK, Biomes.MUTATED_MESA);
        EntityRegistry.addSpawn(EntityBogged.class, 30, 4, 4, EnumCreatureType.MONSTER, Biomes.SWAMPLAND, Biomes.MUTATED_SWAMPLAND);

        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(ModItems.WIND_CHARGE, new BehaviorProjectileDispense() {
            @Override
            protected IProjectile getProjectileEntity(World worldIn, IPosition position, ItemStack stackIn) {
                EntityWindCharge proj = new EntityWindCharge(worldIn);
                proj.setPosition(position.getX(), position.getY(), position.getZ());
                return proj;
            }
        });

        LOGGER.info("OneTwentyOneBackport 1.12.2 initialized!");
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
