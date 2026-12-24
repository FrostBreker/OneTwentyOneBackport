package fr.frostbreker.onetwentyone.garden.client;

import com.mojang.datafixers.util.Pair;
import fr.frostbreker.onetwentyone.OneTwentyOneMod;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;

public class PaleOakBoatRenderer extends BoatRenderer {
    private final Pair<ResourceLocation, ListModel<Boat>> model;

    public PaleOakBoatRenderer(EntityRendererProvider.Context context, boolean chest) {
        super(context, chest);
        ListModel<Boat> boat = chest ? new ChestBoatModel(context.bakeLayer(ModelLayers.createChestBoatModelName(Boat.Type.OAK)))
                : new BoatModel(context.bakeLayer(ModelLayers.createBoatModelName(Boat.Type.OAK)));
        this.model = Pair.of(OneTwentyOneMod.id("textures/entity/" + (chest ? "chest_boat" : "boat") + "/pale_oak.png"), boat);
    }

    @Override
    public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(Boat boat) {
        return this.model;
    }
}
