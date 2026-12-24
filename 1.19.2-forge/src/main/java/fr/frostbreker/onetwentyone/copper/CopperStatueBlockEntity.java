package fr.frostbreker.onetwentyone.copper;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;

/** Keeps the name of the golem. */
public class CopperStatueBlockEntity extends BlockEntity implements Nameable {
    @Nullable
    private Component name;

    public CopperStatueBlockEntity(BlockPos pos, BlockState state) {
        super(CopperAge.STATUE_ENTITY.get(), pos, state);
    }

    public void setCustomName(@Nullable Component name) {
        this.name = name;
        this.setChanged();
    }

    @Nullable
    @Override
    public Component getCustomName() {
        return this.name;
    }

    @Override
    public Component getName() {
        return this.name != null ? this.name : this.getBlockState().getBlock().getName();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (this.name != null) {
            tag.putString("CustomName", Component.Serializer.toJson(this.name));
        }
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        this.name = tag.contains("CustomName") ? Component.Serializer.fromJson(tag.getString("CustomName")) : null;
    }
}
