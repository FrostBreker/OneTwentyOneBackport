package fr.frostbreker.onetwentyone.block;

import fr.frostbreker.onetwentyone.common.block.ModTrapDoor;
import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.GameEvent;
import fr.frostbreker.onetwentyone.init.ModSounds;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** A trapdoor of metal that opens by hand, with sounds of its own. */
public class CopperTrapdoorBlock extends ModTrapDoor {
    public CopperTrapdoorBlock(Props properties) {
        super(properties);
    }

    @Override
    public boolean onBlockActivated(World level, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float x, float y, float z) {
        IBlockState turned = state.cycleProperty(OPEN);
        level.setBlockState(pos, turned, 2);
        this.playSound(player, level, pos, turned.getValue(OPEN));
        return true;
    }

    @Override
    protected void playSound(@Nullable EntityPlayer player, World level, BlockPos pos, boolean open) {
        CopperDoorBlock.play(player, level, pos, open ? ModSounds.COPPER_TRAPDOOR_OPEN.get() : ModSounds.COPPER_TRAPDOOR_CLOSE.get());
        GameEvent.post(level, player, open ? GameEvent.BLOCK_OPEN : GameEvent.BLOCK_CLOSE, pos);
    }

    @Override
    public boolean canCreatureSpawn(IBlockState state, IBlockAccess level, BlockPos pos, EntityLiving.SpawnPlacementType type) {
        return false;
    }
}
