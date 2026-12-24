package fr.frostbreker.onetwentyone.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;

import javax.annotation.Nullable;
import java.util.Objects;

/** What a part of a model can do in later versions of the game: grow, hide without its children, and go back to its first pose. */
public interface Parts {
    void onetwentyone$grow(float x, float y, float z);

    void onetwentyone$resetScale();

    void onetwentyone$setSkipDraw(boolean skip);

    void onetwentyone$setFirstPose(PartPose pose);

    @Nullable
    PartPose onetwentyone$getFirstPose();

    @Nullable
    ModelPart onetwentyone$getChildOrNull(String name);

    static Parts of(ModelPart part) {
        return (Parts) (Object) part;
    }

    static void reset(ModelPart root) {
        root.getAllParts().forEach(part -> {
            PartPose first = of(part).onetwentyone$getFirstPose();
            if (first != null) {
                part.loadPose(first);
            }
            of(part).onetwentyone$resetScale();
        });
    }

    @Nullable
    static ModelPart find(ModelPart root, String name) {
        return name.equals("root") ? root : root.getAllParts().map(part -> of(part).onetwentyone$getChildOrNull(name)).filter(Objects::nonNull).findFirst().orElse(null);
    }
}
