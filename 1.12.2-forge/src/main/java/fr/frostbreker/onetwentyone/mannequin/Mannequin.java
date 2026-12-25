package fr.frostbreker.onetwentyone.mannequin;

import com.google.gson.JsonParseException;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EnumPlayerModelParts;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.NonNullList;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/** The body of a player without the player, of 1.21.9. Only commands can place one. */
public class Mannequin extends EntityLivingBase {
    private static final DataParameter<NBTTagCompound> PROFILE = EntityDataManager.createKey(Mannequin.class, DataSerializers.COMPOUND_TAG);
    private static final DataParameter<Boolean> LEFT_HANDED = EntityDataManager.createKey(Mannequin.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Byte> LAYERS = EntityDataManager.createKey(Mannequin.class, DataSerializers.BYTE);
    private static final DataParameter<Byte> POSE = EntityDataManager.createKey(Mannequin.class, DataSerializers.BYTE);
    private static final DataParameter<Boolean> IMMOVABLE = EntityDataManager.createKey(Mannequin.class, DataSerializers.BOOLEAN);
    private static final DataParameter<Boolean> HIDDEN = EntityDataManager.createKey(Mannequin.class, DataSerializers.BOOLEAN);
    private static final DataParameter<ITextComponent> DESCRIPTION = EntityDataManager.createKey(Mannequin.class, DataSerializers.TEXT_COMPONENT);
    private static final ITextComponent USUAL_DESCRIPTION = new TextComponentTranslation("entity.onetwentyone.mannequin.label");

    private final NonNullList<ItemStack> hands = NonNullList.withSize(2, ItemStack.EMPTY);
    private final NonNullList<ItemStack> armor = NonNullList.withSize(4, ItemStack.EMPTY);

    public Mannequin(World world) {
        super(world);
        this.setSize(0.6F, 1.8F);
    }

    @Override
    protected void entityInit() {
        super.entityInit();
        this.dataManager.register(PROFILE, new NBTTagCompound());
        this.dataManager.register(LEFT_HANDED, false);
        this.dataManager.register(LAYERS, MannequinTags.ALL_LAYERS);
        this.dataManager.register(POSE, (byte) 0);
        this.dataManager.register(IMMOVABLE, false);
        this.dataManager.register(HIDDEN, false);
        this.dataManager.register(DESCRIPTION, USUAL_DESCRIPTION);
    }

    /** Who it looks like. */
    public NBTTagCompound getProfile() {
        return this.dataManager.get(PROFILE);
    }

    public boolean isPartShown(EnumPlayerModelParts part) {
        return (this.dataManager.get(LAYERS) & part.getPartMask()) != 0;
    }

    public boolean isImmovable() {
        return this.dataManager.get(IMMOVABLE);
    }

    public MannequinPose getPose() {
        return MannequinPose.values()[this.dataManager.get(POSE)];
    }

    /** The line below the name, or null when it is hidden. */
    @Nullable
    public ITextComponent getDescription() {
        return this.dataManager.get(HIDDEN) ? null : this.dataManager.get(DESCRIPTION);
    }

    @Override
    protected boolean isMovementBlocked() {
        return this.isImmovable() || super.isMovementBlocked();
    }

    @Override
    public boolean isServerWorld() {
        return !this.isImmovable() && super.isServerWorld();
    }

    @Override
    public boolean canPassengerSteer() {
        return !this.isImmovable() && super.canPassengerSteer();
    }

    @Override
    public EnumHandSide getPrimaryHand() {
        return this.dataManager.get(LEFT_HANDED) ? EnumHandSide.LEFT : EnumHandSide.RIGHT;
    }

    @Override
    public void notifyDataManagerChange(DataParameter<?> key) {
        super.notifyDataManagerChange(key);
        if (POSE.equals(key)) {
            MannequinPose pose = this.getPose();
            this.setSize(pose.width, pose.height);
        }
    }

    @Override
    public float getEyeHeight() {
        return this.getPose().eyes;
    }

    /** The items in its hands and its armor follow the crouched body. */
    @Override
    public boolean isSneaking() {
        return this.getPose() == MannequinPose.CROUCHING;
    }

    /** A new one is seen with its whole body turned: the game only sends the head of its own mobs. */
    @Override
    public void setLocationAndAngles(double x, double y, double z, float yaw, float pitch) {
        super.setLocationAndAngles(x, y, z, yaw, pitch);
        this.setRotationYawHead(yaw);
        this.setRenderYawOffset(yaw);
    }

    @Override
    public double getYOffset() {
        return -0.35D;
    }

    // What it wears

    @Override
    public Iterable<ItemStack> getHeldEquipment() {
        return this.hands;
    }

    @Override
    public Iterable<ItemStack> getArmorInventoryList() {
        return this.armor;
    }

    private NonNullList<ItemStack> place(EntityEquipmentSlot slot) {
        return slot.getSlotType() == EntityEquipmentSlot.Type.HAND ? this.hands : this.armor;
    }

    @Override
    public ItemStack getItemStackFromSlot(EntityEquipmentSlot slot) {
        return this.place(slot).get(slot.getIndex());
    }

    @Override
    public void setItemStackToSlot(EntityEquipmentSlot slot, ItemStack stack) {
        this.playEquipSound(stack);
        this.place(slot).set(slot.getIndex(), stack);
    }

    /** The command that gives things to an entity. */
    @Override
    public boolean replaceItemInInventory(int index, ItemStack stack) {
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            if (index == slot.getIndex() + (slot.getSlotType() == EntityEquipmentSlot.Type.HAND ? 98 : 100)) {
                if (!stack.isEmpty() && slot != EntityEquipmentSlot.HEAD && !EntityLiving.isItemStackInSlot(slot, stack)) {
                    return false;
                }
                this.setItemStackToSlot(slot, stack);
                return true;
            }
        }
        return false;
    }

    @Override
    public void writeEntityToNBT(NBTTagCompound tag) {
        super.writeEntityToNBT(tag);
        tag.setTag("profile", this.getProfile().copy());
        tag.setTag("hidden_layers", MannequinTags.hidden(this.dataManager.get(LAYERS)));
        tag.setString("main_hand", this.dataManager.get(LEFT_HANDED) ? "left" : "right");
        tag.setString("pose", this.getPose().id);
        tag.setBoolean("immovable", this.isImmovable());
        ITextComponent description = this.getDescription();
        if (description == null) {
            tag.setBoolean("hide_description", true);
        } else if (!description.equals(USUAL_DESCRIPTION)) {
            tag.setString("description", ITextComponent.Serializer.componentToJson(description));
        }
        NBTTagCompound equipment = new NBTTagCompound();
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            ItemStack stack = this.getItemStackFromSlot(slot);
            if (!stack.isEmpty()) {
                equipment.setTag(slot.getName(), stack.writeToNBT(new NBTTagCompound()));
            }
        }
        if (!equipment.isEmpty()) {
            tag.setTag("equipment", equipment);
        }
    }

    @Override
    public void readEntityFromNBT(NBTTagCompound tag) {
        super.readEntityFromNBT(tag);
        this.dataManager.set(PROFILE, MannequinTags.profile(tag.getTag("profile")));
        this.dataManager.set(LAYERS, MannequinTags.layers(tag.getTagList("hidden_layers", 8)));
        this.dataManager.set(LEFT_HANDED, tag.getString("main_hand").equals("left"));
        this.dataManager.set(POSE, (byte) MannequinPose.of(tag.getString("pose")).ordinal());
        this.dataManager.set(IMMOVABLE, tag.getBoolean("immovable"));
        this.dataManager.set(HIDDEN, tag.getBoolean("hide_description"));
        this.dataManager.set(DESCRIPTION, readDescription(tag.getString("description")));
        NBTTagCompound equipment = tag.getCompoundTag("equipment");
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            ItemStack stack = ItemStack.EMPTY;
            if (equipment.hasKey(slot.getName(), 10)) {
                stack = new ItemStack(equipment.getCompoundTag(slot.getName()));
            } else {
                // The mobs of this version keep their things in these two lists.
                NBTTagList list = tag.getTagList(slot.getSlotType() == EntityEquipmentSlot.Type.HAND ? "HandItems" : "ArmorItems", 10);
                if (slot.getIndex() < list.tagCount()) {
                    stack = new ItemStack(list.getCompoundTagAt(slot.getIndex()));
                }
            }
            this.place(slot).set(slot.getIndex(), stack);
        }
    }

    private static ITextComponent readDescription(String text) {
        if (text.isEmpty()) {
            return USUAL_DESCRIPTION;
        }
        ITextComponent read;
        try {
            read = ITextComponent.Serializer.jsonToComponent(text);
        } catch (JsonParseException e) {
            read = new TextComponentString(text);
        }
        return read == null ? USUAL_DESCRIPTION : read;
    }
}
