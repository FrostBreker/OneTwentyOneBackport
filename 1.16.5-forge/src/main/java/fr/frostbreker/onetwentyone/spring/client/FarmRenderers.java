package fr.frostbreker.onetwentyone.spring.client;

import com.mojang.blaze3d.matrix.MatrixStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.compat.model.EntityRendererProvider;
import fr.frostbreker.onetwentyone.compat.model.LayerModels;
import fr.frostbreker.onetwentyone.spring.Climate;
import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import net.minecraft.client.renderer.IRenderTypeBuffer;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.MooshroomRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.client.renderer.entity.model.ChickenModel;
import net.minecraft.client.renderer.entity.model.CowModel;
import net.minecraft.client.renderer.entity.model.PigModel;
import net.minecraft.entity.passive.ChickenEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.MooshroomEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.util.ResourceLocation;

/** The renderers of the game, with the body and the skin of the climate of the animal. */
final class FarmRenderers {
    private FarmRenderers() {
    }

    private static ResourceLocation skin(String path) {
        return OneTwentyOneMod.id("textures/entity/" + path + ".png");
    }

    static final class PigOfClimate extends PigRenderer {
        private static final ResourceLocation WARM = skin("pig/warm_pig");
        private static final ResourceLocation COLD = skin("pig/cold_pig");
        private final PigModel<PigEntity> usual;
        private final PigModel<PigEntity> cold;

        PigOfClimate(EntityRendererProvider.Context context) {
            super(context.getEntityRenderDispatcher());
            this.usual = this.model;
            this.cold = LayerModels.pig(context.bakeLayer(FarmModels.COLD_PIG));
        }

        @Override
        public void render(PigEntity pig, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
            this.model = ClimateAnimal.get(pig) == Climate.COLD ? this.cold : this.usual;
            super.render(pig, yaw, partialTick, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(PigEntity pig) {
            return switch (ClimateAnimal.get(pig)) {
                case WARM -> WARM;
                case COLD -> COLD;
                case TEMPERATE -> super.getTextureLocation(pig);
            };
        }
    }

    static final class CowOfClimate extends CowRenderer {
        private static final ResourceLocation TEMPERATE = skin("cow/temperate_cow");
        private static final ResourceLocation WARM = skin("cow/warm_cow");
        private static final ResourceLocation COLD = skin("cow/cold_cow");
        private final CowModel<CowEntity> usual;
        private final CowModel<CowEntity> warm;
        private final CowModel<CowEntity> cold;

        CowOfClimate(EntityRendererProvider.Context context) {
            super(context.getEntityRenderDispatcher());
            this.usual = LayerModels.cow(context.bakeLayer(FarmModels.COW));
            this.warm = LayerModels.cow(context.bakeLayer(FarmModels.WARM_COW));
            this.cold = LayerModels.cow(context.bakeLayer(FarmModels.COLD_COW));
            this.model = this.usual;
        }

        @Override
        public void render(CowEntity cow, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
            this.model = switch (ClimateAnimal.get(cow)) {
                case WARM -> this.warm;
                case COLD -> this.cold;
                case TEMPERATE -> this.usual;
            };
            super.render(cow, yaw, partialTick, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(CowEntity cow) {
            return switch (ClimateAnimal.get(cow)) {
                case WARM -> WARM;
                case COLD -> COLD;
                case TEMPERATE -> TEMPERATE;
            };
        }
    }

    static final class Mooshroom extends MooshroomRenderer {
        private static final ResourceLocation RED = skin("cow/red_mooshroom");
        private static final ResourceLocation BROWN = skin("cow/brown_mooshroom");

        Mooshroom(EntityRendererProvider.Context context) {
            super(context.getEntityRenderDispatcher());
            this.model = LayerModels.cow(context.bakeLayer(FarmModels.COW));
        }

        @Override
        public ResourceLocation getTextureLocation(MooshroomEntity cow) {
            return cow.getMushroomType() == MooshroomEntity.Type.BROWN ? BROWN : RED;
        }
    }

    static final class ChickenOfClimate extends ChickenRenderer {
        private static final ResourceLocation WARM = skin("chicken/warm_chicken");
        private static final ResourceLocation COLD = skin("chicken/cold_chicken");
        private final ChickenModel<ChickenEntity> usual;
        private final ChickenModel<ChickenEntity> cold;

        ChickenOfClimate(EntityRendererProvider.Context context) {
            super(context.getEntityRenderDispatcher());
            this.usual = this.model;
            this.cold = LayerModels.chicken(context.bakeLayer(FarmModels.COLD_CHICKEN));
        }

        @Override
        public void render(ChickenEntity chicken, float yaw, float partialTick, MatrixStack pose, IRenderTypeBuffer buffers, int light) {
            this.model = ClimateAnimal.get(chicken) == Climate.COLD ? this.cold : this.usual;
            super.render(chicken, yaw, partialTick, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(ChickenEntity chicken) {
            return switch (ClimateAnimal.get(chicken)) {
                case WARM -> WARM;
                case COLD -> COLD;
                case TEMPERATE -> super.getTextureLocation(chicken);
            };
        }
    }
}
