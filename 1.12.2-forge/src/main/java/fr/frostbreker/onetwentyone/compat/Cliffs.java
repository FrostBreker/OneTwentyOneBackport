package fr.frostbreker.onetwentyone.compat;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.ForgeSoundType;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.oredict.OreDictionary;

import javax.annotation.Nullable;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.function.Supplier;

/** What version 1.17 brought: this version only has it with Caves and Cliffs Backport. */
public final class Cliffs {
    private static final String MOD = "cavesandcliffs";
    public static final SoundType COPPER = sounds("copper", SoundType.METAL);
    public static final SoundType TUFF = sounds("tuff", SoundType.STONE);
    public static final SoundType MOSS = sounds("moss", SoundType.PLANT);
    public static final SoundType MOSS_CARPET = sounds("moss_carpet", SoundType.CLOTH);
    private static @Nullable Method glowing;
    private static boolean searched;

    private Cliffs() {
    }

    public static boolean isLoaded() {
        return Loader.isModLoaded(MOD);
    }

    private static ResourceLocation id(String name) {
        return new ResourceLocation(MOD, name);
    }

    public static Block block(String name, Block without) {
        return ForgeRegistries.BLOCKS.containsKey(id(name)) ? ForgeRegistries.BLOCKS.getValue(id(name)) : without;
    }

    /** Air without that mod. */
    public static Block block(String name) {
        return block(name, Blocks.AIR);
    }

    /** Air without that mod. */
    public static Item item(String name) {
        return ForgeRegistries.ITEMS.containsKey(id(name)) ? ForgeRegistries.ITEMS.getValue(id(name)) : Items.AIR;
    }

    public static SoundEvent sound(String name, SoundEvent without) {
        return ForgeRegistries.SOUND_EVENTS.containsKey(id(name)) ? ForgeRegistries.SOUND_EVENTS.getValue(id(name)) : without;
    }

    public static SoundEvent axeScrape() {
        return sound("item.axe.scrape", SoundEvents.BLOCK_ANVIL_LAND);
    }

    public static SoundEvent axeWaxOff() {
        return sound("item.axe.wax_off", SoundEvents.BLOCK_WOOD_BREAK);
    }

    public static SoundEvent waxOn() {
        return sound("item.honeycomb.wax_on", SoundEvents.BLOCK_SLIME_PLACE);
    }

    /** Honeycomb came with 1.15: as in Caves and Cliffs Backport a slime ball is the wax, and so is the honeycomb of any mod. */
    public static boolean isWax(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return stack.getItem() == Items.SLIME_BALL || Arrays.stream(OreDictionary.getOreIDs(stack)).anyMatch(id -> OreDictionary.getOreName(id).equals("honeycomb"));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void particles(String method, World level, BlockPos pos, String name, @Nullable EnumFacing.Axis axis, int from, int to) {
        if (!isLoaded()) {
            return;
        }
        try {
            Class<?> type = Class.forName("fr.frostbreker.cavesandcliffs.util.CaveParticle");
            Object particle = Enum.valueOf((Class) type, name);
            if (axis == null) {
                type.getMethod(method, World.class, BlockPos.class, type, int.class, int.class).invoke(null, level, pos, particle, from, to);
            } else {
                type.getMethod(method, World.class, BlockPos.class, EnumFacing.Axis.class, double.class, type, int.class, int.class).invoke(null, level, pos, axis, 0.125D, particle, from, to);
            }
        } catch (ReflectiveOperationException | IllegalArgumentException other) {
            OneTwentyOneMod.LOGGER.debug("No particle {}", name, other);
        }
    }

    /** Particles of 1.17 on the six sides of a block: WAX_ON, WAX_OFF, SCRAPE or ELECTRIC_SPARK. */
    public static void onFaces(World level, BlockPos pos, String particle) {
        particles("onFaces", level, pos, particle, null, 3, 5);
    }

    /** Electric sparks along a rod. */
    public static void sparks(World level, BlockPos pos, EnumFacing.Axis axis, int from, int to) {
        particles("alongAxis", level, pos, "ELECTRIC_SPARK", axis, from, to);
    }

    /** Tells the copper of that mod about more blocks: it ages, waxes and cleans them like its own. */
    public static void copper(String method, Object... blocks) {
        if (isLoaded()) {
            try {
                Class<?> copper = Class.forName("fr.frostbreker.cavesandcliffs.block.Copper");
                if (method.equals("chain")) {
                    copper.getMethod(method, Block[].class).invoke(null, (Object) Arrays.copyOf(blocks, blocks.length, Block[].class));
                } else {
                    copper.getMethod(method, Block.class, Block.class).invoke(null, blocks);
                }
            } catch (ReflectiveOperationException other) {
                OneTwentyOneMod.LOGGER.warn("Caves and Cliffs Backport has other copper", other);
            }
        }
    }

    private static SoundType sounds(String name, SoundType without) {
        return new ForgeSoundType(1.0F, 1.0F, lazy(name + ".break", without.getBreakSound()), lazy(name + ".step", without.getStepSound()), lazy(name + ".place", without.getPlaceSound()),
                lazy(name + ".hit", without.getHitSound()), lazy(name + ".fall", without.getFallSound()));
    }

    private static Supplier<SoundEvent> lazy(String name, SoundEvent without) {
        return () -> sound("block." + name, without);
    }

    /** Whether Caves and Cliffs Backport made the text of a sign glow. */
    public static boolean isGlowing(TileEntity sign) {
        if (!searched) {
            searched = true;
            try {
                glowing = Class.forName("fr.frostbreker.cavesandcliffs.event.BlockEvents").getMethod("isGlowing", TileEntity.class);
            } catch (ReflectiveOperationException absent) {
                // The mod is not there, or has no such signs.
            }
        }
        try {
            return glowing != null && (Boolean) glowing.invoke(null, sign);
        } catch (ReflectiveOperationException broken) {
            return false;
        }
    }
}
