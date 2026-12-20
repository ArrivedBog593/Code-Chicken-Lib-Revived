package velrondevs.codechickenlib.internal;

import com.google.common.base.Suppliers;
import com.mojang.blaze3d.ProjectionType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.PoseStack;
import net.covers1624.quack.image.AnimatedGifEncoder;
import net.covers1624.quack.io.IOUtils;
import net.covers1624.quack.platform.OperatingSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Projection;
import net.minecraft.client.renderer.ProjectionMatrixBuffer;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import javax.imageio.ImageIO;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * Mostly internal, intended for developer use.
 * <p>
 * May change at any time.
 * <p>
 * Created by covers1624 on 27/2/23.
 */
public class ItemFileRenderer {

    public static final int DEFAULT_RES = 512;

    private static final Logger LOGGER = LogManager.getLogger();
    private static final LinkedList<RenderTask> tasks = new LinkedList<>();
    private static final Path OUTPUT = Paths.get("exports");
    private static @Nullable RenderTarget target;

    public static void renderStatic(ItemStack stack, String file, int resolution) {
        tasks.add(new StaticRenderTask(stack, resolution, OUTPUT.resolve(file)));
    }

    public static void addGifRenderTask(ItemStack stack, String file, int resolution, int fps, int duration) {
        tasks.add(new GifRenderTask(stack, resolution, OUTPUT.resolve(file), fps, duration));
    }

    public static boolean addWebpRenderTask(ItemStack stack, String file, int resolution, int fps, int duration) {
        if (!WebpRenderTask.isFfmpegAvailable()) return false;

        tasks.add(new WebpRenderTask(stack, resolution, OUTPUT.resolve(file), fps, duration));
        return true;
    }

    public static void tick() {
        RenderTask task = tasks.peek();
        if (task != null && guardRender(task)) {
            tasks.pop();
        }
    }

    private static boolean guardRender(RenderTask task) {
        try {
            return task.render();
        } catch (Throwable ex) {
            LOGGER.error("Failed to render.", ex);
            return true;
        }
    }

    private static abstract class RenderTask {

        private static final boolean DEBUG = Boolean.getBoolean("ccl.ItemFileRenderer.debug");

        protected final ItemStack stack;

        protected final int resolution;
        protected final Path path;

        private RenderTask(ItemStack stack, int resolution, Path path) {
            this.stack = stack;
            this.resolution = resolution;
            this.path = path;
        }

        /**
         * Perform the render operation.
         *
         * @return If the render operation is complete.
         */
        protected abstract boolean render() throws IOException;

        protected NativeImage takeItemScreenshot() {
            long start = System.nanoTime();
            Minecraft mc = Minecraft.getInstance();

            RenderTarget target = ItemFileRenderer.target;
            if (target == null || target.width != resolution || target.height != resolution) {
                if (target != null) {
                    target.destroyBuffers();
                }
                target = ItemFileRenderer.target = new TextureTarget("ccl_item_file_renderer", resolution, resolution, true);
            }
            GpuTextureView colorView = requireNonNull(target.getColorTextureView());
            GpuTextureView depthView = requireNonNull(target.getDepthTextureView());
            GpuTexture colorTexture = requireNonNull(target.getColorTexture());
            GpuTexture depthTexture = requireNonNull(target.getDepthTexture());

            CommandEncoder encoder = RenderSystem.getDevice().createCommandEncoder();
            encoder.clearColorAndDepthTextures(colorTexture, 0, depthTexture, 1.0);

            TrackingItemStackRenderState renderState = new TrackingItemStackRenderState();
            mc.getItemModelResolver().updateForTopItem(renderState, stack, ItemDisplayContext.GUI, mc.level, null, 0);

            PoseStack poseStack = new PoseStack();
            poseStack.translate(resolution / 2.0F, resolution / 2.0F, 0.0F);
            poseStack.scale(resolution, -resolution, resolution);

            ProjectionMatrixBuffer projectionBuffer = new ProjectionMatrixBuffer("ccl_item_file_renderer");
            try {
                Projection projection = new Projection();
                projection.setupOrtho(-1000.0F, 1000.0F, resolution, resolution, true);

                RenderSystem.outputColorTextureOverride = colorView;
                RenderSystem.outputDepthTextureOverride = depthView;
                RenderSystem.setProjectionMatrix(projectionBuffer.getBuffer(projection), ProjectionType.ORTHOGRAPHIC);
                mc.gameRenderer.getLighting().setupFor(renderState.usesBlockLight() ? Lighting.Entry.ITEMS_3D : Lighting.Entry.ITEMS_FLAT);
                long preRender = System.nanoTime();
                if (DEBUG) LOGGER.info("Setup: {}ns", preRender - start);

                renderState.submit(poseStack, mc.gameRenderer.getSubmitNodeStorage(), LightCoordsUtil.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0);
                mc.gameRenderer.getFeatureRenderDispatcher().renderAllFeatures();
                mc.renderBuffers().bufferSource().endBatch();
                if (DEBUG) LOGGER.info("Render: {}ns", System.nanoTime() - preRender);
            } finally {
                RenderSystem.outputColorTextureOverride = null;
                RenderSystem.outputDepthTextureOverride = null;
                projectionBuffer.close();
                mc.gameRenderer.getLighting().setupFor(Lighting.Entry.ITEMS_3D);
            }

            long postRender = System.nanoTime();
            int pixelSize = colorTexture.getFormat().pixelSize();
            GpuBuffer buffer = RenderSystem.getDevice().createBuffer(() -> "CCL item screenshot buffer", GpuBuffer.USAGE_MAP_READ | GpuBuffer.USAGE_COPY_DST, (long) resolution * resolution * pixelSize);
            NativeImage image = new NativeImage(resolution, resolution, false);
            try {
                encoder.copyTextureToBuffer(colorTexture, buffer, 0L, () -> { }, 0);
                try (GpuBuffer.MappedView view = encoder.mapBuffer(buffer, true, false)) {
                    for (int y = 0; y < resolution; y++) {
                        for (int x = 0; x < resolution; x++) {
                            int abgr = view.data().getInt((x + y * resolution) * pixelSize);
                            image.setPixelABGR(x, resolution - y - 1, abgr);
                        }
                    }
                }
            } finally {
                buffer.close();
            }
            if (DEBUG) LOGGER.info("Screenshot: {}ns", System.nanoTime() - postRender);
            return image;
        }
    }

    private static class StaticRenderTask extends RenderTask {

        private StaticRenderTask(ItemStack stack, int resolution, Path path) {
            super(stack, resolution, path);
        }

        @Override
        protected boolean render() throws IOException {
            try (NativeImage image = takeItemScreenshot()) {
                image.writeToFile(IOUtils.makeParents(path));
            }
            return true;
        }
    }

    private static abstract class AnimatedRenderTask extends RenderTask {

        protected final int fps;
        protected final long targetDuration;

        protected final List<NativeImage> frames;
        protected final long frameDelay;

        protected long startTime = -1;
        protected long lastFrame;

        private @Nullable CompletableFuture<Void> finalizeTask;

        private AnimatedRenderTask(ItemStack stack, int resolution, Path path, int fps, int duration) {
            super(stack, resolution, path);
            this.fps = fps;
            this.targetDuration = TimeUnit.SECONDS.toMillis(duration);

            frames = new ArrayList<>(duration * fps);
            frameDelay = (long) ((1F / fps) * 1000F);
        }

        @Override
        protected boolean render() {
            long currTime = System.currentTimeMillis();
            if (startTime == -1) {
                startTime = currTime;
            }
            if (startTime + targetDuration <= currTime) {
                if (finalizeTask == null) {
                    finalizeTask = CompletableFuture.runAsync(() -> {
                        try {
                            serialize();
                        } catch (Throwable ex) {
                            LOGGER.error("Failed to serialize item render task.", ex);
                        }
                    });
                }
                return finalizeTask.isDone();
            }

            // Wait more for next frame.
            if (lastFrame + frameDelay > currTime) return false;
            lastFrame = currTime;
            frames.add(takeItemScreenshot());
            LOGGER.info("Captured frame {} / {}", frames.size(), ((targetDuration / 1000) * fps));
            return false;
        }

        protected abstract void serialize() throws IOException;
    }

    private static class GifRenderTask extends AnimatedRenderTask {

        private GifRenderTask(ItemStack stack, int resolution, Path path, int fps, int duration) {
            super(stack, resolution, path, fps, duration);
        }

        @Override
        protected void serialize() throws IOException {
            try (OutputStream os = Files.newOutputStream(IOUtils.makeParents(path))) {
                AnimatedGifEncoder encoder = new AnimatedGifEncoder();
                encoder.start(os);
                encoder.setDelay((int) frameDelay);
                encoder.setRepeat(0);  // Always repeat.
                encoder.setQuality(1); // Best quality possible.
                for (int i = 0; i < frames.size(); i++) {
                    LOGGER.info("Encoding Frame {} / {}", i + 1, frames.size());
                    NativeImage frame = frames.get(i);
                    try (frame) {
                        Path tmp = Files.createTempFile("ccl_frame", ".png");
                        try {
                            frame.writeToFile(tmp);
                            encoder.addFrame(ImageIO.read(tmp.toFile()));
                        } finally {
                            Files.deleteIfExists(tmp);
                        }
                    }
                }
                encoder.finish();
                LOGGER.info("Finished writing gif.");
            }
        }
    }

    private static class WebpRenderTask extends AnimatedRenderTask {

        public static final Supplier<@Nullable String> FFMPEG_BINARY = Suppliers.memoize(() -> {
            String ffmpeg = System.getProperty("ccl.ffmpeg", "ffmpeg" + (OperatingSystem.current().isWindows() ? ".exe" : ""));
            LOGGER.info("Probing for ffmpeg with {}", ffmpeg);
            try {
                int ret = runFfmpeg(List.of(ffmpeg, "-version"), LOGGER::info);
                if (ret == 0) {
                    LOGGER.info("ffmpeg available via {}", ffmpeg);
                    return ffmpeg;
                }
                LOGGER.error("Failed to find working ffmpeg. Got exit code: {}", ret);
            } catch (IOException ex) {
                LOGGER.error("Failed to find ffmpeg. Exception whilst running command.", ex);
            }
            return null;
        });

        public static boolean isFfmpegAvailable() {
            return FFMPEG_BINARY.get() != null;
        }

        private WebpRenderTask(ItemStack stack, int resolution, Path path, int fps, int duration) {
            super(stack, resolution, path, fps, duration);
        }

        @Override
        protected void serialize() throws IOException {
            Path tempDir = path.getParent().resolve(path.getFileName() + ".tmp");
            Files.createDirectories(tempDir);
            LOGGER.info("Dumping frames to temp directory..");
            int i = 0;
            List<Path> tempFiles = new ArrayList<>(frames.size() + 1);
            for (NativeImage frame : frames) {
                try (frame) {
                    Path file = tempDir.resolve(i++ + ".png");
                    LOGGER.info("Dumping: {}", file);
                    tempFiles.add(file);
                    frame.writeToFile(file);
                }
            }
            tempFiles.add(tempDir);

            int ret = runFfmpeg(
                    List.of(
                            requireNonNull(FFMPEG_BINARY.get()),
                            "-y",
                            "-framerate", String.valueOf(fps),
                            "-i", tempDir.toAbsolutePath() + "/%d.png",
                            "-loop", "0",
                            "-lossless", "1",
                            "-compression_level", "0",
                            path.toAbsolutePath().toString()
                    ),
                    LOGGER::info
            );
            if (ret != 0) {
                LOGGER.error("ffmpeg exited with exit code {}", ret);
            } else {
                LOGGER.info("ffmpeg success!");
            }

            for (Path tempFile : tempFiles) {
                Files.deleteIfExists(tempFile);
            }
        }

        private static int runFfmpeg(List<String> args, Consumer<String> out) throws IOException {
            ProcessBuilder pb = new ProcessBuilder(args);
            pb.redirectErrorStream(true);
            Process proc = pb.start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(proc.getInputStream(), StandardCharsets.UTF_8))) {
                reader.lines().forEach(out);
            }
            proc.onExit().join();
            return proc.exitValue();
        }
    }
}
