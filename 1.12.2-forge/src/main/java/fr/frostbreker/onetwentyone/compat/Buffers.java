package fr.frostbreker.onetwentyone.compat;

import net.minecraft.network.PacketBuffer;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/** Lists in packets. */
public final class Buffers {
    private Buffers() {
    }

    public static <T> void writeList(PacketBuffer buffer, List<T> list, BiConsumer<PacketBuffer, T> writer) {
        buffer.writeVarInt(list.size());
        list.forEach(one -> writer.accept(buffer, one));
    }

    public static <T> List<T> readList(PacketBuffer buffer, Function<PacketBuffer, T> reader) {
        int size = buffer.readVarInt();
        List<T> list = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            list.add(reader.apply(buffer));
        }
        return list;
    }
}
