package fr.frostbreker.onetwentyone.spring.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import fr.frostbreker.onetwentyone.spring.Climate;
import fr.frostbreker.onetwentyone.spring.ClimateAnimal;
import net.minecraft.client.model.ChickenModel;
import net.minecraft.client.model.CowModel;
import net.minecraft.client.model.PigModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ChickenRenderer;
import net.minecraft.client.renderer.entity.CowRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MushroomCowRenderer;
import net.minecraft.client.renderer.entity.PigRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Chicken;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.Pig;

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
        private final PigModel<Pig> usual;
        private final PigModel<Pig> cold;

        PigOfClimate(EntityRendererProvider.Context context) {
            super(context);
            this.usual = this.model;
            this.cold = new PigModel<>(context.bakeLayer(FarmModels.COLD_PIG));
        }

        @Override
        public void render(Pig pig, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
            this.model = ClimateAnimal.get(pig) == Climate.COLD ? this.cold : this.usual;
            super.render(pig, yaw, partialTick, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(Pig pig) {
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
        private final CowModel<Cow> usual;
        private final CowModel<Cow> warm;
        private final CowModel<Cow> cold;

        CowOfClimate(EntityRendererProvider.Context context) {
            super(context);
            this.usual = new CowModel<>(context.bakeLayer(FarmModels.COW));
            this.warm = new CowModel<>(context.bakeLayer(FarmModels.WARM_COW));
            this.cold = new CowModel<>(context.bakeLayer(FarmModels.COLD_COW));
            this.model = this.usual;
        }

        @Override
        public void render(Cow cow, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
            this.model = switch (ClimateAnimal.get(cow)) {
                case WARM -> this.warm;
                case COLD -> this.cold;
                case TEMPERATE -> this.usual;
            };
            super.render(cow, yaw, partialTick, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(Cow cow) {
            return switch (ClimateAnimal.get(cow)) {
                case WARM -> WARM;
                case COLD -> COLD;
                case TEMPERATE -> TEMPERATE;
            };
        }
    }

    static final class Mooshroom extends MushroomCowRenderer {
        private static final ResourceLocation RED = skin("cow/red_mooshroom");
        private static final ResourceLocation BROWN = skin("cow/brown_mooshroom");

        Mooshroom(EntityRendererProvider.Context context) {
            super(context);
            this.model = new CowModel<>(context.bakeLayer(FarmModels.COW));
        }

        @Override
        public ResourceLocation getTextureLocation(MushroomCow cow) {
            return cow.getMushroomType() == MushroomCow.MushroomType.BROWN ? BROWN : RED;
        }
    }

    static final class ChickenOfClimate extends ChickenRenderer {
        private static final ResourceLocation WARM = skin("chicken/warm_chicken");
        private static final ResourceLocation COLD = skin("chicken/cold_chicken");
        private final ChickenModel<Chicken> usual;
        private final ChickenModel<Chicken> cold;

        ChickenOfClimate(EntityRendererProvider.Context context) {
            super(context);
            this.usual = this.model;
            this.cold = new ChickenModel<>(context.bakeLayer(FarmModels.COLD_CHICKEN));
        }

        @Override
        public void render(Chicken chicken, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
            this.model = ClimateAnimal.get(chicken) == Climate.COLD ? this.cold : this.usual;
            super.render(chicken, yaw, partialTick, pose, buffers, light);
        }

        @Override
        public ResourceLocation getTextureLocation(Chicken chicken) {
            return switch (ClimateAnimal.get(chicken)) {
                case WARM -> WARM;
                case COLD -> COLD;
                case TEMPERATE -> super.getTextureLocation(chicken);
            };
        }
    }
}
