package fr.frostbreker.onetwentyone.spring.client;

import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.LayerModels;
import fr.frostbreker.onetwentyone.spring.Climate;
import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderChicken;
import net.minecraft.client.renderer.entity.RenderCow;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderMooshroom;
import net.minecraft.client.renderer.entity.RenderPig;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/** The renderers of the game, with the body and the skin of the climate of the animal. */
@SideOnly(Side.CLIENT)
final class FarmRenderers {
    private FarmRenderers() {
    }

    private static ResourceLocation skin(String path) {
        return OneTwentyOneMod.id("textures/entity/" + path + ".png");
    }

    static final class PigOfClimate extends RenderPig {
        private static final ResourceLocation WARM = skin("pig/warm_pig");
        private static final ResourceLocation COLD = skin("pig/cold_pig");
        private final ModelBase usual = this.mainModel;
        private final ModelBase cold = LayerModels.pig(FarmModels.coldPig().bakeRoot());

        PigOfClimate(RenderManager manager) {
            super(manager);
        }

        @Override
        public void doRender(EntityPig pig, double x, double y, double z, float yaw, float partialTick) {
            this.mainModel = ClimateAnimal.get(pig) == Climate.COLD ? this.cold : this.usual;
            super.doRender(pig, x, y, z, yaw, partialTick);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityPig pig) {
            return switch (ClimateAnimal.get(pig)) {
                case WARM -> WARM;
                case COLD -> COLD;
                case TEMPERATE -> super.getEntityTexture(pig);
            };
        }
    }

    static final class CowOfClimate extends RenderCow {
        private static final ResourceLocation TEMPERATE = skin("cow/temperate_cow");
        private static final ResourceLocation WARM = skin("cow/warm_cow");
        private static final ResourceLocation COLD = skin("cow/cold_cow");
        private final ModelBase usual = LayerModels.cow(FarmModels.cow().bakeRoot());
        private final ModelBase warm = LayerModels.cow(FarmModels.warmCow().bakeRoot());
        private final ModelBase cold = LayerModels.cow(FarmModels.coldCow().bakeRoot());

        CowOfClimate(RenderManager manager) {
            super(manager);
            this.mainModel = this.usual;
        }

        @Override
        public void doRender(EntityCow cow, double x, double y, double z, float yaw, float partialTick) {
            this.mainModel = switch (ClimateAnimal.get(cow)) {
                case WARM -> this.warm;
                case COLD -> this.cold;
                case TEMPERATE -> this.usual;
            };
            super.doRender(cow, x, y, z, yaw, partialTick);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityCow cow) {
            return switch (ClimateAnimal.get(cow)) {
                case WARM -> WARM;
                case COLD -> COLD;
                case TEMPERATE -> TEMPERATE;
            };
        }
    }

    static final class Mooshroom extends RenderMooshroom {
        private static final ResourceLocation RED = skin("cow/red_mooshroom");

        Mooshroom(RenderManager manager) {
            super(manager);
            this.mainModel = LayerModels.cow(FarmModels.cow().bakeRoot());
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityMooshroom cow) {
            return RED;
        }
    }

    static final class ChickenOfClimate extends RenderChicken {
        private static final ResourceLocation WARM = skin("chicken/warm_chicken");
        private static final ResourceLocation COLD = skin("chicken/cold_chicken");
        private final ModelBase usual = this.mainModel;
        private final ModelBase cold = LayerModels.chicken(FarmModels.coldChicken().bakeRoot());

        ChickenOfClimate(RenderManager manager) {
            super(manager);
        }

        @Override
        public void doRender(EntityChicken chicken, double x, double y, double z, float yaw, float partialTick) {
            this.mainModel = ClimateAnimal.get(chicken) == Climate.COLD ? this.cold : this.usual;
            super.doRender(chicken, x, y, z, yaw, partialTick);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityChicken chicken) {
            return switch (ClimateAnimal.get(chicken)) {
                case WARM -> WARM;
                case COLD -> COLD;
                case TEMPERATE -> super.getEntityTexture(chicken);
            };
        }
    }
}
