package fr.frostbreker.onetwentyone.mannequin;

import com.google.gson.JsonParseException;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEntities;
import net.minecraft.entity.EntitySize;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.Pose;
import net.minecraft.entity.ai.attributes.AttributeModifierMap;
import net.minecraft.entity.player.PlayerModelPart;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.LootTables;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.HandSide;
import net.minecraft.util.NonNullList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.Optional;

/** The body of a player without the player, of 1.21.9. Only commands can place one. */
public class Mannequin extends LivingEntity {
    private static final DataParameter<CompoundNBT> PROFILE = EntityDataManager.defineId(Mannequin.class, DataSerializers.COMPOUND_TAG);
    private static final DataParameter<Boolean> LEFT_HANDED = EntityDataManager.defineId(Mannequin.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Byte> LAYERS = EntityDataManager.defineId(Mannequin.class, DataSerializers.BYTE);
    private static final DataParameter<Boolean> IMMOVABLE = EntityDataManager.defineId(Mannequin.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Optional<ITextComponent>> DESCRIPTION = EntityDataManager.defineId(Mannequin.class, DataSerializers.OPTIONAL_COMPONENT);
    private static final ITextComponent USUAL_DESCRIPTION = new TranslationTextComponent("entity.onetwentyone.mannequin.label");
    private static final EntitySize STANDING = EntitySize.scalable(0.6F, 1.8F);
    private static final EntitySize CROUCHING = EntitySize.scalable(0.6F, 1.5F);
    private static final EntitySize LYING = EntitySize.scalable(0.6F, 0.6F);
    private static final EntitySize DEAD = EntitySize.fixed(0.2F, 0.2F);

    private final NonNullList<ItemStack> hands = NonNullList.withSize(2, ItemStack.EMPTY);
    private final NonNullList<ItemStack> armor = NonNullList.withSize(4, ItemStack.EMPTY);

    public Mannequin(EntityType<? extends Mannequin> type, World level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PROFILE, new CompoundNBT());
        this.entityData.define(LEFT_HANDED, false);
        this.entityData.define(LAYERS, MannequinTags.ALL_LAYERS);
        this.entityData.define(IMMOVABLE, false);
        this.entityData.define(DESCRIPTION, Optional.of(USUAL_DESCRIPTION));
    }

    /** Who it looks like. */
    public CompoundNBT getProfile() {
        return this.entityData.get(PROFILE);
    }

    public boolean isPartShown(PlayerModelPart part) {
        return (this.entityData.get(LAYERS) & part.getMask()) != 0;
    }

    public boolean isImmovable() {
        return this.entityData.get(IMMOVABLE);
    }

    /** The line below the name, or null when it is hidden. */
    @Nullable
    public ITextComponent getDescription() {
        return this.entityData.get(DESCRIPTION).orElse(null);
    }

    @Override
    protected boolean isImmobile() {
        return this.isImmovable() || super.isImmobile();
    }

    @Override
    public boolean isEffectiveAi() {
        return !this.isImmovable() && super.isEffectiveAi();
    }

    @Override
    public boolean isControlledByLocalInstance() {
        return !this.isImmovable() && super.isControlledByLocalInstance();
    }

    @Override
    public HandSide getMainArm() {
        return this.entityData.get(LEFT_HANDED) ? HandSide.LEFT : HandSide.RIGHT;
    }

    @Override
    public EntitySize getDimensions(Pose pose) {
        switch (pose) {
            case SLEEPING:
                return SLEEPING_DIMENSIONS;
            case CROUCHING:
                return CROUCHING.scale(this.getScale());
            case SWIMMING:
            case FALL_FLYING:
            case SPIN_ATTACK:
                return LYING.scale(this.getScale());
            case DYING:
                return DEAD;
            default:
                return STANDING.scale(this.getScale());
        }
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntitySize size) {
        switch (pose) {
            case CROUCHING:
                return 1.27F;
            case SWIMMING:
            case FALL_FLYING:
            case SPIN_ATTACK:
                return 0.4F;
            default:
                return 1.62F;
        }
    }

    @Override
    public double getMyRidingOffset() {
        return -0.35D;
    }

    // What it wears

    @Override
    public Iterable<ItemStack> getHandSlots() {
        return this.hands;
    }

    @Override
    public Iterable<ItemStack> getArmorSlots() {
        return this.armor;
    }

    @Override
    public ItemStack getItemBySlot(EquipmentSlotType slot) {
        return (slot.getType() == EquipmentSlotType.Group.HAND ? this.hands : this.armor).get(slot.getIndex());
    }

    @Override
    public void setItemSlot(EquipmentSlotType slot, ItemStack stack) {
        this.playEquipSound(stack);
        (slot.getType() == EquipmentSlotType.Group.HAND ? this.hands : this.armor).set(slot.getIndex(), stack);
    }

    /** The command that gives things to an entity. */
    @Override
    public boolean setSlot(int index, ItemStack stack) {
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            if (index == slot.getIndex() + (slot.getType() == EquipmentSlotType.Group.HAND ? 98 : 100)) {
                if (!stack.isEmpty() && slot != EquipmentSlotType.HEAD && !MobEntity.isValidSlotForItem(slot, stack)) {
                    return false;
                }
                this.setItemSlot(slot, stack);
                return true;
            }
        }
        return false;
    }

    /** It leaves nothing behind. */
    @Override
    public ResourceLocation getLootTable() {
        return LootTables.EMPTY;
    }

    @Override
    public void addAdditionalSaveData(CompoundNBT tag) {
        super.addAdditionalSaveData(tag);
        tag.put("profile", this.getProfile().copy());
        tag.put("hidden_layers", MannequinTags.hidden(this.entityData.get(LAYERS)));
        tag.putString("main_hand", this.entityData.get(LEFT_HANDED) ? "left" : "right");
        tag.putString("pose", MannequinTags.poseName(this.getPose()));
        tag.putBoolean("immovable", this.isImmovable());
        ITextComponent description = this.getDescription();
        if (description == null) {
            tag.putBoolean("hide_description", true);
        } else if (!description.equals(USUAL_DESCRIPTION)) {
            tag.putString("description", ITextComponent.Serializer.toJson(description));
        }
        CompoundNBT equipment = new CompoundNBT();
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            ItemStack stack = this.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                equipment.put(slot.getName(), stack.save(new CompoundNBT()));
            }
        }
        if (!equipment.isEmpty()) {
            tag.put("equipment", equipment);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundNBT tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(PROFILE, MannequinTags.profile(tag.get("profile")));
        this.entityData.set(LAYERS, MannequinTags.layers(tag.getList("hidden_layers", 8)));
        this.entityData.set(LEFT_HANDED, tag.getString("main_hand").equals("left"));
        this.setPose(MannequinTags.pose(tag.getString("pose")));
        this.entityData.set(IMMOVABLE, tag.getBoolean("immovable"));
        this.entityData.set(DESCRIPTION, tag.getBoolean("hide_description") ? Optional.empty() : Optional.of(readDescription(tag.getString("description"))));
        CompoundNBT equipment = tag.getCompound("equipment");
        for (EquipmentSlotType slot : EquipmentSlotType.values()) {
            ItemStack stack = ItemStack.EMPTY;
            if (equipment.contains(slot.getName(), 10)) {
                stack = ItemStack.of(equipment.getCompound(slot.getName()));
            } else {
                // The mobs of this version keep their things in these two lists.
                ListNBT list = tag.getList(slot.getType() == EquipmentSlotType.Group.HAND ? "HandItems" : "ArmorItems", 10);
                if (slot.getIndex() < list.size()) {
                    stack = ItemStack.of(list.getCompound(slot.getIndex()));
                }
            }
            (slot.getType() == EquipmentSlotType.Group.HAND ? this.hands : this.armor).set(slot.getIndex(), stack);
        }
    }

    private static ITextComponent readDescription(String text) {
        if (text.isEmpty()) {
            return USUAL_DESCRIPTION;
        }
        ITextComponent read = null;
        try {
            read = ITextComponent.Serializer.fromJson(text);
        } catch (JsonParseException e) {
            read = new StringTextComponent(text);
        }
        return read == null ? USUAL_DESCRIPTION : read;
    }

    @Mod.EventBusSubscriber(modid = OneTwentyOneMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void onAttributes(EntityAttributeCreationEvent event) {
            event.put(ModEntities.MANNEQUIN.get(), attributes().build());
        }

        private static AttributeModifierMap.MutableAttribute attributes() {
            return LivingEntity.createLivingAttributes();
        }
    }
}
