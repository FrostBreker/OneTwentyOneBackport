package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.common.compat.ItemProps;
import fr.frostbreker.onetwentyone.common.item.ModItem;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBehaviorDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.UUID;

/** Goes on a tame nautilus, by hand or from a dispenser. */
public class NautilusArmorItem extends ModItem {
    public static final IBehaviorDispenseItem DISPENSE = new BehaviorDefaultDispenseItem() {
        @Override
        protected ItemStack dispenseStack(IBlockSource source, ItemStack stack) {
            BlockPos front = source.getBlockPos().offset(source.getBlockState().getValue(BlockDispenser.FACING));
            List<AbstractNautilus> found = source.getWorld().getEntitiesWithinAABB(AbstractNautilus.class, new AxisAlignedBB(front), NautilusArmorItem::canWear);
            if (found.isEmpty()) {
                return super.dispenseStack(source, stack);
            }
            found.get(0).inventory.setInventorySlotContents(AbstractNautilus.ARMOR_SLOT, stack.splitStack(1));
            return stack;
        }
    };
    private static final UUID ID = UUID.fromString("5a1c6d2e-1f0b-4b57-9f0e-6c1de0a0f3b2");

    private final ResourceLocation texture;
    private final Multimap<String, AttributeModifier> modifiers;

    public NautilusArmorItem(String material, double armor, double toughness, double steadiness, ItemProps properties) {
        super(properties.stacksTo(1));
        this.texture = OneTwentyOneMod.id("textures/entity/equipment/nautilus_body/" + material + ".png");
        this.modifiers = modifiers(armor, toughness, steadiness);
    }

    /** The attributes of an armor worn by a mount. */
    private static Multimap<String, AttributeModifier> modifiers(double armor, double toughness, double steadiness) {
        ImmutableMultimap.Builder<String, AttributeModifier> all = ImmutableMultimap.builder();
        if (armor > 0.0D) {
            all.put(SharedMonsterAttributes.ARMOR.getName(), new AttributeModifier(ID, "Mount armor", armor, 0));
        }
        if (toughness > 0.0D) {
            all.put(SharedMonsterAttributes.ARMOR_TOUGHNESS.getName(), new AttributeModifier(ID, "Mount armor toughness", toughness, 0));
        }
        if (steadiness > 0.0D) {
            all.put(SharedMonsterAttributes.KNOCKBACK_RESISTANCE.getName(), new AttributeModifier(ID, "Mount armor knockback resistance", steadiness, 0));
        }
        return all.build();
    }

    public ResourceLocation getTexture() {
        return this.texture;
    }

    private static boolean canWear(AbstractNautilus nautilus) {
        return nautilus.canBeEquipped() && nautilus.getArmor().isEmpty();
    }

    @Override
    public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
        if (!(target instanceof AbstractNautilus nautilus) || !canWear(nautilus)) {
            return false;
        }
        if (!player.world.isRemote) {
            nautilus.inventory.setInventorySlotContents(AbstractNautilus.ARMOR_SLOT, Later.copyWithCount(stack, 1));
            if (!player.capabilities.isCreativeMode) {
                stack.shrink(1);
            }
        }
        return true;
    }

    @Override
    public Multimap<String, AttributeModifier> getItemAttributeModifiers(EntityEquipmentSlot slot) {
        return slot == EntityEquipmentSlot.CHEST ? this.modifiers : super.getItemAttributeModifiers(slot);
    }
}
