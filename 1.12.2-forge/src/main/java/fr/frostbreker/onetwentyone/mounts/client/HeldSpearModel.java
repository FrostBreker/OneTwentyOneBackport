package fr.frostbreker.onetwentyone.mounts.client;

import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.util.EnumHandSide;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.apache.commons.lang3.tuple.Pair;

import javax.vecmath.Matrix4f;

/** A flat picture in the inventory, a long spear in a hand, which moves with the arm. */
@SideOnly(Side.CLIENT)
public final class HeldSpearModel extends BakedModelWrapper<IBakedModel> {
    private final IBakedModel held;

    public HeldSpearModel(IBakedModel flat, IBakedModel held) {
        super(flat);
        this.held = held;
    }

    @Override
    public Pair<? extends IBakedModel, Matrix4f> handlePerspective(ItemCameraTransforms.TransformType type) {
        switch (type) {
            case THIRD_PERSON_LEFT_HAND:
            case THIRD_PERSON_RIGHT_HAND:
                // The game has not applied the transformations of the model yet.
                SpearClient.moveItem(type == ItemCameraTransforms.TransformType.THIRD_PERSON_LEFT_HAND ? EnumHandSide.LEFT : EnumHandSide.RIGHT);
                return this.held.handlePerspective(type);
            case FIRST_PERSON_LEFT_HAND:
            case FIRST_PERSON_RIGHT_HAND:
                return this.held.handlePerspective(type);
            default:
                return super.handlePerspective(type);
        }
    }
}
