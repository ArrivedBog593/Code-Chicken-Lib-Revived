package velrondevs.codechickenlib.gui.modular.lib;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;

public record GuiRenderType(RenderPipeline pipeline, @Nullable Identifier texture) {

    public static final GuiRenderType SOLID = new GuiRenderType(RenderPipelines.GUI, null);

    public static GuiRenderType gui() {
        return SOLID;
    }

    public static GuiRenderType textured(Identifier texture) {
        return new GuiRenderType(RenderPipelines.GUI_TEXTURED, texture);
    }

    public boolean isTextured() {
        return texture != null;
    }

    public TextureSetup textureSetup() {
        if (texture == null) {
            return TextureSetup.noTexture();
        }
        AbstractTexture tex = Minecraft.getInstance().getTextureManager().getTexture(texture);
        GpuTextureView view = tex.getTextureView();
        return TextureSetup.singleTexture(view, tex.getSampler());
    }
}
