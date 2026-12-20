package velrondevs.codechickenlib.render;

import velrondevs.codechickenlib.colour.Colour;
import velrondevs.codechickenlib.colour.ColourRGBA;
import velrondevs.codechickenlib.model.CachedFormat;
import velrondevs.codechickenlib.render.buffer.ISpriteAwareVertexConsumer;
import velrondevs.codechickenlib.render.buffer.TransformingVertexConsumer;
import velrondevs.codechickenlib.render.lighting.LC;
import velrondevs.codechickenlib.render.lighting.LightMatrix;
import velrondevs.codechickenlib.render.lighting.PlanarLightModel;
import velrondevs.codechickenlib.render.pipeline.CCRenderPipeline;
import velrondevs.codechickenlib.render.pipeline.IVertexOperation;
import velrondevs.codechickenlib.render.pipeline.IVertexSource;
import velrondevs.codechickenlib.render.pipeline.VertexAttribute;
import velrondevs.codechickenlib.render.pipeline.attribute.*;
import velrondevs.codechickenlib.vec.Matrix4;
import velrondevs.codechickenlib.vec.Vector3;
import velrondevs.codechickenlib.vec.Vertex5;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.client.renderer.block.FluidModel;
import net.neoforged.neoforge.client.fluid.FluidTintSource;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import static java.util.Objects.requireNonNull;

/**
 * The core of the CodeChickenLib render system.
 * Where possible assign a local var of CCRenderState to avoid millions of calls to instance();
 * Uses a ThreadLocal system to assign each thread their own CCRenderState so we can use it in Multithreaded chunk batching.
 * <p>
 * Piping Vanilla {@link BakedQuad} instances through here possible via {@link BakedVertexSource}.
 */
public class CCRenderState {

    private static final ThreadLocal<CCRenderState> instances = ThreadLocal.withInitial(CCRenderState::new);

    //Each attrib needs to be assigned in this order to have a valid operation index.
    public final VertexAttribute<Vector3[]> normalAttrib = new NormalAttribute();
    public final VertexAttribute<int[]> colourAttrib = new ColourAttribute();
    public final VertexAttribute<int[]> lightingAttrib = new LightingAttribute();
    public final VertexAttribute<int[]> sideAttrib = new SideAttribute();
    public final VertexAttribute<LC[]> lightCoordAttrib = new LightCoordAttribute();

    //pipeline state
    public @Nullable IVertexSource model;
    public int firstVertexIndex;
    public int lastVertexIndex;
    public int vertexIndex;
    public CCRenderPipeline pipeline;
    public @Nullable VertexConsumer r;
    public @Nullable VertexFormat fmt;
    public @Nullable CachedFormat cFmt;

    //context
    /**
     * The base color, multiplied by the {@link ColourAttribute} from the bound model if present otherwise used as-is.
     */
    public int baseColour;
    /**
     * An override for the alpha colour component.
     */
    public int alphaOverride;
    /**
     * Lets the {@link LightMatrix} or {@link PlanarLightModel} know if this {@link CCRenderState} should compute lighting.
     */
    public boolean computeLighting;
    /**
     * A standard {@link LightMatrix} instance to be shared on this pipeline.
     */
    public LightMatrix lightMatrix = new LightMatrix();

    // TODO, REALLY SERIOUSLY NUKE THIS.
    // This was added as a workaround for Multipart to actually seriously disable the lighting engine,
    // when building BakedQuads for parts which don't do it themselves.
    @Deprecated (forRemoval = true)
    public boolean hackyReallyDontComputeLighting;

    //vertex outputs
    public final Vertex5 vert = new Vertex5();
    public final Vector3 normal = new Vector3();
    public int colour;
    public int brightness;
    public int overlay;
    public float lineWidth = 1F;

    //attribute storage
    public int side;
    public LC lc = new LC();
    public @Nullable TextureAtlasSprite sprite;

    private CCRenderState() {
        pipeline = new CCRenderPipeline(this);
    }

    public static CCRenderState instance() {
        return instances.get();
    }

    /**
     * Bind this {@link CCRenderState} instance to the given {@link BufferBuilder}.
     *
     * @param r The {@link BufferBuilder}.
     */
    public void bind(BufferBuilder r) {
        bind(r, r.format);
    }

    /**
     * Bind this {@link CCRenderState} to the given {@link VertexConsumer} and {@link VertexFormat}.
     *
     * @param consumer The {@link VertexConsumer} to bind to.
     * @param format   The {@link VertexFormat} of the {@link VertexConsumer}.
     */
    public void bind(VertexConsumer consumer, VertexFormat format) {
        r = consumer;
        fmt = format;
        cFmt = CachedFormat.lookup(format);
    }

    /**
     * Bind this {@link CCRenderState} to the given {@link RenderType}.
     *
     * @param renderType The {@link RenderType} to bind to.
     * @param source     The {@link MultiBufferSource} instance.
     */
    public void bind(RenderType renderType, MultiBufferSource source) {
        bind(source.getBuffer(renderType), renderType.format());
    }

    /**
     * Bind this {@link CCRenderState} to the given {@link RenderType}, applying
     * the given MatrixStack.
     *
     * @param renderType The {@link RenderType} to bind to.
     * @param source     The {@link MultiBufferSource} instance.
     * @param mStack     The {@link PoseStack} to apply.
     */
    public void bind(RenderType renderType, MultiBufferSource source, PoseStack mStack) {
        bind(new TransformingVertexConsumer(source.getBuffer(renderType), mStack), renderType.format());
    }

    /**
     * Bind this {@link CCRenderState} to the given {@link RenderType}, applying
     * the given MatrixStack.
     *
     * @param renderType The {@link RenderType} to bind to.
     * @param getter     The {@link MultiBufferSource} instance.
     * @param mat        The {@link Matrix4} to apply.
     */
    public void bind(RenderType renderType, MultiBufferSource getter, Matrix4 mat) {
        bind(new TransformingVertexConsumer(getter.getBuffer(renderType), mat), renderType.format());
    }

    /**
     * Resets this {@link CCRenderState} instance's pipeline and internal state.
     */
    public void reset() {
        model = null;
        pipeline.reset();
        computeLighting = !hackyReallyDontComputeLighting;
        colour = baseColour = alphaOverride = -1;
    }

    public void preRenderWorld(BlockAndLightGetter world, BlockPos pos) {
        this.reset();
        this.colour = 0xFFFFFFFF;
        this.setBrightness(world, pos);
    }

    public void setPipeline(IVertexOperation... ops) {
        pipeline.setPipeline(ops);
    }

    public void setPipeline(IVertexSource model, int start, int end, IVertexOperation... ops) {
        pipeline.reset();
        setModel(model, start, end);
        pipeline.setPipeline(ops);
    }

    public void bindModel(IVertexSource model) {
        if (this.model != model) {
            this.model = model;
            pipeline.rebuild();
        }
    }

    public void setModel(IVertexSource source) {
        setModel(source, 0, source.getVertexCount());
    }

    public void setModel(IVertexSource source, int start, int end) {
        bindModel(source);
        setVertexRange(start, end);
    }

    public void setVertexRange(int start, int end) {
        firstVertexIndex = start;
        lastVertexIndex = end;
    }

    public void render(IVertexOperation... ops) {
        setPipeline(ops);
        render();
    }

    public void render() {
        if (r == null) throw new IllegalStateException("VertexConsumer is not bound.");
        if (fmt == null) throw new IllegalStateException("VertexFormat is not bound?"); // this should be handled by the VertexConsumer assertion.
        if (model == null) throw new IllegalStateException("Model is not set.");

        Vertex5[] verts = model.getVertices();
        for (vertexIndex = firstVertexIndex; vertexIndex < lastVertexIndex; vertexIndex++) {
            model.prepareVertex(this);
            vert.set(verts[vertexIndex]);
            runPipeline();
            writeVert();
        }
    }

    public void runPipeline() {
        pipeline.operate();
    }

    public void writeVert() {
        assert r != null;
        assert fmt != null;
        assert cFmt != null;
        if (sprite != null && r instanceof ISpriteAwareVertexConsumer cons) {
            cons.sprite(sprite);
        }
        List<VertexFormatElement> elements = fmt.getElements();
        r.addVertex((float) vert.vec.x, (float) vert.vec.y, (float) vert.vec.z);
        for (VertexFormatElement fmte : elements) {
            if (fmte == VertexFormatElement.POSITION) {
                continue;
            } else if (fmte == VertexFormatElement.UV0) {
                r.setUv((float) vert.uv.u, (float) vert.uv.v);
            } else if (fmte == VertexFormatElement.UV1) {
                r.setOverlay(overlay);
            } else if (fmte == VertexFormatElement.UV2) {
                r.setLight(brightness);
            } else if (fmte == VertexFormatElement.COLOR) {
                r.setColor(colour >>> 24, colour >> 16 & 0xFF, colour >> 8 & 0xFF, alphaOverride >= 0 ? alphaOverride : colour & 0xFF);
            } else if (fmte == VertexFormatElement.NORMAL) {
                r.setNormal((float) normal.x, (float) normal.y, (float) normal.z);
            } else if (fmte == VertexFormatElement.LINE_WIDTH) {
                r.setLineWidth(lineWidth);
            } else {
                throw new UnsupportedOperationException("Generic vertex format element: " + fmte);
            }
        }
    }

    public void setBrightness(BlockAndLightGetter world, BlockPos pos) {
        brightness = LevelRenderer.getLightCoords(world, pos);
    }

    public void setBrightness(Entity entity, float frameDelta) {
        brightness = Minecraft.getInstance().getEntityRenderDispatcher().getPackedLightCoords(entity, frameDelta);
    }

    public void setFluidColour(FluidStack fluidStack) {
        setFluidColour(fluidStack, 0xFF);
    }

    public void setFluidColour(FluidStack fluidStack, int alpha) {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(fluidStack.getFluid().defaultFluidState());
        FluidTintSource tintSource = model.fluidTintSource();
        int tint = tintSource != null ? tintSource.colorAsStack(fluidStack) : 0xFFFFFF;
        this.baseColour = tint << 8 | alpha;
    }

    public void setColour(Colour colour) {
        this.colour = colour.rgba();
    }

    public ColourRGBA getColour() {
        return new ColourRGBA(colour);
    }

    public VertexConsumer getConsumer() {
        return requireNonNull(r, "VertexConsumer is not bound.");
    }

    public VertexFormat getVertexFormat() {
        return requireNonNull(fmt, "VertexFormat is not bound.");
    }
}
