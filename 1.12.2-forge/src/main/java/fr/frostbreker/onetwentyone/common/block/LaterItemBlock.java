package fr.frostbreker.onetwentyone.common.block;

import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import net.minecraft.block.Block;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** Places a {@link LaterBlock} with all that is known of the click. */
public class LaterItemBlock extends ItemBlock {
    private EnumRarity rarity = EnumRarity.COMMON;
    private int burnTime = -1;

    public LaterItemBlock(Block block) {
        super(block);
    }

    public LaterItemBlock rarity(EnumRarity value) {
        this.rarity = value;
        return this;
    }

    /** In ticks. 0 keeps the item out of the furnace, although its block may be of wood. */
    public LaterItemBlock burnTime(int ticks) {
        this.burnTime = ticks;
        return this;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return this.rarity;
    }

    @Override
    public int getItemBurnTime(ItemStack stack) {
        return this.burnTime;
    }

    /** The block that the item places there. */
    protected LaterBlock blockFor(BlockItemUseContext context) {
        return (LaterBlock) this.block;
    }

    private static boolean givesWay(World level, BlockPos pos, BlockItemUseContext context) {
        IBlockState there = level.getBlockState(pos);
        return there.getBlock() instanceof LaterBlock later ? later.canBeReplaced(there, context) : there.getBlock().isReplaceable(level, pos);
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World level, BlockPos clicked, EnumHand hand, EnumFacing face, float x, float y, float z) {
        return this.block instanceof LaterBlock ? this.place(player, level, clicked, hand, face, new Vec3d(x, y, z)) : super.onItemUse(player, level, clicked, hand, face, x, y, z);
    }

    private EnumActionResult place(EntityPlayer player, World level, BlockPos clicked, EnumHand hand, EnumFacing face, Vec3d hit) {
        ItemStack stack = player.getHeldItem(hand);
        BlockItemUseContext context = new BlockItemUseContext(level, clicked, player, hand, stack, face, hit, true);
        BlockPos pos = clicked;
        if (!givesWay(level, clicked, context)) {
            pos = clicked.offset(face);
            context = new BlockItemUseContext(level, pos, player, hand, stack, face, hit.subtract(face.getXOffset(), face.getYOffset(), face.getZOffset()), false);
            if (!givesWay(level, pos, context)) {
                return EnumActionResult.FAIL;
            }
        }
        if (stack.isEmpty() || !player.canPlayerEdit(pos, face, stack) || level.isOutsideBuildHeight(pos)) {
            return EnumActionResult.FAIL;
        }
        LaterBlock placed = this.blockFor(context);
        IBlockState state = placed.getStateForPlacement(context);
        if (state == null || !((LaterBlock) state.getBlock()).canSurvive(state, level, pos)) {
            return EnumActionResult.FAIL;
        }
        for (AxisAlignedBB box : ((LaterBlock) state.getBlock()).getCollisionShape(state, level, pos).boxes()) {
            if (!level.checkNoEntityCollision(box.offset(pos))) {
                return EnumActionResult.FAIL;
            }
        }
        if (this.placeBlockAt(stack, player, level, pos, face, (float) hit.x, (float) hit.y, (float) hit.z, state)) {
            IBlockState now = level.getBlockState(pos);
            SoundType sound = now.getBlock().getSoundType(now, level, pos, player);
            level.playSound(player, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
            stack.shrink(1);
        }
        return EnumActionResult.SUCCESS;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean canPlaceBlockOnSide(World level, BlockPos pos, EnumFacing side, EntityPlayer player, ItemStack stack) {
        // The server decides, since the state that the block takes there is not known yet.
        return this.block instanceof LaterBlock || super.canPlaceBlockOnSide(level, pos, side, player, stack);
    }
}
