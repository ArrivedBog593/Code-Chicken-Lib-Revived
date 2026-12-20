/*
 * This file is part of CodeChickenLib.
 * Copyright (c) 2018, covers1624, All rights reserved.
 *
 * CodeChickenLib is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Lesser General Public License as published by
 * the Free Software Foundation, either version 2.1 of the License, or
 * (at your option) any later version.
 *
 * CodeChickenLib is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with CodeChickenLib. If not, see <http://www.gnu.org/licenses/lgpl>.
 */

package velrondevs.codechickenlib.model;

import velrondevs.codechickenlib.math.InterpHelper;
import velrondevs.codechickenlib.math.MathHelper;
import com.mojang.blaze3d.platform.Transparency;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.client.resources.model.sprite.Material;
import net.neoforged.neoforge.client.model.quad.BakedColors;
import net.neoforged.neoforge.client.model.quad.BakedNormals;
import velrondevs.codechickenlib.vec.Cuboid6;
import velrondevs.codechickenlib.vec.Vector3;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import org.joml.Vector3f;
import org.joml.Vector3fc;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import static java.util.Objects.requireNonNull;

/**
 * A simple easy to manipulate quad format. Can be reset and then used on a different format.
 *
 * @author covers1624
 */
public class Quad implements IVertexProducer, IVertexConsumer {

    private @Nullable CachedFormat format;

    public int tintIndex = -1;
    public @Nullable Direction orientation;
    public boolean diffuseLighting = true;
    public @Nullable TextureAtlasSprite sprite;
    public int lightEmission = 0;
    public boolean ambientOcclusion = true;
    public Transparency transparency = Transparency.TRANSPARENT;
    public BakedQuad.@Nullable MaterialInfo materialInfo;

    public Vertex[] vertices = new Vertex[4];
    public boolean full;

    // Not copied.
    private int vertexIndex = 0;

    // Cache for normal computation.
    private final Vector3 v1 = new Vector3();
    private final Vector3 v2 = new Vector3();
    private final Vector3 t = new Vector3();
    private final Cuboid6 c = new Cuboid6();

    /**
     * Use this if you reset the quad each time you use it.
     */
    public Quad() {
    }

    /**
     * use this if you want to initialize the quad with a format.
     *
     * @param format The format.
     */
    public Quad(CachedFormat format) {
        this.format = format;
    }

    public final CachedFormat format() {
        return requireNonNull(format, "Quad does not have a format assigned yet.");
    }

    @Override
    public VertexFormat getVertexFormat() {
        return format().format;
    }

    @Override
    public void setQuadTint(int tint) {
        tintIndex = tint;
    }

    @Override
    public void setQuadOrientation(Direction orientation) {
        this.orientation = orientation;
    }

    @Override
    public void setApplyDiffuseLighting(boolean diffuse) {
        diffuseLighting = diffuse;
    }

    @Override
    public void setTexture(TextureAtlasSprite texture) {
        sprite = texture;
    }

    @Override
    public void put(int element, float... data) {
        if (full) {
            throw new RuntimeException("Unable to add data when full.");
        }
        Vertex v = vertices[vertexIndex];
        if (v == null) {
            v = new Vertex(format());
            vertices[vertexIndex] = v;
        }
        System.arraycopy(data, 0, v.raw[element], 0, data.length);
        if (element == (format().elementCount - 1)) {
            vertexIndex++;
            if (vertexIndex == 4) {
                vertexIndex = 0;
                full = true;
                if (orientation == null) {
                    calculateOrientation(false);
                }
            }
        }
    }

    @Override
    public void put(Quad quad) {
        copyFrom(quad);
    }

    @Override
    public void pipe(IVertexConsumer consumer) {
        if (consumer instanceof IVertexConsumer) {
            consumer.put(this);
        } else {
            consumer.setQuadTint(tintIndex);
            consumer.setQuadOrientation(orientation);
            consumer.setApplyDiffuseLighting(diffuseLighting);
            consumer.setTexture(sprite);
            for (Vertex v : vertices) {
                for (int e = 0; e < format.elementCount; e++) {
                    consumer.put(e, v.raw[e]);
                }
            }
        }
    }

    /**
     * Used to reset the interpolation values inside the provided helper.
     *
     * @param helper The helper.
     * @param s      The axis. side >> 1;
     * @return The same helper.
     */
    public InterpHelper resetInterp(InterpHelper helper, int s) {
        helper.reset(
                vertices[0].dx(s), vertices[0].dy(s),
                vertices[1].dx(s), vertices[1].dy(s),
                vertices[2].dx(s), vertices[2].dy(s),
                vertices[3].dx(s), vertices[3].dy(s)
        );
        return helper;
    }

    /**
     * Clamps the Quad inside the box.
     *
     * @param bb The box.
     */
    public void clamp(AABB bb) {
        clamp(c.set(bb));
    }

    /**
     * Clamps the Quad inside the box.
     *
     * @param cuboid The box.
     */
    public void clamp(Cuboid6 cuboid) {
        for (Vertex vertex : vertices) {
            float[] vec = vertex.vec();
            vec[0] = (float) MathHelper.clip(vec[0], cuboid.min.x, cuboid.max.x);
            vec[1] = (float) MathHelper.clip(vec[1], cuboid.min.y, cuboid.max.y);
            vec[2] = (float) MathHelper.clip(vec[2], cuboid.min.z, cuboid.max.z);
        }
        calculateOrientation(true);
    }

    /**
     * Re-calculates the Orientation of this quad,
     * optionally the normal vector.
     *
     * @param setNormal If the normal vector should be updated.
     */
    public void calculateOrientation(boolean setNormal) {
        v1.set(vertices[3].vec()).subtract(t.set(vertices[1].vec()));
        v2.set(vertices[2].vec()).subtract(t.set(vertices[0].vec()));

        Vector3 normal = v2.crossProduct(v1).normalize();

        if (format().hasNormal && setNormal) {
            for (Vertex vertex : vertices) {
                vertex.normal()[0] = (float) normal.x;
                vertex.normal()[1] = (float) normal.y;
                vertex.normal()[2] = (float) normal.z;
                vertex.normal()[3] = 0;
            }
        }
        orientation = Direction.getApproximateNearest(normal.x, normal.y, normal.z);
    }

    /**
     * Used to create a new quad complete copy of this one.
     *
     * @return The new quad.
     */
    public Quad copy() {
        if (!full) {
            throw new RuntimeException("Only copying full quads is supported.");
        }
        Quad quad = new Quad(format());
        quad.tintIndex = tintIndex;
        quad.orientation = orientation;
        quad.diffuseLighting = diffuseLighting;
        quad.sprite = sprite;
        quad.lightEmission = lightEmission;
        quad.ambientOcclusion = ambientOcclusion;
        quad.transparency = transparency;
        quad.materialInfo = materialInfo;
        quad.full = true;
        for (int i = 0; i < 4; i++) {
            quad.vertices[i] = vertices[i].copy();
        }
        return quad;
    }

    /**
     * Copies the data inside the given quad to this one. This ignores VertexFormat, please make sure your quads are in
     * the same format.
     *
     * @param quad The Quad to copy from.
     * @return This quad.
     */
    public Quad copyFrom(Quad quad) {
        tintIndex = quad.tintIndex;
        orientation = quad.orientation;
        diffuseLighting = quad.diffuseLighting;
        sprite = quad.sprite;
        lightEmission = quad.lightEmission;
        ambientOcclusion = quad.ambientOcclusion;
        transparency = quad.transparency;
        materialInfo = quad.materialInfo;
        full = quad.full;
        for (int v = 0; v < 4; v++) {
            for (int e = 0; e < format().elementCount; e++) {
                System.arraycopy(quad.vertices[v].raw[e], 0, vertices[v].raw[e], 0, 4);
            }
        }
        return this;
    }

    /**
     * Reset the quad to the new format.
     *
     * @param format The new format.
     */
    public void reset(CachedFormat format) {
        this.format = format;
        tintIndex = -1;
        orientation = null;
        diffuseLighting = true;
        sprite = null;
        lightEmission = 0;
        ambientOcclusion = true;
        transparency = Transparency.TRANSPARENT;
        materialInfo = null;
        for (int i = 0; i < vertices.length; i++) {
            Vertex v = vertices[i];
            if (v == null) {
                vertices[i] = v = new Vertex(format);
            }
            v.reset(format);
        }
        vertexIndex = 0;
        full = false;
    }

    /**
     * Rewind this Quad without completely resetting it.
     */
    public void rewind() {
        vertexIndex = 0;
        full = false;
    }

    /**
     * Bakes this Quad to a BakedQuad.
     *
     * @return The BakedQuad.
     */
    public BakedQuad bake() {
        CachedFormat fmt = format();
        if (!fmt.hasPosition) {
            throw new IllegalStateException("Unable to bake a quad without a position element. " + fmt.format);
        }
        requireNonNull(orientation, "Quad requires an orientation.");
        requireNonNull(sprite, "Quad requires a sprite.");

        Vector3f[] pos = new Vector3f[4];
        long[] uvs = new long[4];
        int[] colours = new int[4];
        int[] normals = new int[4];
        for (int v = 0; v < 4; v++) {
            Vertex vertex = vertices[v];
            float[] vec = vertex.vec();
            pos[v] = new Vector3f(vec[0], vec[1], vec[2]);
            if (fmt.hasUV) {
                float[] uv = vertex.uv();
                uvs[v] = UVPair.pack(uv[0], uv[1]);
            } else {
                uvs[v] = UVPair.pack(sprite.getU0(), sprite.getV0());
            }
            if (fmt.hasColor) {
                float[] c = vertex.color();
                colours[v] = packColour(c[0], c[1], c[2], c[3]);
            } else {
                colours[v] = 0xFFFFFFFF;
            }
            if (fmt.hasNormal) {
                float[] n = vertex.normal();
                normals[v] = BakedNormals.pack(n[0], n[1], n[2]);
            } else {
                normals[v] = 0;
            }
        }

        BakedQuad.MaterialInfo info = makeMaterialInfo();
        return makeQuad(pos, uvs, info, BakedNormals.of(normals[0], normals[1], normals[2], normals[3]), BakedColors.of(colours[0], colours[1], colours[2], colours[3]));
    }

    // Broken out as a stub for mixins to target easier.
    private BakedQuad makeQuad(Vector3f[] pos, long[] uvs, BakedQuad.MaterialInfo info, BakedNormals normals, BakedColors colours) {
        requireNonNull(orientation, "Quad requires an orientation.");
        return new BakedQuad(pos[0], pos[1], pos[2], pos[3], uvs[0], uvs[1], uvs[2], uvs[3], orientation, info, normals, colours);
    }

    private BakedQuad.MaterialInfo makeMaterialInfo() {
        requireNonNull(sprite, "Quad requires a sprite.");
        BakedQuad.MaterialInfo base = materialInfo;
        if (base != null && base.sprite() == sprite) {
            return new BakedQuad.MaterialInfo(sprite, base.layer(), base.itemRenderType(), tintIndex, diffuseLighting, lightEmission, ambientOcclusion);
        }
        return BakedQuad.MaterialInfo.of(new Material.Baked(sprite, false), transparency, tintIndex, diffuseLighting, lightEmission, ambientOcclusion);
    }

    private static int packColour(float r, float g, float b, float a) {
        int ri = Math.min(255, Math.max(0, Math.round(r * 255F)));
        int gi = Math.min(255, Math.max(0, Math.round(g * 255F)));
        int bi = Math.min(255, Math.max(0, Math.round(b * 255F)));
        int ai = Math.min(255, Math.max(0, Math.round(a * 255F)));
        return (ai << 24) | (ri << 16) | (gi << 8) | bi;
    }

    public Quad fromBakedQuad(BakedQuad quad) {
        reset(format != null ? format : CachedFormat.BLOCK);
        CachedFormat fmt = format();
        BakedQuad.MaterialInfo info = quad.materialInfo();
        tintIndex = info.tintIndex();
        orientation = quad.direction();
        diffuseLighting = info.shade();
        sprite = info.sprite();
        lightEmission = info.lightEmission();
        ambientOcclusion = info.ambientOcclusion();
        materialInfo = info;
        for (int v = 0; v < 4; v++) {
            Vertex vertex = vertices[v];
            for (float[] raw : vertex.raw) {
                java.util.Arrays.fill(raw, 0F);
            }
            if (fmt.hasPosition) {
                Vector3fc p = quad.position(v);
                float[] vec = vertex.vec();
                vec[0] = p.x();
                vec[1] = p.y();
                vec[2] = p.z();
                vec[3] = 1;
            }
            if (fmt.hasUV) {
                long packed = quad.packedUV(v);
                float[] uv = vertex.uv();
                uv[0] = UVPair.unpackU(packed);
                uv[1] = UVPair.unpackV(packed);
            }
            if (fmt.hasColor) {
                int argb = quad.bakedColors().color(v);
                float[] c = vertex.color();
                c[0] = ((argb >> 16) & 0xFF) / 255F;
                c[1] = ((argb >> 8) & 0xFF) / 255F;
                c[2] = (argb & 0xFF) / 255F;
                c[3] = ((argb >> 24) & 0xFF) / 255F;
            }
            if (fmt.hasNormal) {
                int packedNormal = quad.bakedNormals().normal(v);
                float[] n = vertex.normal();
                if (BakedNormals.isUnspecified(packedNormal)) {
                    Vec3i step = quad.direction().getUnitVec3i();
                    n[0] = step.getX();
                    n[1] = step.getY();
                    n[2] = step.getZ();
                } else {
                    n[0] = BakedNormals.unpackX(packedNormal);
                    n[1] = BakedNormals.unpackY(packedNormal);
                    n[2] = BakedNormals.unpackZ(packedNormal);
                }
                n[3] = 0;
            }
        }
        full = true;
        vertexIndex = 0;
        return this;
    }

    public static Quad of(BakedQuad quad) {
        return new Quad(CachedFormat.BLOCK).fromBakedQuad(quad);
    }

    public static void pipeBakedQuad(IVertexConsumer consumer, BakedQuad quad) {
        BakedQuad.MaterialInfo info = quad.materialInfo();
        consumer.setTexture(info.sprite());
        consumer.setQuadOrientation(quad.direction());
        if (info.isTinted()) {
            consumer.setQuadTint(info.tintIndex());
        }
        consumer.setApplyDiffuseLighting(info.shade());
        CachedFormat fmt = CachedFormat.lookup(consumer.getVertexFormat());
        Quad unpacked = new Quad(fmt).fromBakedQuad(quad);
        for (int v = 0; v < 4; v++) {
            for (int e = 0; e < fmt.elementCount; e++) {
                consumer.put(e, unpacked.vertices[v].raw[e]);
            }
        }
    }

    /**
     * A simple vertex format.
     */
    public static class Vertex {

        public CachedFormat format;

        /**
         * The raw data.
         */
        public float[][] raw;

        // References to the arrays inside raw.
        private float @Nullable [] vec;
        private float @Nullable [] normal;
        private float @Nullable [] color;
        private float @Nullable [] uv;
        private float @Nullable [] overlay;
        private float @Nullable [] lightmap;

        /**
         * Create a new Vertex.
         *
         * @param format The format for the vertex.
         */
        public Vertex(CachedFormat format) {
            this.format = format;
            raw = new float[format.elementCount][4];
            preProcess();
        }

        /**
         * Creates a new Vertex using the data inside the other. A copy!
         *
         * @param other The other.
         */
        public Vertex(Vertex other) {
            format = other.format;
            raw = other.raw.clone();
            for (int v = 0; v < format.elementCount; v++) {
                raw[v] = other.raw[v].clone();
            }
            preProcess();
        }

        /**
         * Pulls references to the individual element's arrays inside raw. Modifying the individual element arrays will
         * update raw.
         */
        public void preProcess() {
            if (format.hasPosition) {
                vec = raw[format.positionIndex];
            }
            if (format.hasNormal) {
                normal = raw[format.normalIndex];
            }
            if (format.hasColor) {
                color = raw[format.colorIndex];
            }
            if (format.hasUV) {
                uv = raw[format.uvIndex];
            }
            if (format.hasOverlay) {
                overlay = raw[format.overlayIndex];
            }
            if (format.hasLightMap) {
                lightmap = raw[format.lightMapIndex];
            }
        }

        // @formatter:off
        public final float[] vec() { return requireNonNull(vec, "Vertex does not have the position element.");}
        public final float[] normal() { return requireNonNull(normal, "Vertex does not have the normal element.");}
        public final float[] color() { return requireNonNull(color, "Vertex does not have the colour element.");}
        public final float[] uv() { return requireNonNull(uv, "Vertex does not have the uv element.");}
        public final float[] overlay() { return requireNonNull(overlay, "Vertex does not have the overlay element.");}
        public final float[] lightmap() { return requireNonNull(lightmap, "Vertex does not have the lightmap element.");}
        // @formatter:on

        /**
         * Gets the 2d X coord for the given axis.
         *
         * @param s The axis. side >> 1
         * @return The x coord.
         */
        public float dx(int s) {
            if (s <= 1) {
                return vec()[0];
            } else {
                return vec()[2];
            }
        }

        /**
         * Gets the 2d Y coord for the given axis.
         *
         * @param s The axis. side >> 1
         * @return The y coord.
         */
        public float dy(int s) {
            if (s > 0) {
                return vec()[1];
            } else {
                return vec()[2];
            }
        }

        /**
         * Interpolates the new color values for this Vertex using the others as a reference.
         *
         * @param interpHelper The InterpHelper to use.
         * @param others       The other Vertices to use as a template.
         * @return The same Vertex.
         */
        public Vertex interpColorFrom(InterpHelper interpHelper, Vertex[] others) {
            for (int e = 0; e < 4; e++) {
                float p1 = others[0].color()[e];
                float p2 = others[1].color()[e];
                float p3 = others[2].color()[e];
                float p4 = others[3].color()[e];
                // Only interpolate if colors are different.
                if (p1 != p2 || p2 != p3 || p3 != p4) {
                    color()[e] = interpHelper.interpolate(p1, p2, p3, p4);
                }
            }
            return this;
        }

        /**
         * Interpolates the new UV values for this Vertex using the others as a reference.
         *
         * @param interpHelper The InterpHelper to use.
         * @param others       The other Vertices to use as a template.
         * @return The same Vertex.
         */
        public Vertex interpUVFrom(InterpHelper interpHelper, Vertex[] others) {
            for (int e = 0; e < 2; e++) {
                float p1 = others[0].uv()[e];
                float p2 = others[1].uv()[e];
                float p3 = others[2].uv()[e];
                float p4 = others[3].uv()[e];
                if (p1 != p2 || p2 != p3 || p3 != p4) {
                    uv()[e] = interpHelper.interpolate(p1, p2, p3, p4);
                }
            }
            return this;
        }

        /**
         * Interpolates the new LightMap values for this Vertex using the others as a reference.
         *
         * @param interpHelper The InterpHelper to use.
         * @param others       The other Vertices to use as a template.
         * @return The same Vertex.
         */
        public Vertex interpLightMapFrom(InterpHelper interpHelper, Vertex[] others) {
            for (int e = 0; e < 2; e++) {
                float p1 = others[0].lightmap()[e];
                float p2 = others[1].lightmap()[e];
                float p3 = others[2].lightmap()[e];
                float p4 = others[3].lightmap()[e];
                if (p1 != p2 || p2 != p3 || p3 != p4) {
                    lightmap()[e] = interpHelper.interpolate(p1, p2, p3, p4);
                }
            }
            return this;
        }

        /**
         * Copies this Vertex to a new one.
         *
         * @return The new Vertex.
         */
        public Vertex copy() {
            return new Vertex(this);
        }

        /**
         * Resets the Vertex to a new format. Expands the raw array if needed.
         *
         * @param format The format to reset to.
         */
        public void reset(CachedFormat format) {
            // If the format is different and our raw array is smaller, then expand it.
            if (!this.format.equals(format) && format.elementCount > raw.length) {
                raw = new float[format.elementCount][4];
            }
            this.format = format;

            vec = null;
            normal = null;
            color = null;
            uv = null;
            lightmap = null;

            preProcess();
        }
    }
}
