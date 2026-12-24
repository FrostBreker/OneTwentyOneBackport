package fr.frostbreker.onetwentyone.compat;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SoundType;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.particles.BasicParticleType;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleType;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraftforge.common.util.ForgeSoundType;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

import java.lang.reflect.Method;
import java.util.Optional;
import java.util.function.Supplier;

/** What version 1.17 brought: this version only has it with Caves and Cliffs Backport. */
public final class Cliffs {
    private static Optional<Method> glowing;
    private static final String MOD = "cavesandcliffs";
    public static final SoundType COPPER = sounds("copper", SoundType.METAL);
    public static final SoundType TUFF = sounds("tuff", SoundType.STONE);
    public static final SoundType MOSS = sounds("moss", SoundType.GRASS);
    public static final SoundType MOSS_CARPET = sounds("moss_carpet", SoundType.WOOL);

    private Cliffs() {
    }

    public static boolean isLoaded() {
        return ModList.get().isLoaded(MOD);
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

    public static IParticleData particle(String name, BasicParticleType without) {
        ParticleType<?> type = ForgeRegistries.PARTICLE_TYPES.getValue(id(name));
        return type instanceof BasicParticleType ? (BasicParticleType) type : without;
    }

    public static SoundEvent axeScrape() {
        return sound("item.axe.scrape", SoundEvents.AXE_STRIP);
    }

    public static SoundEvent axeWaxOff() {
        return sound("item.axe.wax_off", SoundEvents.AXE_STRIP);
    }

    public static SoundEvent waxOn() {
        return sound("item.honeycomb.wax_on", SoundEvents.HONEY_BLOCK_PLACE);
    }

    private static SoundType sounds(String name, SoundType without) {
        return new ForgeSoundType(1.0F, 1.0F, lazy(name + ".break", without::getBreakSound), lazy(name + ".step", without::getStepSound), lazy(name + ".place", without::getPlaceSound),
                lazy(name + ".hit", without::getHitSound), lazy(name + ".fall", without::getFallSound));
    }

    private static Supplier<SoundEvent> lazy(String name, Supplier<SoundEvent> without) {
        return () -> sound("block." + name, without.get());
    }

    /** Whether Caves and Cliffs Backport made the text of a sign glow. */
    public static boolean isGlowing(TileEntity sign) {
        if (glowing == null) {
            Method found = null;
            try {
                found = Class.forName("fr.frostbreker.cavesandcliffs.block.GlowingSign").getMethod("cavesandcliffs$isGlowing");
            } catch (ReflectiveOperationException absent) {
                // The mod is not there, or has no such signs.
            }
            glowing = Optional.ofNullable(found);
        }
        try {
            return glowing.isPresent() && glowing.get().getDeclaringClass().isInstance(sign) && (Boolean) glowing.get().invoke(sign);
        } catch (ReflectiveOperationException broken) {
            return false;
        }
    }
}
