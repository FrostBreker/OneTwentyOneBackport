package fr.frostbreker.onetwentyone.locator;

import com.github.bsideup.jabel.Desugar;
import net.minecraft.network.PacketBuffer;

import javax.annotation.Nullable;
import java.util.UUID;

/**
 * What a player knows about another entity: its block when it is close, its chunk when it is out of sight, and only its direction when it is very far.
 *
 * @param x     the block, or the middle of the chunk
 * @param angle the direction in degrees, used only for {@link Kind#DIRECTION}
 * @param color null for a color made from the identifier of the entity
 */
@Desugar
public record Waypoint(UUID id, Kind kind, int x, int y, int z, float angle, @Nullable Integer color, WaypointStyle style) {
    public enum Kind {
        BLOCK, CHUNK, DIRECTION
    }

    void write(PacketBuffer buf) {
        buf.writeUUID(this.id);
        buf.writeEnum(this.kind);
        buf.writeInt(this.x);
        buf.writeInt(this.y);
        buf.writeInt(this.z);
        buf.writeFloat(this.angle);
        buf.writeBoolean(this.color != null);
        if (this.color != null) {
            buf.writeInt(this.color);
        }
        buf.writeEnum(this.style);
    }

    static Waypoint read(PacketBuffer buf) {
        return new Waypoint(buf.readUUID(), buf.readEnum(Kind.class), buf.readInt(), buf.readInt(), buf.readInt(), buf.readFloat(), buf.readBoolean() ? (Integer) buf.readInt() : null,
                buf.readEnum(WaypointStyle.class));
    }
}
