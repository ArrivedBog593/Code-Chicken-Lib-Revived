package velrondevs.codechickenlib.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import net.minecraft.world.item.ItemDisplayContext;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import velrondevs.codechickenlib.util.TransformUtils;

public interface PerspectiveModel {

    /**
     * The {@link PerspectiveModelState} for this model.
     *
     * @return The state or {@code null} for vanilla behaviour.
     */
    @Nullable
    PerspectiveModelState getModelState();

    default Transformation getTransform(ItemDisplayContext context) {
        PerspectiveModelState modelState = getModelState();
        return modelState != null ? modelState.getTransform(context) : Transformation.IDENTITY;
    }

    default Matrix4f getTransformMatrix(ItemDisplayContext context) {
        return getTransform(context).getMatrixCopy();
    }

    default Matrix4f getLayerTransformMatrix(ItemDisplayContext context) {
        return new Matrix4f().translation(0.5F, 0.5F, 0.5F).mul(getTransformMatrix(context)).translate(-0.5F, -0.5F, -0.5F);
    }

    default void applyTransform(ItemDisplayContext context, PoseStack pStack, boolean leftFlip) {
        PerspectiveModelState modelState = getModelState();
        if (modelState == null) return;

        Transformation transform = modelState.getTransform(context);

        Vector3fc trans = transform.translation();
        pStack.translate(trans.x(), trans.y(), trans.z());

        pStack.mulPose(transform.leftRotation());

        Vector3fc scale = transform.scale();
        pStack.scale(scale.x(), scale.y(), scale.z());

        pStack.mulPose(transform.rightRotation());
    }
}
