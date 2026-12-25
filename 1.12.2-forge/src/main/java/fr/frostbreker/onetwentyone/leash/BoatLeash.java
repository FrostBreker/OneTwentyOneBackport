package fr.frostbreker.onetwentyone.leash;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLeashKnot;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.Constants;

import javax.annotation.Nullable;

/** The saved form of a leash: the identifier of its holder, or the place of its knot. */
public final class BoatLeash {
    private BoatLeash() {
    }

    public static NBTTagCompound save(Entity holder) {
        NBTTagCompound tag = new NBTTagCompound();
        if (holder instanceof EntityLeashKnot knot) {
            return NBTUtil.createPosTag(knot.getHangingPosition());
        }
        tag.setUniqueId("UUID", holder.getUniqueID());
        return tag;
    }

    /** The holder, or null when it is not there yet. */
    @Nullable
    public static Entity find(WorldServer level, NBTTagCompound tag) {
        if (tag.hasUniqueId("UUID")) {
            return level.getEntityFromUuid(tag.getUniqueId("UUID"));
        }
        if (tag.hasKey("X", Constants.NBT.TAG_ANY_NUMERIC)) {
            BlockPos pos = NBTUtil.getPosFromTag(tag);
            return Leashes.knot(level, pos);
        }
        return null;
    }
}
