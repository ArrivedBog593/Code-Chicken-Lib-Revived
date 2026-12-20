package velrondevs.codechickenlib.render.buffer;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.jetbrains.annotations.Nullable;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.LinkedList;
import java.util.List;
import java.util.function.BiConsumer;

public class VBORenderType implements AutoCloseable {

    private final RenderType parent;
    private final BiConsumer<VertexFormat, BufferBuilder> factory;
    private final ByteBufferBuilder builder;
    private boolean dirty = true;

    private @Nullable ByteBuffer cache;
    private int vertexCount;

    /**
     * Create a new VBORenderType, delegates render state setup
     * to the provided parent, also uses the parents VertexFormat.
     *
     * @param parent  The parent, for state setup and buffer VertexFormat.
     * @param factory The Factory used to fill the BufferBuilder with data.
     */
    public VBORenderType(RenderType parent, BiConsumer<VertexFormat, BufferBuilder> factory) {
        this.parent = parent;
        this.factory = factory;
        this.builder = new ByteBufferBuilder(parent.bufferSize());
    }

    public RenderType parent() {
        return parent;
    }

    public RenderType renderType() {
        return parent;
    }

    public VertexFormat format() {
        return parent.format();
    }

    public VertexFormat.Mode mode() {
        return parent.mode();
    }

    /**
     * Marks this {@link VBORenderType} as needing to be re-built.
     */
    public void setDirty() {
        dirty = true;
    }

    public WithCallbacks withCallback(Runnable action) {
        return new WithCallbacks().withAction(action);
    }

    /**
     * Called to draw a VBORenderType.
     *
     * @param buffers The buffers instance.
     */
    public void draw(MultiBufferSource buffers) {
        rebuild();
        ByteBuffer data = cache;
        if (data == null || vertexCount == 0) return;

        VertexConsumer consumer = buffers.getBuffer(parent);
        VertexFormat format = parent.format();
        int stride = format.getVertexSize();
        int posOff = format.getOffset(VertexFormatElement.POSITION);
        int colOff = format.getOffset(VertexFormatElement.COLOR);
        int uv0Off = format.getOffset(VertexFormatElement.UV0);
        int uv1Off = format.getOffset(VertexFormatElement.UV1);
        int uv2Off = format.getOffset(VertexFormatElement.UV2);
        int nrmOff = format.getOffset(VertexFormatElement.NORMAL);
        int lwOff = format.getOffset(VertexFormatElement.LINE_WIDTH);
        for (int i = 0; i < vertexCount; i++) {
            int base = i * stride;
            consumer.addVertex(data.getFloat(base + posOff), data.getFloat(base + posOff + 4), data.getFloat(base + posOff + 8));
            for (VertexFormatElement element : format.getElements()) {
                if (element == VertexFormatElement.COLOR) {
                    consumer.setColor(data.get(base + colOff) & 0xFF, data.get(base + colOff + 1) & 0xFF, data.get(base + colOff + 2) & 0xFF, data.get(base + colOff + 3) & 0xFF);
                } else if (element == VertexFormatElement.UV0) {
                    consumer.setUv(data.getFloat(base + uv0Off), data.getFloat(base + uv0Off + 4));
                } else if (element == VertexFormatElement.UV1) {
                    consumer.setUv1(data.getShort(base + uv1Off), data.getShort(base + uv1Off + 2));
                } else if (element == VertexFormatElement.UV2) {
                    consumer.setUv2(data.getShort(base + uv2Off), data.getShort(base + uv2Off + 2));
                } else if (element == VertexFormatElement.NORMAL) {
                    consumer.setNormal(data.get(base + nrmOff) / 127F, data.get(base + nrmOff + 1) / 127F, data.get(base + nrmOff + 2) / 127F);
                } else if (element == VertexFormatElement.LINE_WIDTH) {
                    consumer.setLineWidth(data.getFloat(base + lwOff));
                }
            }
        }
    }

    private void rebuild() {
        if (!dirty) return;
        builder.discard();
        BufferBuilder buffer = new BufferBuilder(builder, parent.mode(), parent.format());
        factory.accept(parent.format(), buffer);
        try (MeshData mesh = buffer.build()) {
            if (mesh == null) {
                cache = null;
                vertexCount = 0;
            } else {
                ByteBuffer src = mesh.vertexBuffer();
                ByteBuffer copy = ByteBuffer.allocate(src.remaining()).order(ByteOrder.nativeOrder());
                copy.put(src.duplicate());
                copy.flip();
                cache = copy;
                vertexCount = mesh.drawState().vertexCount();
            }
        }
        builder.clear();
        dirty = false;
    }

    @Override
    public void close() {
        builder.close();
        cache = null;
        vertexCount = 0;
    }

    public class WithCallbacks {

        private final List<Runnable> actions = new LinkedList<>();

        public WithCallbacks withAction(Runnable action) {
            actions.add(action);
            return this;
        }

        public void draw(MultiBufferSource buffers) {
            for (Runnable action : actions) {
                action.run();
            }
            VBORenderType.this.draw(buffers);
        }
    }
}
