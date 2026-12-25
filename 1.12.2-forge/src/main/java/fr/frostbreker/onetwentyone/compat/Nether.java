package fr.frostbreker.onetwentyone.compat;

import fr.frostbreker.onetwentyone.common.compat.ForgeSoundType;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.common.util.EnumHelper;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/** What version 1.16 brought: this version only has it with NetherUpdate Backport. */
public final class Nether {
    private static final String MOD = "netherite";
    /** The tools of netherite, also when that mod is not there. */
    public static final Item.ToolMaterial TOOLS = EnumHelper.addToolMaterial("ONETWENTYONE_NETHERITE", 4, 2031, 9.0F, 4.0F, 15);
    public static final SoundType CHAIN = sounds("chain", SoundType.METAL);
    public static final SoundType LANTERN = sounds("lantern", SoundType.METAL);

    private Nether() {
    }

    public static boolean isLoaded() {
        return Loader.isModLoaded(MOD);
    }

    /** Air without that mod. */
    public static Block block(String name) {
        ResourceLocation id = new ResourceLocation(MOD, name);
        return ForgeRegistries.BLOCKS.containsKey(id) ? ForgeRegistries.BLOCKS.getValue(id) : Blocks.AIR;
    }

    /** Air without that mod. */
    public static Item item(String name) {
        ResourceLocation id = new ResourceLocation(MOD, name);
        return ForgeRegistries.ITEMS.containsKey(id) ? ForgeRegistries.ITEMS.getValue(id) : Items.AIR;
    }

    public static SoundEvent sound(String name, SoundEvent without) {
        ResourceLocation id = new ResourceLocation(MOD, name);
        return ForgeRegistries.SOUND_EVENTS.containsKey(id) ? ForgeRegistries.SOUND_EVENTS.getValue(id) : without;
    }

    private static SoundType sounds(String name, SoundType without) {
        return new ForgeSoundType(1.0F, 1.0F, () -> sound("block." + name + ".break", without.getBreakSound()), () -> sound("block." + name + ".step", without.getStepSound()),
                () -> sound("block." + name + ".place", without.getPlaceSound()), () -> sound("block." + name + ".hit", without.getHitSound()),
                () -> sound("block." + name + ".fall", without.getFallSound()));
    }

    /** Not the brutes: they always have an axe. */
    public static boolean isPiglin(Entity entity) {
        return entity.getClass().getSimpleName().equals("EntityPiglin");
    }

    /** The strider of the other backport has a public question for its saddle, but nothing to take it off. */
    public static boolean isSaddledStrider(Entity entity) {
        return entity.getClass().getSimpleName().equals("EntityStrider") && entity.writeToNBT(new NBTTagCompound()).getBoolean("Saddle");
    }

    public static void unsaddleStrider(Entity entity) {
        NBTTagCompound tag = entity.writeToNBT(new NBTTagCompound());
        tag.setBoolean("Saddle", false);
        entity.readFromNBT(tag);
    }
}
