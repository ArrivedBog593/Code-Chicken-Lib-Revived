package velrondevs.codechickenlib.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.state.level.BlockOutlineRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.CustomBlockOutlineRenderer;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import velrondevs.codechickenlib.raytracer.VoxelShapeBlockHitResult;
import velrondevs.codechickenlib.vec.Matrix4;

public class CCRenderEventHandler {

    private static final CrashLock LOCK = new CrashLock("Already Initialized");

    public static int renderTime;
    public static float renderFrame;

    public static void init() {
        LOCK.lock();
        NeoForge.EVENT_BUS.addListener(CCRenderEventHandler::clientTick);
        NeoForge.EVENT_BUS.addListener(CCRenderEventHandler::renderTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, CCRenderEventHandler::onExtractBlockOutline);
    }

    private static void clientTick(ClientTickEvent.Post event) {
        renderTime++;
    }

    private static void renderTick(RenderFrameEvent.Pre event) {
        renderFrame = event.getPartialTick().getGameTimeDeltaPartialTick(true);
    }

    private static void onExtractBlockOutline(ExtractBlockOutlineRenderStateEvent event) {
        //We have found a CuboidRayTraceResult, Lets render it properly..
        if (event.getHitResult() instanceof VoxelShapeBlockHitResult voxelHit) {
            VoxelShape shape = voxelHit.shape;
            BlockPos pos = voxelHit.getBlockPos();
            event.addCustomRenderer(new ShapeOutlineRenderer(pos, shape));
        }
    }

    private record ShapeOutlineRenderer(BlockPos pos, VoxelShape shape) implements CustomBlockOutlineRenderer {

        @Override
        public boolean render(BlockOutlineRenderState renderState, MultiBufferSource.BufferSource buffer, PoseStack poseStack, boolean translucentPass, LevelRenderState levelRenderState) {
            if (renderState.isTranslucent() == translucentPass) {
                Vec3 cameraPos = levelRenderState.cameraRenderState.pos;
                Matrix4 mat = new Matrix4(poseStack);
                mat.translate(pos);
                mat.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
                RenderUtils.bufferShapeHitBox(mat, buffer, shape);
                buffer.endLastBatch();
            }
            return true;
        }
    }
}
