package fr.frostbreker.onetwentyone.leash;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.LeashFenceKnotEntity;

import javax.annotation.Nullable;

/** The saved form of a leash: the identifier of its holder, or the place of its knot. */
public final class BoatLeash {
    private BoatLeash() {
    }

    public static CompoundTag save(Entity holder) {
        CompoundTag tag = new CompoundTag();
        if (holder instanceof LeashFenceKnotEntity knot) {
            return NbtUtils.writeBlockPos(knot.getPos());
        }
        tag.putUUID("UUID", holder.getUUID());
        return tag;
    }

    /** The holder, or null when it is not there yet. */
    @Nullable
    public static Entity find(ServerLevel level, CompoundTag tag) {
        if (tag.hasUUID("UUID")) {
            return level.getEntity(tag.getUUID("UUID"));
        }
        if (tag.contains("X", Tag.TAG_ANY_NUMERIC)) {
            BlockPos pos = NbtUtils.readBlockPos(tag);
            return LeashFenceKnotEntity.getOrCreateKnot(level, pos);
        }
        return null;
    }
}
