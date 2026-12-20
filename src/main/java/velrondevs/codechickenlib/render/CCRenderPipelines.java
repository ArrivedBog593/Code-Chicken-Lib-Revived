package velrondevs.codechickenlib.render;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.ColorTargetState;
import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import velrondevs.codechickenlib.CodeChickenLib;

@EventBusSubscriber (modid = CodeChickenLib.MOD_ID, value = Dist.CLIENT)
public class CCRenderPipelines {

    public static final RenderPipeline SOLID_BLOCK_TRIANGLES = RenderPipeline.builder(RenderPipelines.BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(CodeChickenLib.MOD_ID, "pipeline/solid_block_triangles"))
            .withVertexFormat(DefaultVertexFormat.BLOCK, VertexFormat.Mode.TRIANGLES)
            .build();

    public static final RenderPipeline TRANSLUCENT_BLOCK_TRIANGLES = RenderPipeline.builder(RenderPipelines.BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(CodeChickenLib.MOD_ID, "pipeline/translucent_block_triangles"))
            .withShaderDefine("ALPHA_CUTOUT", 0.01F)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .withVertexFormat(DefaultVertexFormat.BLOCK, VertexFormat.Mode.TRIANGLES)
            .build();

    public static final RenderPipeline SOLID_BLOCK_NO_CULL = RenderPipeline.builder(RenderPipelines.BLOCK_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(CodeChickenLib.MOD_ID, "pipeline/solid_block_no_cull"))
            .withCull(false)
            .build();

    @SubscribeEvent
    static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(SOLID_BLOCK_TRIANGLES);
        event.registerPipeline(TRANSLUCENT_BLOCK_TRIANGLES);
        event.registerPipeline(SOLID_BLOCK_NO_CULL);
    }
}
