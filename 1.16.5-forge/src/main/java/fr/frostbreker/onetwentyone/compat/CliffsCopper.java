package fr.frostbreker.onetwentyone.compat;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;

import java.util.HashMap;
import java.util.Map;

/** The copper blocks of Caves and Cliffs Backport, by their names. */
public final class CliffsCopper {
    private static final String[] AGES = {"", "exposed_", "weathered_", "oxidized_"};
    private static final Map<Block, Integer> UNWAXED = new HashMap<>();
    private static final Map<Block, Integer> FULL = new HashMap<>();

    private CliffsCopper() {
    }

    private static void find() {
        if (!UNWAXED.isEmpty()) {
            return;
        }
        // Air is there without that mod too, so that this is done once.
        UNWAXED.put(Blocks.AIR, -1);
        for (int age = 0; age < AGES.length; age++) {
            String full = AGES[age] + (age == 0 ? "copper_block" : "copper");
            FULL.put(Cliffs.block(full), age);
            FULL.put(Cliffs.block("waxed_" + full), age);
            add(full, age);
            add(AGES[age] + "cut_copper", age);
            add(AGES[age] + "cut_copper_stairs", age);
            add(AGES[age] + "cut_copper_slab", age);
        }
        FULL.remove(Blocks.AIR);
    }

    private static void add(String name, int age) {
        Block block = Cliffs.block(name);
        if (block != Blocks.AIR) {
            UNWAXED.put(block, age);
        }
    }

    static int ageOf(Block block) {
        find();
        return UNWAXED.getOrDefault(block, -1);
    }

    /** The age of a full block, waxed or not, and -1 for anything else. */
    public static int ageOfFullBlock(Block block) {
        find();
        return FULL.getOrDefault(block, -1);
    }
}
