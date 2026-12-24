package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.block.DispenserBlock;
import net.minecraft.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IDispenseItemBehavior;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.Attribute;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.Attributes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;

import java.util.List;
import java.util.UUID;

/** Goes on a tame nautilus, by hand or from a dispenser. */
public class NautilusArmorItem extends Item {
    public static final IDispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        protected ItemStack execute(IBlockSource source, ItemStack stack) {
            BlockPos front = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
            List<AbstractNautilus> found = source.getLevel().getEntitiesOfClass(AbstractNautilus.class, new AxisAlignedBB(front), NautilusArmorItem::canWear);
            if (found.isEmpty()) {
                return super.execute(source, stack);
            }
            found.get(0).inventory.setItem(AbstractNautilus.ARMOR_SLOT, stack.split(1));
            return stack;
        }
    };
    private static final UUID ID = UUID.fromString("5a1c6d2e-1f0b-4b57-9f0e-6c1de0a0f3b2");

    private final ResourceLocation texture;
    private final Multimap<Attribute, AttributeModifier> modifiers;

    public NautilusArmorItem(String material, double armor, double toughness, double steadiness, Properties properties) {
        super(properties.stacksTo(1));
        this.texture = OneTwentyOneMod.id("textures/entity/equipment/nautilus_body/" + material + ".png");
        this.modifiers = modifiers(armor, toughness, steadiness);
    }

    /** The attributes of an armor worn by a mount. */
    public static Multimap<Attribute, AttributeModifier> modifiers(double armor, double toughness, double steadiness) {
        ImmutableMultimap.Builder<Attribute, AttributeModifier> all = ImmutableMultimap.builder();
        if (armor > 0.0D) {
            all.put(Attributes.ARMOR, new AttributeModifier(ID, "Mount armor", armor, AttributeModifier.Operation.ADDITION));
        }
        if (toughness > 0.0D) {
            all.put(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(ID, "Mount armor toughness", toughness, AttributeModifier.Operation.ADDITION));
        }
        if (steadiness > 0.0D) {
            all.put(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(ID, "Mount armor knockback resistance", steadiness, AttributeModifier.Operation.ADDITION));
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
    public ActionResultType interactLivingEntity(ItemStack stack, PlayerEntity player, LivingEntity target, Hand hand) {
        if (!(target instanceof AbstractNautilus nautilus) || !canWear(nautilus)) {
            return ActionResultType.PASS;
        }
        if (!player.level.isClientSide) {
            nautilus.inventory.setItem(AbstractNautilus.ARMOR_SLOT, Later.copyWithCount(stack, 1));
            if (!player.abilities.instabuild) {
                stack.shrink(1);
            }
        }
        return ActionResultType.sidedSuccess(player.level.isClientSide);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlotType slot) {
        return slot == EquipmentSlotType.CHEST ? this.modifiers : super.getDefaultAttributeModifiers(slot);
    }
}
