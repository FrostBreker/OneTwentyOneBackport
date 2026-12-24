package fr.frostbreker.onetwentyone.garden.client;

import com.mojang.datafixers.util.Pair;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;

public class PaleOakBoatRenderer extends BoatRenderer {
    public static final ModelLayerLocation CHEST_BOAT = new ModelLayerLocation(OneTwentyOneMod.id("chest_boat/pale_oak"), "main");

    private final Pair<ResourceLocation, BoatModel> model;

    public PaleOakBoatRenderer(EntityRendererProvider.Context context, boolean chest) {
        super(context);
        BoatModel boat = chest ? new ChestBoatModel(context.bakeLayer(CHEST_BOAT)) : new BoatModel(context.bakeLayer(ModelLayers.createBoatModelName(Boat.Type.OAK)));
        this.model = Pair.of(OneTwentyOneMod.id("textures/entity/" + (chest ? "chest_boat" : "boat") + "/pale_oak.png"), boat);
    }

    @Override
    public Pair<ResourceLocation, BoatModel> getModelWithLocation(Boat boat) {
        return this.model;
    }
}
