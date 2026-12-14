package fr.frostbreker.onetwentyone.item;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.entity.EntityWindCharge;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class ItemWindCharge extends Item {
    public ItemWindCharge() {
        this.setRegistryName(OneTwentyOneMod.id("wind_charge"));
        this.setTranslationKey(OneTwentyOneMod.MOD_ID + ".wind_charge");
        this.setCreativeTab(OneTwentyOneMod.TAB);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
        ItemStack stack = player.getHeldItem(hand);
        world.playSound(null, player.posX, player.posY, player.posZ, SoundEvents.ENTITY_SNOWBALL_THROW, SoundCategory.PLAYERS, 0.7F, 0.6F);
        player.getCooldownTracker().setCooldown(this, 10);
        if (!world.isRemote) {
            EntityWindCharge proj = new EntityWindCharge(world, player);
            proj.shoot(player, player.rotationPitch, player.rotationYaw, 0.0F, 1.5F, 1.0F);
            world.spawnEntity(proj);
        }
        if (!player.capabilities.isCreativeMode) stack.shrink(1);
        return new ActionResult<>(EnumActionResult.SUCCESS, stack);
    }
}
