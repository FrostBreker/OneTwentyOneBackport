package fr.frostbreker.onetwentyone.mounts.nautilus;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.util.Later;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

/** Goes on a tame nautilus, by hand or from a dispenser. */
public class NautilusArmorItem extends Item {
    public static final DispenseItemBehavior DISPENSE = new DefaultDispenseItemBehavior() {
        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            BlockPos front = source.getPos().relative(source.getBlockState().getValue(DispenserBlock.FACING));
            List<AbstractNautilus> found = source.getLevel().getEntitiesOfClass(AbstractNautilus.class, new AABB(front), NautilusArmorItem::canWear);
            if (found.isEmpty()) {
                return super.execute(source, stack);
            }
            found.get(0).getInventory().setItem(AbstractNautilus.ARMOR_SLOT, stack.split(1));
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
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof AbstractNautilus nautilus) || !canWear(nautilus)) {
            return InteractionResult.PASS;
        }
        if (!player.level.isClientSide) {
            nautilus.getInventory().setItem(AbstractNautilus.ARMOR_SLOT, Later.copyWithCount(stack, 1));
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(player.level.isClientSide);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(EquipmentSlot slot) {
        return slot == EquipmentSlot.CHEST ? this.modifiers : super.getDefaultAttributeModifiers(slot);
    }
}
