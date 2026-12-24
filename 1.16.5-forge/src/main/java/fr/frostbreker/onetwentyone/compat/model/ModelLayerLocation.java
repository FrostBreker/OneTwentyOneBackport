package fr.frostbreker.onetwentyone.compat.model;

import net.minecraft.util.ResourceLocation;

import java.util.Objects;

/** The name of a layer of a model. */
public final class ModelLayerLocation {
    private final ResourceLocation model;
    private final String layer;

    public ModelLayerLocation(ResourceLocation model, String layer) {
        this.model = model;
        this.layer = layer;
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof ModelLayerLocation location && location.model.equals(this.model) && location.layer.equals(this.layer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.model, this.layer);
    }

    @Override
    public String toString() {
        return this.model + "#" + this.layer;
    }
}
