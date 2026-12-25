package fr.frostbreker.onetwentyone.garden.sign;

import fr.frostbreker.onetwentyone.common.block.LaterContainerBlock;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.garden.PaleGarden;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumBlockRenderType;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.Random;

/** What the two hanging signs share: the renderer of the block entity draws them. */
public abstract class HangingSignBlock extends LaterContainerBlock {
    protected HangingSignBlock(Props properties) {
        super(properties);
        this.disableStats();
    }

    @Override
    public TileEntity createNewTileEntity(World level, int meta) {
        return new HangingSignBlockEntity();
    }

    @Override
    public boolean canSpawnInBlock() {
        return true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasCustomBreakingProgress(IBlockState state) {
        return true;
    }

    @Override
    public EnumBlockRenderType getRenderType(IBlockState state) {
        return EnumBlockRenderType.INVISIBLE;
    }

    @Override
    public EnumActionResult use(IBlockState state, World level, BlockPos pos, EntityPlayer player, EnumHand hand, RayTraceResult hit) {
        if (player.getHeldItem(hand).getItem() instanceof HangingSignItem && this.isPlaceForNext(state, hit.sideHit)) {
            return EnumActionResult.PASS;
        }
        if (level.isRemote) {
            return EnumActionResult.SUCCESS;
        }
        return level.getTileEntity(pos) instanceof TileEntitySign sign && sign.executeCommand(player) ? EnumActionResult.SUCCESS : EnumActionResult.FAIL;
    }

    /** Whether another sign can hang from this side. */
    protected abstract boolean isPlaceForNext(IBlockState state, EnumFacing side);

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return PaleGarden.PALE_OAK_HANGING_SIGN_ITEM.get();
    }

    @Override
    public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
        return new ItemStack(PaleGarden.PALE_OAK_HANGING_SIGN_ITEM.get());
    }
}
