package velrondevs.codechickenlib.internal;

import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.PoseStack;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import velrondevs.codechickenlib.CodeChickenLib;
import velrondevs.codechickenlib.colour.EnumColour;
import velrondevs.codechickenlib.render.RenderUtils;
import velrondevs.codechickenlib.render.buffer.TransformingVertexConsumer;
import velrondevs.codechickenlib.vec.Cuboid6;

/**
 * Created by covers1624 on 9/06/18.
 */
@EventBusSubscriber (modid = CodeChickenLib.MOD_ID, value = Dist.CLIENT)
public class HighlightHandler {

    private static final CrashLock LOCK = new CrashLock("Already Initialized");

    private static final Cuboid6 BOX = Cuboid6.full.copy().expand(0.02);
    private static final float[] RED = EnumColour.RED.getColour(128).packArray();

    @Nullable
    public static BlockPos highlight;
    public static boolean useDepth = true;

    private static final RenderPipeline BOX_PIPELINE = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(CodeChickenLib.MOD_ID, "pipeline/highlight_box"))
            .withCull(false)
            .build();

    private static final RenderPipeline BOX_NO_DEPTH_PIPELINE = RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
            .withLocation(Identifier.fromNamespaceAndPath(CodeChickenLib.MOD_ID, "pipeline/highlight_box_no_depth"))
            .withCull(false)
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .build();

    private static final RenderType box = RenderType.create("ccl:box_depth", RenderSetup.builder(BOX_PIPELINE).createRenderSetup());
    private static final RenderType boxNoDepth = RenderType.create("ccl:box_no_depth", RenderSetup.builder(BOX_NO_DEPTH_PIPELINE).createRenderSetup());

    public static void init() {
        LOCK.lock();
        NeoForge.EVENT_BUS.addListener(HighlightHandler::renderLevelLast);
    }

    @SubscribeEvent
    static void registerPipelines(RegisterRenderPipelinesEvent event) {
        event.registerPipeline(BOX_PIPELINE);
        event.registerPipeline(BOX_NO_DEPTH_PIPELINE);
    }

    private static void renderLevelLast(RenderLevelStageEvent.AfterTranslucentParticles event) {
        if (highlight != null) {
            MultiBufferSource.BufferSource source = Minecraft.getInstance().renderBuffers().bufferSource();
            Vec3 cameraPos = event.getLevelRenderState().cameraRenderState.pos;
            PoseStack pStack = event.getPoseStack();
            pStack.pushPose();

            pStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
            pStack.translate(highlight.getX(), highlight.getY(), highlight.getZ());

            RenderType type = useDepth ? box : boxNoDepth;
            RenderUtils.bufferCuboidSolid(
                    new TransformingVertexConsumer(source.getBuffer(type), pStack),
                    BOX,
                    RED[0], RED[1], RED[2], RED[3]
            );

            source.endBatch(type);

            pStack.popPose();
        }
    }

}
