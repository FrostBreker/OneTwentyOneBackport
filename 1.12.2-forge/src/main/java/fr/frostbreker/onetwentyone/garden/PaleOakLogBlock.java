package fr.frostbreker.onetwentyone.garden;

import fr.frostbreker.onetwentyone.advancement.Progress;
import fr.frostbreker.onetwentyone.common.block.ModPillar;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.Block;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/** A pale oak log or wood. An axe takes the bark off. */
public class PaleOakLogBlock extends ModPillar {
    @Nullable
    private final Supplier<? extends Block> stripped;

    public PaleOakLogBlock(@Nullable Supplier<? extends Block> stripped, MapColor top, Props properties) {
        super(properties, top, true);
        this.stripped = stripped;
    }

    @Override
    public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float x, float y, float z) {
        ItemStack stack = player.getHeldItem(hand);
        if (this.stripped == null || !Later.isAxe(stack) || !player.canPlayerEdit(pos, facing, stack)) {
            return false;
        }
        level.playSound(player, pos, ModSounds.AXE_STRIP.get(), SoundCategory.BLOCKS, 1.0F, 1.0F);
        if (!level.isRemote) {
            level.setBlockState(pos, this.stripped.get().getDefaultState().withProperty(AXIS, state.getValue(AXIS)), 11);
            GameEvent.post(level, player, GameEvent.BLOCK_CHANGE, pos);
            C.hurtAndBreak(stack, 1, player, hand);
        }
        return true;
    }

    @Override
    public void onBlockPlacedBy(World level, BlockPos pos, IBlockState state, EntityLivingBase placer, ItemStack stack) {
        super.onBlockPlacedBy(level, pos, state, placer, stack);
        if (level.isRemote || !(placer instanceof EntityPlayer player)) {
            return;
        }
        for (EnumFacing.AxisDirection side : EnumFacing.AxisDirection.values()) {
            BlockPos heart = pos.offset(EnumFacing.getFacingFromAxis(side, state.getValue(AXIS)));
            IBlockState there = level.getBlockState(heart);
            if (there.getBlock() == PaleGarden.CREAKING_HEART.get() && there.getValue(CreakingHeartBlock.AXIS) == state.getValue(AXIS) && CreakingHeartBlock.isRooted(there, level, heart)) {
                Progress.grant(player, "adventure/heart_transplanter");
            }
        }
    }
}
