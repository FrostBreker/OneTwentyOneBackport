package fr.frostbreker.onetwentyone.copper;

import fr.frostbreker.onetwentyone.common.compat.Props;
import fr.frostbreker.onetwentyone.compat.Cliffs;
import fr.frostbreker.onetwentyone.compat.WeatheringCopper.WeatherState;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import java.util.Random;

/** An unwaxed statue: once an axe has cleaned it, one more scrape wakes the golem. */
public class AgingStatueBlock extends CopperStatueBlock implements AgingCopper {
    public AgingStatueBlock(WeatherState age, Props properties) {
        super(age, properties);
        this.setTickRandomly(this.canAge());
    }

    @Override
    public WeatherState getAge() {
        return this.getOxidation();
    }

    @Override
    public boolean getTickRandomly() {
        return this.canAge();
    }

    @Override
    public void randomTick(World level, BlockPos pos, IBlockState state, Random random) {
        if (!level.isRemote) {
            this.onRandomTick(state, level, pos, random);
        }
    }

    @Override
    public EnumActionResult use(IBlockState state, World level, BlockPos pos, EntityPlayer player, EnumHand hand, RayTraceResult hit) {
        ItemStack stack = player.getHeldItem(hand);
        if (Cliffs.isWax(stack)) {
            return EnumActionResult.PASS;
        }
        if (!Later.isAxe(stack)) {
            return super.use(state, level, pos, player, hand, hit);
        }
        if (this.getAge() != WeatherState.UNAFFECTED || !(level.getTileEntity(pos) instanceof CopperStatueBlockEntity statue)) {
            return EnumActionResult.PASS;
        }
        if (level instanceof WorldServer server) {
            CopperGolem golem = new CopperGolem(server);
            if (statue.getCustomName() != null) {
                golem.setCustomNameTag(statue.getCustomName());
            }
            golem.setLocationAndAngles(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, state.getValue(FACING).getHorizontalAngle(), 0.0F);
            golem.rotationYawHead = golem.rotationYaw;
            golem.renderYawOffset = golem.rotationYaw;
            stack.damageItem(1, player);
            server.setBlockToAir(pos);
            server.spawnEntity(golem);
            golem.playSpawnSound();
        }
        return EnumActionResult.SUCCESS;
    }
}
