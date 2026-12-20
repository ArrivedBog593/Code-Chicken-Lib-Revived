package velrondevs.codechickenlib.gui.modular.lib;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3x2f;
import org.joml.Vector2f;

record GuiQuadState(
        RenderPipeline pipeline,
        TextureSetup textureSetup,
        Matrix3x2f pose,
        float[] x,
        float[] y,
        float[] u,
        float[] v,
        int[] argb,
        boolean textured,
        @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds
) implements GuiElementRenderState {

    static GuiQuadState create(RenderPipeline pipeline, TextureSetup textureSetup, Matrix3x2f pose, float[] x, float[] y, float[] u, float[] v, int[] argb, boolean textured, @Nullable ScreenRectangle scissor) {
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        Vector2f tmp = new Vector2f();
        for (int i = 0; i < 4; i++) {
            pose.transformPosition(x[i], y[i], tmp);
            minX = Math.min(minX, tmp.x);
            minY = Math.min(minY, tmp.y);
            maxX = Math.max(maxX, tmp.x);
            maxY = Math.max(maxY, tmp.y);
        }
        int ix = (int) Math.floor(minX);
        int iy = (int) Math.floor(minY);
        ScreenRectangle bounds = new ScreenRectangle(ix, iy, (int) Math.ceil(maxX) - ix, (int) Math.ceil(maxY) - iy);
        if (scissor != null) {
            bounds = scissor.intersection(bounds);
        }
        return new GuiQuadState(pipeline, textureSetup, pose, x, y, u, v, argb, textured, scissor, bounds);
    }

    @Override
    public void buildVertices(VertexConsumer consumer) {
        for (int i = 0; i < 4; i++) {
            VertexConsumer vertex = consumer.addVertexWith2DPose(pose, x[i], y[i]);
            if (textured) {
                vertex.setUv(u[i], v[i]);
            }
            vertex.setColor(argb[i]);
        }
    }
}
