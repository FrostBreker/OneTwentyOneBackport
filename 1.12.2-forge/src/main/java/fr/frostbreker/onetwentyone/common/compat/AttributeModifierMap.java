package fr.frostbreker.onetwentyone.common.compat;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;

import java.util.LinkedHashMap;
import java.util.Map;

/** The attributes that a mob starts with. */
public final class AttributeModifierMap {
    private AttributeModifierMap() {
    }

    public static final class MutableAttribute {
        private final Map<IAttribute, Double> values = new LinkedHashMap<>();

        public MutableAttribute add(IAttribute attribute, double value) {
            this.values.put(attribute, value);
            return this;
        }

        public void apply(EntityLivingBase entity) {
            this.values.forEach((attribute, value) -> {
                IAttributeInstance instance = entity.getEntityAttribute(attribute);
                (instance == null ? entity.getAttributeMap().registerAttribute(attribute) : instance).setBaseValue(value);
            });
        }
    }
}
