package fr.frostbreker.onetwentyone.garden;

import com.github.bsideup.jabel.Desugar;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import fr.frostbreker.onetwentyone.init.ModParticles;
import fr.frostbreker.onetwentyone.util.J8;
import net.minecraft.network.PacketBuffer;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleType;
import net.minecraft.util.math.vector.Vector3d;

import java.util.List;

/** A grain that flies to a place, in a given color and time. */
@Desugar
public record TrailParticleOption(Vector3d target, int color, int duration) implements IParticleData {
    private static DataResult<List<Double>> fixedSize(List<Double> list) {
        return list.size() == 3 ? DataResult.success(list) : DataResult.error("A place has 3 numbers");
    }

    private static final Codec<Vector3d> PLACE = Codec.DOUBLE.listOf().comapFlatMap(list -> fixedSize(list).map(numbers -> new Vector3d(numbers.get(0), numbers.get(1), numbers.get(2))),
            place -> J8.listOf(place.x, place.y, place.z));
    public static final Codec<TrailParticleOption> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            PLACE.fieldOf("target").forGetter(TrailParticleOption::target),
            Codec.INT.fieldOf("color").forGetter(TrailParticleOption::color),
            Codec.INT.fieldOf("duration").forGetter(TrailParticleOption::duration)).apply(instance, TrailParticleOption::new));

    @SuppressWarnings("deprecation")
    public static final IParticleData.IDeserializer<TrailParticleOption> DESERIALIZER = new IParticleData.IDeserializer<TrailParticleOption>() {
        @Override
        public TrailParticleOption fromCommand(ParticleType<TrailParticleOption> type, StringReader reader) throws CommandSyntaxException {
            double[] target = new double[3];
            for (int i = 0; i < 3; i++) {
                reader.expect(' ');
                target[i] = reader.readDouble();
            }
            reader.expect(' ');
            int color = reader.readInt();
            reader.expect(' ');
            return new TrailParticleOption(new Vector3d(target[0], target[1], target[2]), color, reader.readInt());
        }

        @Override
        public TrailParticleOption fromNetwork(ParticleType<TrailParticleOption> type, PacketBuffer buffer) {
            return new TrailParticleOption(new Vector3d(buffer.readDouble(), buffer.readDouble(), buffer.readDouble()), buffer.readInt(), buffer.readVarInt());
        }
    };

    @Override
    public ParticleType<?> getType() {
        return ModParticles.TRAIL.get();
    }

    @Override
    public void writeToNetwork(PacketBuffer buffer) {
        buffer.writeDouble(this.target.x);
        buffer.writeDouble(this.target.y);
        buffer.writeDouble(this.target.z);
        buffer.writeInt(this.color);
        buffer.writeVarInt(this.duration);
    }

    @Override
    public String writeToString() {
        return "onetwentyone:trail " + this.target.x + " " + this.target.y + " " + this.target.z + " " + this.color + " " + this.duration;
    }
}
