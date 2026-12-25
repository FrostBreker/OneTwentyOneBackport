package fr.frostbreker.onetwentyone.common.block;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Makes a double slab when it is used on the other half. */
public class ItemModSlab extends ItemBlock {
    public ItemModSlab(Block block) {
        super(block);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World level, BlockPos pos, EnumHand hand, EnumFacing facing, float x, float y, float z) {
        ItemStack stack = player.getHeldItem(hand);
        if (!stack.isEmpty() && player.canPlayerEdit(pos.offset(facing), facing, stack)) {
            ModSlab.Type clicked = this.half(level, pos);
            if (clicked == ModSlab.Type.BOTTOM && facing == EnumFacing.UP || clicked == ModSlab.Type.TOP && facing == EnumFacing.DOWN) {
                return this.fill(player, level, pos, stack);
            }
            if (this.half(level, pos.offset(facing)) != null) {
                return this.fill(player, level, pos.offset(facing), stack);
            }
        }
        return super.onItemUse(player, level, pos, hand, facing, x, y, z);
    }

    /** The half of this slab at a position, or null for another block or the double slab. */
    private ModSlab.Type half(World level, BlockPos pos) {
        IBlockState state = level.getBlockState(pos);
        return state.getBlock() == this.block && state.getValue(ModSlab.TYPE) != ModSlab.Type.DOUBLE ? state.getValue(ModSlab.TYPE) : null;
    }

    private EnumActionResult fill(EntityPlayer player, World level, BlockPos pos, ItemStack stack) {
        IBlockState full = this.block.getDefaultState().withProperty(ModSlab.TYPE, ModSlab.Type.DOUBLE);
        if (!level.checkNoEntityCollision(Block.FULL_BLOCK_AABB.offset(pos)) || !level.setBlockState(pos, full, 11)) {
            return EnumActionResult.FAIL;
        }
        SoundType sound = this.block.getSoundType(full, level, pos, player);
        level.playSound(player, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        stack.shrink(1);
        if (player instanceof EntityPlayerMP serverPlayer) {
            CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, pos, stack);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean canPlaceBlockOnSide(World level, BlockPos pos, EnumFacing side, EntityPlayer player, ItemStack stack) {
        ModSlab.Type clicked = this.half(level, pos);
        return clicked == ModSlab.Type.BOTTOM && side == EnumFacing.UP || clicked == ModSlab.Type.TOP && side == EnumFacing.DOWN
                || this.half(level, pos.offset(side)) != null || super.canPlaceBlockOnSide(level, pos, side, player, stack);
    }
}
