package fr.frostbreker.onetwentyone.common.compat;

import fr.frostbreker.onetwentyone.init.ModParticles;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumParticleTypes;

/** The particles of the game, under the names of the later versions. */
public final class ParticleTypes {
    public static final ParticleType BUBBLE = ParticleType.of(EnumParticleTypes.WATER_BUBBLE);
    public static final ParticleType CRIT = ParticleType.of(EnumParticleTypes.CRIT);
    public static final ParticleType DAMAGE_INDICATOR = ParticleType.of(EnumParticleTypes.DAMAGE_INDICATOR);
    public static final ParticleType FLAME = ParticleType.of(EnumParticleTypes.FLAME);
    public static final ParticleType HAPPY_VILLAGER = ParticleType.of(EnumParticleTypes.VILLAGER_HAPPY);
    public static final ParticleType ITEM_SLIME = ParticleType.of(EnumParticleTypes.SLIME);
    public static final ParticleType POOF = ParticleType.of(EnumParticleTypes.EXPLOSION_NORMAL);
    public static final ParticleType SMOKE = ParticleType.of(EnumParticleTypes.SMOKE_NORMAL);
    public static final ParticleType SOUL_FIRE_FLAME = ModParticles.SOUL_FIRE_FLAME;

    private ParticleTypes() {
    }

    public static ParticleType block(IBlockState state) {
        return ParticleType.of(EnumParticleTypes.BLOCK_CRACK, Block.getStateId(state));
    }

    public static ParticleType fallingDust(IBlockState state) {
        return ParticleType.of(EnumParticleTypes.FALLING_DUST, Block.getStateId(state));
    }

    public static ParticleType item(ItemStack stack) {
        return ParticleType.of(EnumParticleTypes.ITEM_CRACK, Item.getIdFromItem(stack.getItem()), stack.getMetadata());
    }
}
