package fr.frostbreker.onetwentyone.common.gen;

import fr.frostbreker.onetwentyone.common.compat.C;
import net.minecraft.block.state.IBlockState;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Predicate;

/** Free space between a floor and a ceiling; either can be missing. */
public final class Column {
    private final OptionalInt floor;
    private final OptionalInt ceiling;

    public Column(OptionalInt floor, OptionalInt ceiling) {
        this.floor = floor;
        this.ceiling = ceiling;
    }

    public OptionalInt getFloor() {
        return this.floor;
    }

    public OptionalInt getCeiling() {
        return this.ceiling;
    }

    /** Free blocks between both ends. */
    public OptionalInt getHeight() {
        return this.floor.isPresent() && this.ceiling.isPresent()
                ? OptionalInt.of(this.ceiling.getAsInt() - this.floor.getAsInt() - 1) : OptionalInt.empty();
    }

    public Column withFloor(OptionalInt y) {
        return new Column(y, this.ceiling);
    }

    public Column withCeiling(OptionalInt y) {
        return new Column(this.floor, y);
    }

    public static Optional<Column> scan(World level, BlockPos pos, int range, Predicate<IBlockState> free, Predicate<IBlockState> end) {
        if (!free.test(level.getBlockState(pos))) {
            return Optional.empty();
        }
        return Optional.of(new Column(scan(level, pos, range, free, end, EnumFacing.DOWN), scan(level, pos, range, free, end, EnumFacing.UP)));
    }

    private static OptionalInt scan(World level, BlockPos pos, int range, Predicate<IBlockState> free, Predicate<IBlockState> end,
                                    EnumFacing direction) {
        BlockPos.MutableBlockPos cursor = C.mutable(pos);
        for (int i = 1; i < range && free.test(level.getBlockState(cursor)); i++) {
            cursor.move(direction);
        }
        return end.test(level.getBlockState(cursor)) ? OptionalInt.of(cursor.getY()) : OptionalInt.empty();
    }
}
