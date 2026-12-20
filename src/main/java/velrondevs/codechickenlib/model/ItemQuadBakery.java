package velrondevs.codechickenlib.model;

import com.mojang.math.Quadrant;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.block.dispatch.ModelState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.cuboid.CuboidFace;
import net.minecraft.client.resources.model.cuboid.FaceBakery;
import net.minecraft.client.resources.model.cuboid.ItemModelGenerator;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import org.joml.Vector3f;
import org.joml.Vector3fc;

import java.util.List;

public class ItemQuadBakery {

    public static final ModelState IDENTITY = BlockModelRotation.IDENTITY;

    private static final ModelBaker.Interner INTERNER = new ModelBaker.Interner() {
        @Override
        public Vector3fc vector(Vector3fc vector) {
            return vector;
        }

        @Override
        public BakedQuad.MaterialInfo materialInfo(BakedQuad.MaterialInfo material) {
            return material;
        }
    };

    private static final CuboidFace.UVs SOUTH_FACE_UVS = new CuboidFace.UVs(0.0F, 0.0F, 16.0F, 16.0F);
    private static final CuboidFace.UVs NORTH_FACE_UVS = new CuboidFace.UVs(16.0F, 0.0F, 0.0F, 16.0F);

    public static List<BakedQuad> bakeItem(TextureAtlasSprite... sprites) {
        return bakeItem(IDENTITY, sprites);
    }

    public static List<BakedQuad> bakeItem(ModelState state, TextureAtlasSprite... sprites) {
        QuadCollection.Builder builder = new QuadCollection.Builder();
        for (int i = 0; i < sprites.length; i++) {
            TextureAtlasSprite sprite = sprites[i];
            BakedQuad.MaterialInfo info = INTERNER.materialInfo(BakedQuad.MaterialInfo.of(new Material.Baked(sprite, false), sprite.transparency(), i, true, 0, true));

            Vector3f from = new Vector3f(0.0F, 0.0F, 7.5F);
            Vector3f to = new Vector3f(16.0F, 16.0F, 8.5F);
            builder.addUnculledFace(FaceBakery.bakeQuad(INTERNER, from, to, SOUTH_FACE_UVS, Quadrant.R0, info, Direction.SOUTH, state, null, ExtraFaceData.DEFAULT));
            builder.addUnculledFace(FaceBakery.bakeQuad(INTERNER, from, to, NORTH_FACE_UVS, Quadrant.R0, info, Direction.NORTH, state, null, ExtraFaceData.DEFAULT));
            ItemModelGenerator.bakeSideFaces(builder, INTERNER, state, info, ExtraFaceData.DEFAULT);
        }
        return builder.build().getAll();
    }

}
