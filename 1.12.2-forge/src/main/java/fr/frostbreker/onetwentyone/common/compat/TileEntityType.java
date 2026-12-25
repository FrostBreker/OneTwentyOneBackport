package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.registries.IForgeRegistryEntry;

/** A kind of block entity of the mod. */
public final class TileEntityType<T extends TileEntity> extends IForgeRegistryEntry.Impl<TileEntityType<?>> {
    private final Class<T> type;

    private TileEntityType(Class<T> type) {
        this.type = type;
    }

    public static <T extends TileEntity> TileEntityType<T> of(Class<T> type) {
        return new TileEntityType<>(type);
    }

    public Class<T> type() {
        return this.type;
    }

    /** The game has no registry event for them. */
    public void add() {
        GameRegistry.registerTileEntity(this.type, this.getRegistryName());
    }
}
