package fr.frostbreker.onetwentyone.mannequin;

import com.google.gson.JsonParseException;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.init.ModEntities;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.Optional;

/** The body of a player without the player, of 1.21.9. Only commands can place one. */
public class Mannequin extends LivingEntity {
    private static final EntityDataAccessor<CompoundTag> PROFILE = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.COMPOUND_TAG);
    private static final EntityDataAccessor<Boolean> LEFT_HANDED = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Byte> LAYERS = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Boolean> IMMOVABLE = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.BOOLEAN);
    private static final EntityDataAccessor<Optional<Component>> DESCRIPTION = SynchedEntityData.defineId(Mannequin.class, EntityDataSerializers.OPTIONAL_COMPONENT);
    private static final Component USUAL_DESCRIPTION = new TranslatableComponent("entity.onetwentyone.mannequin.label");
    private static final EntityDimensions STANDING = EntityDimensions.scalable(0.6F, 1.8F);
    private static final EntityDimensions CROUCHING = EntityDimensions.scalable(0.6F, 1.5F);
    private static final EntityDimensions LYING = EntityDimensions.scalable(0.6F, 0.6F);
    private static final EntityDimensions DEAD = EntityDimensions.fixed(0.2F, 0.2F);

    private final NonNullList<ItemStack> hands = NonNullList.withSize(2, ItemStack.EMPTY);
    private final NonNullList<ItemStack> armor = NonNullList.withSize(4, ItemStack.EMPTY);

    public Mannequin(EntityType<? extends Mannequin> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(PROFILE, new CompoundTag());
        this.entityData.define(LEFT_HANDED, false);
        this.entityData.define(LAYERS, MannequinTags.ALL_LAYERS);
        this.entityData.define(IMMOVABLE, false);
        this.entityData.define(DESCRIPTION, Optional.of(USUAL_DESCRIPTION));
    }

    /** Who it looks like. */
    public CompoundTag getProfile() {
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
    public Component getDescription() {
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
    public HumanoidArm getMainArm() {
        return this.entityData.get(LEFT_HANDED) ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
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
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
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
    public ItemStack getItemBySlot(EquipmentSlot slot) {
        return (slot.getType() == EquipmentSlot.Type.HAND ? this.hands : this.armor).get(slot.getIndex());
    }

    @Override
    public void setItemSlot(EquipmentSlot slot, ItemStack stack) {
        this.verifyEquippedItem(stack);
        this.equipEventAndSound(stack);
        (slot.getType() == EquipmentSlot.Type.HAND ? this.hands : this.armor).set(slot.getIndex(), stack);
    }

    /** It leaves nothing behind. */
    @Override
    public ResourceLocation getLootTable() {
        return BuiltInLootTables.EMPTY;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.put("profile", this.getProfile().copy());
        tag.put("hidden_layers", MannequinTags.hidden(this.entityData.get(LAYERS)));
        tag.putString("main_hand", this.entityData.get(LEFT_HANDED) ? "left" : "right");
        tag.putString("pose", MannequinTags.poseName(this.getPose()));
        tag.putBoolean("immovable", this.isImmovable());
        Component description = this.getDescription();
        if (description == null) {
            tag.putBoolean("hide_description", true);
        } else if (!description.equals(USUAL_DESCRIPTION)) {
            tag.putString("description", Component.Serializer.toJson(description));
        }
        CompoundTag equipment = new CompoundTag();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = this.getItemBySlot(slot);
            if (!stack.isEmpty()) {
                equipment.put(slot.getName(), stack.save(new CompoundTag()));
            }
        }
        if (!equipment.isEmpty()) {
            tag.put("equipment", equipment);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.entityData.set(PROFILE, MannequinTags.profile(tag.get("profile")));
        this.entityData.set(LAYERS, MannequinTags.layers(tag.getList("hidden_layers", Tag.TAG_STRING)));
        this.entityData.set(LEFT_HANDED, tag.getString("main_hand").equals("left"));
        this.setPose(MannequinTags.pose(tag.getString("pose")));
        this.entityData.set(IMMOVABLE, tag.getBoolean("immovable"));
        this.entityData.set(DESCRIPTION, tag.getBoolean("hide_description") ? Optional.empty() : Optional.of(readDescription(tag.getString("description"))));
        CompoundTag equipment = tag.getCompound("equipment");
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = ItemStack.EMPTY;
            if (equipment.contains(slot.getName(), Tag.TAG_COMPOUND)) {
                stack = ItemStack.of(equipment.getCompound(slot.getName()));
            } else {
                // The mobs of this version keep their things in these two lists.
                ListTag list = tag.getList(slot.getType() == EquipmentSlot.Type.HAND ? "HandItems" : "ArmorItems", Tag.TAG_COMPOUND);
                if (slot.getIndex() < list.size()) {
                    stack = ItemStack.of(list.getCompound(slot.getIndex()));
                }
            }
            (slot.getType() == EquipmentSlot.Type.HAND ? this.hands : this.armor).set(slot.getIndex(), stack);
        }
    }

    private static Component readDescription(String text) {
        if (text.isEmpty()) {
            return USUAL_DESCRIPTION;
        }
        Component read = null;
        try {
            read = Component.Serializer.fromJson(text);
        } catch (JsonParseException e) {
            read = new TextComponent(text);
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

        private static AttributeSupplier.Builder attributes() {
            return LivingEntity.createLivingAttributes();
        }
    }
}
