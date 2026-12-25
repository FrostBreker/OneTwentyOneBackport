package fr.frostbreker.onetwentyone.garden.sign;

import fr.frostbreker.onetwentyone.common.compat.BlockItemUseContext;
import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.BlockStandingSign;
import net.minecraft.block.BlockWallSign;
import net.minecraft.block.SoundType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/** Places a sign on the ground or on a wall and opens its text. */
public class PaleOakSignItem extends ModItem {
    protected final Supplier<Block> standing;
    protected final Supplier<Block> wall;

    public PaleOakSignItem(Supplier<Block> standing, Supplier<Block> wall, ItemProps properties) {
        super(properties);
        this.standing = standing;
        this.wall = wall;
    }

    /** The sign for this place, or null if it does not hold there. */
    protected @Nullable IBlockState stateFor(BlockItemUseContext context) {
        EnumFacing side = context.replacingClickedOnBlock() ? EnumFacing.UP : context.getClickedFace();
        if (side == EnumFacing.UP) {
            int rotation = MathHelper.floor((context.getRotation() + 180.0F) * 16.0F / 360.0F + 0.5D) & 15;
            return context.getLevel().getBlockState(context.getClickedPos().down()).getMaterial().isSolid()
                    ? this.standing.get().getDefaultState().withProperty(BlockStandingSign.ROTATION, rotation) : null;
        }
        return side == EnumFacing.DOWN || !context.getLevel().getBlockState(context.getClickedPos().offset(side.getOpposite())).getMaterial().isSolid() ? null
                : this.wall.get().getDefaultState().withProperty(BlockWallSign.FACING, side);
    }

    protected void onPlaced(BlockItemUseContext context, TileEntitySign sign) {
    }

    @Override
    public EnumActionResult onItemUse(EntityPlayer player, World level, BlockPos clicked, EnumHand hand, EnumFacing face, float x, float y, float z) {
        ItemStack stack = player.getHeldItem(hand);
        boolean replaces = level.getBlockState(clicked).getBlock().isReplaceable(level, clicked);
        BlockPos pos = replaces ? clicked : clicked.offset(face);
        if (stack.isEmpty() || !player.canPlayerEdit(pos, face, stack) || !level.getBlockState(pos).getBlock().isReplaceable(level, pos)) {
            return EnumActionResult.FAIL;
        }
        BlockItemUseContext context = new BlockItemUseContext(level, pos, player, hand, stack, face, new Vec3d(x, y, z), replaces);
        IBlockState state = this.stateFor(context);
        if (state == null || !level.setBlockState(pos, state, 11)) {
            return EnumActionResult.FAIL;
        }
        SoundType sound = state.getBlock().getSoundType(state, level, pos, player);
        level.playSound(player, pos, sound.getPlaceSound(), SoundCategory.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F, sound.getPitch() * 0.8F);
        if (level.getTileEntity(pos) instanceof TileEntitySign sign) {
            this.onPlaced(context, sign);
            if (!level.isRemote && !ItemBlock.setTileEntityNBT(level, player, pos, stack)) {
                player.openEditSign(sign);
            }
        }
        if (player instanceof EntityPlayerMP serverPlayer) {
            CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, pos, stack);
        }
        C.consume(stack, player);
        return EnumActionResult.SUCCESS;
    }
}
