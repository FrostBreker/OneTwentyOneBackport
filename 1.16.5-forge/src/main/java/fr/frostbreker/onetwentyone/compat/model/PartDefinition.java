package fr.frostbreker.onetwentyone.compat.model;

import java.util.LinkedHashMap;
import java.util.Map;

/** A named part of a model with its boxes, rest pose and children. */
public final class PartDefinition {
    private final CubeListBuilder cubes;
    private final PartPose pose;
    private final Map<String, PartDefinition> children = new LinkedHashMap<>();

    PartDefinition(CubeListBuilder cubes, PartPose pose) {
        this.cubes = cubes;
        this.pose = pose;
    }

    public PartDefinition addOrReplaceChild(String name, CubeListBuilder cubes, PartPose pose) {
        PartDefinition child = new PartDefinition(cubes, pose);
        PartDefinition old = this.children.put(name, child);
        if (old != null) {
            child.children.putAll(old.children);
        }
        return child;
    }

    public PartDefinition getChild(String name) {
        return this.children.get(name);
    }

    ModelPart bake(int texWidth, int texHeight) {
        ModelPart part = new ModelPart(texWidth, texHeight, this.pose);
        for (float[] b : this.cubes.boxes) {
            part.texOffs((int) b[0], (int) b[1]).addBox(b[2], b[3], b[4], b[5], b[6], b[7], b[8], b[9] != 0.0F);
        }
        this.children.forEach((name, child) -> part.addNamedChild(name, child.bake(texWidth, texHeight)));
        return part;
    }
}
