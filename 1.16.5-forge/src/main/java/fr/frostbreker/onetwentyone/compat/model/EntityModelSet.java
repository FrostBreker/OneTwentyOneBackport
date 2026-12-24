package fr.frostbreker.onetwentyone.compat.model;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** The layers that the mod registered. */
public final class EntityModelSet {
    public static final EntityModelSet INSTANCE = new EntityModelSet();
    private final Map<ModelLayerLocation, Supplier<LayerDefinition>> layers = new HashMap<>();

    private EntityModelSet() {
    }

    void add(ModelLayerLocation location, Supplier<LayerDefinition> layer) {
        this.layers.put(location, layer);
    }

    public ModelPart bakeLayer(ModelLayerLocation location) {
        Supplier<LayerDefinition> layer = this.layers.get(location);
        if (layer == null) {
            throw new IllegalArgumentException("No model for layer " + location);
        }
        return layer.get().bakeRoot();
    }
}
