package fr.frostbreker.onetwentyone.common.block;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.tileentity.TileEntityFlowerPot;
import net.minecraft.util.BlockRenderLayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.NonNullList;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

/** A flower pot with a plant of the mod: the pot of the game only takes the plants it knows. */
public class PottedPlantBlock extends Block {
    private static final AxisAlignedBB SHAPE = new AxisAlignedBB(0.3125D, 0.0D, 0.3125D, 0.6875D, 0.375D, 0.6875D);
    private static final List<PottedPlantBlock> ALL = new ArrayList<>();
    private final Supplier<? extends Block> plant;

    public PottedPlantBlock(Supplier<? extends Block> plant) {
        super(Material.CIRCUITS);
        this.plant = plant;
        ALL.add(this);
    }

    /** Puts a plant of the mod in an empty pot. */
    @SubscribeEvent
    public static void onUsePot(PlayerInteractEvent.RightClickBlock event) {
        World level = event.getWorld();
        BlockPos pos = event.getPos();
        EntityPlayer player = event.getEntityPlayer();
        ItemStack stack = event.getItemStack();
        if (player.isSneaking() || level.getBlockState(pos).getBlock() != Blocks.FLOWER_POT
                || !(level.getTileEntity(pos) instanceof TileEntityFlowerPot pot) || !pot.getFlowerItemStack().isEmpty()) {
            return;
        }
        for (PottedPlantBlock block : ALL) {
            if (stack.getItem() == Item.getItemFromBlock(block.plant.get())) {
                if (!level.isRemote) {
                    level.setBlockState(pos, block.getDefaultState(), 3);
                    player.addStat(StatList.FLOWER_POTTED);
                    if (!player.capabilities.isCreativeMode) {
                        stack.shrink(1);
                    }
                }
                player.swingArm(event.getHand());
                event.setUseItem(Event.Result.DENY);
                event.setCanceled(true);
                event.setCancellationResult(net.minecraft.util.EnumActionResult.SUCCESS);
                return;
            }
        }
    }

    @Override
    public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float x, float y,
                                    float z) {
        ItemStack held = player.getHeldItem(hand);
        if (!level.isRemote) {
            ItemStack flower = new ItemStack(this.plant.get());
            if (held.isEmpty()) {
                player.setHeldItem(hand, flower);
            } else if (!player.addItemStackToInventory(flower)) {
                player.dropItem(flower, false);
            }
            level.setBlockState(pos, Blocks.FLOWER_POT.getDefaultState(), 3);
        }
        return true;
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess level, BlockPos pos) {
        return SHAPE;
    }

    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }

    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public BlockRenderLayer getRenderLayer() {
        return BlockRenderLayer.CUTOUT;
    }

    @Override
    public BlockFaceShape getBlockFaceShape(IBlockAccess level, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override
    public boolean canPlaceBlockAt(World level, BlockPos pos) {
        return super.canPlaceBlockAt(level, pos) && level.getBlockState(pos.down()).isTopSolid();
    }

    @Override
    public void neighborChanged(IBlockState state, World level, BlockPos pos, Block block, BlockPos from) {
        if (!level.getBlockState(pos.down()).isTopSolid()) {
            this.dropBlockAsItem(level, pos, state, 0);
            level.setBlockToAir(pos);
        }
    }

    @Override
    public ItemStack getItem(World level, BlockPos pos, IBlockState state) {
        return new ItemStack(this.plant.get());
    }

    @Override
    public Item getItemDropped(IBlockState state, Random random, int fortune) {
        return Items.FLOWER_POT;
    }

    @Override
    public void getDrops(NonNullList<ItemStack> drops, IBlockAccess level, BlockPos pos, IBlockState state, int fortune) {
        super.getDrops(drops, level, pos, state, fortune);
        drops.add(new ItemStack(this.plant.get()));
    }
}
