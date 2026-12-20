package velrondevs.codechickenlib.model;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import velrondevs.codechickenlib.render.item.IItemRenderer;

import java.util.function.Consumer;

public class ItemRendererModel implements ItemModel {

    private final IItemRenderer renderer;

    public ItemRendererModel(IItemRenderer renderer) {
        this.renderer = renderer;
    }

    public IItemRenderer getRenderer() {
        return renderer;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext ctx, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        output.appendModelIdentityElement(new Identity(this, item.getComponentsPatch()));
        output.setAnimated();
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        layer.setLocalTransform(renderer.getLayerTransformMatrix(ctx));
        layer.setExtents(UNIT_CUBE);
        layer.setupSpecialModel(new Adapter(renderer, ctx), item);
    }

    private record Identity(ItemRendererModel model, DataComponentPatch components) {
    }

    private static final java.util.function.Supplier<Vector3fc[]> UNIT_CUBE = () -> {
        Vector3fc[] corners = new Vector3fc[8];
        for (int i = 0; i < 8; i++) {
            corners[i] = new Vector3f(i & 1, (i >> 1) & 1, (i >> 2) & 1);
        }
        return corners;
    };

    private record Adapter(IItemRenderer renderer, ItemDisplayContext ctx) implements SpecialModelRenderer<ItemStack> {

        @Override
        public void submit(@Nullable ItemStack stack, PoseStack poseStack, SubmitNodeCollector collector, int light, int overlay, boolean hasFoil, int outlineColor) {
            if (stack == null) return;
            renderer.renderItem(stack, ctx, poseStack, Minecraft.getInstance().renderBuffers().bufferSource(), light, overlay);
        }

        @Override
        public void getExtents(Consumer<Vector3fc> output) {
            for (Vector3fc corner : UNIT_CUBE.get()) {
                output.accept(corner);
            }
        }

        @Override
        public @Nullable ItemStack extractArgument(ItemStack stack) {
            return stack;
        }
    }
}
