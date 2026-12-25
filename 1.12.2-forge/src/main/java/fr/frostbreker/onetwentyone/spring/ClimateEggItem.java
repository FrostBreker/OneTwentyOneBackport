package fr.frostbreker.onetwentyone.spring;

import fr.frostbreker.onetwentyone.common.compat.C;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatList;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

/** The blue egg of the cold chickens or the brown egg of the warm ones. */
public class ClimateEggItem extends ModItem {
    private final Climate climate;

    public ClimateEggItem(Climate climate) {
        super(new ItemProps().stacksTo(16));
        this.climate = climate;
        BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(this, new BehaviorProjectileDispense() {
            @Override
            protected IProjectile getProjectileEntity(World level, IPosition position, ItemStack stack) {
                return new ClimateEgg(level, position.getX(), position.getY(), position.getZ(), climate);
            }
        });
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World level, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        level.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_EGG_THROW, SoundCategory.PLAYERS, 0.5F, 0.4F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!level.isRemote) {
            ClimateEgg egg = new ClimateEgg(level, player, this.climate);
            egg.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 1.5F, 1.0F);
            level.spawnEntity(egg);
        }
        player.addStat(StatList.getObjectUseStats(this));
        C.consume(stack, player);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
