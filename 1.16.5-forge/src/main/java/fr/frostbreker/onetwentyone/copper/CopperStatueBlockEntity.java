package fr.frostbreker.onetwentyone.copper;

import net.minecraft.block.BlockState;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.INameable;
import net.minecraft.util.text.ITextComponent;

import javax.annotation.Nullable;

/** Keeps the name of the golem. */
public class CopperStatueBlockEntity extends TileEntity implements INameable {
    @Nullable
    private ITextComponent name;

    public CopperStatueBlockEntity() {
        super(CopperAge.STATUE_ENTITY.get());
    }

    public void setCustomName(@Nullable ITextComponent name) {
        this.name = name;
        this.setChanged();
    }

    @Nullable
    @Override
    public ITextComponent getCustomName() {
        return this.name;
    }

    @Override
    public ITextComponent getName() {
        return this.name != null ? this.name : this.getBlockState().getBlock().getName();
    }

    @Override
    public CompoundNBT save(CompoundNBT tag) {
        super.save(tag);
        if (this.name != null) {
            tag.putString("CustomName", ITextComponent.Serializer.toJson(this.name));
        }
        return tag;
    }

    @Override
    public void load(BlockState state, CompoundNBT tag) {
        super.load(state, tag);
        this.name = tag.contains("CustomName") ? ITextComponent.Serializer.fromJson(tag.getString("CustomName")) : null;
    }
}
