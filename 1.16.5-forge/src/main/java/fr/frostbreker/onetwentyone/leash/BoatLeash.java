package fr.frostbreker.onetwentyone.leash;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.LeashKnotEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.server.ServerWorld;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;

/** The saved form of a leash: the identifier of its holder, or the place of its knot. */
public final class BoatLeash {
    private BoatLeash() {
    }

    public static CompoundNBT save(Entity holder) {
        CompoundNBT tag = new CompoundNBT();
        if (holder instanceof LeashKnotEntity knot) {
            return NBTUtil.writeBlockPos(knot.getPos());
        }
        tag.putUUID("UUID", holder.getUUID());
        return tag;
    }

    /** The holder, or null when it is not there yet. */
    @Nullable
    public static Entity find(ServerWorld level, CompoundNBT tag) {
        if (tag.hasUUID("UUID")) {
            return level.getEntity(tag.getUUID("UUID"));
        }
        if (tag.contains("X", Constants.NBT.TAG_ANY_NUMERIC)) {
            BlockPos pos = NBTUtil.readBlockPos(tag);
            return LeashKnotEntity.getOrCreateKnot(level, pos);
        }
        return null;
    }
}
