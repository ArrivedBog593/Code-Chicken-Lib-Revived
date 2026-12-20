package velrondevs.codechickenlib.model.bakedmodels;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.model.data.ModelData;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;
import velrondevs.codechickenlib.model.PerspectiveModel;
import velrondevs.codechickenlib.model.PerspectiveModelState;
import velrondevs.codechickenlib.render.particle.IModelParticleProvider;
import velrondevs.codechickenlib.vec.Vector3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Deprecated // These may go away unless there is sufficient need for generic implementations like these.
public abstract class AbstractBakedPropertiesModel implements PerspectiveModel, IModelParticleProvider, BlockStateModel, BlockStateModelPart, ItemModel {

    protected final ModelProperties properties;

    private int materialFlags = -1;

    public AbstractBakedPropertiesModel(ModelProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean useAmbientOcclusion() {
        return properties.isAmbientOcclusion();
    }

    public boolean isGui3d() {
        return properties.isGui3d();
    }

    public boolean usesBlockLight() {
        return properties.usesBlockLight();
    }

    @Override
    public void collectParts(RandomSource random, List<BlockStateModelPart> output) {
        output.add(this);
    }

    @Override
    public Material.Baked particleMaterial() {
        return new Material.Baked(properties.getParticleTexture(), false);
    }

    @Override
    @BakedQuad.MaterialFlags
    public int materialFlags() {
        if (materialFlags == -1) {
            int flags = 0;
            for (BakedQuad quad : getAllQuads()) {
                flags |= quad.materialInfo().flags();
            }
            materialFlags = flags;
        }
        return materialFlags;
    }

    protected List<BakedQuad> getAllQuads() {
        List<BakedQuad> quads = new ArrayList<>(getQuads(null));
        for (Direction face : Direction.values()) {
            quads.addAll(getQuads(face));
        }
        return quads;
    }

    protected List<BakedQuad> getAllQuads(BlockState state, ModelData modelData) {
        return getAllQuads();
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        output.appendModelIdentityElement(this);
        ItemStackRenderState.LayerRenderState layer = output.newLayer();
        if (item.hasFoil()) {
            layer.setFoilType(ItemStackRenderState.FoilType.STANDARD);
            output.setAnimated();
        }
        layer.setUsesBlockLight(properties.usesBlockLight());
        layer.setParticleMaterial(particleMaterial());
        layer.setLocalTransform(getLayerTransformMatrix(displayContext));
        List<BakedQuad> quads = getAllQuads();
        layer.prepareQuadList().addAll(quads);
        Vector3fc[] extents = CuboidItemModelWrapper.computeExtents(quads);
        layer.setExtents(() -> extents);
        if ((materialFlags() & BakedQuad.FLAG_ANIMATED) != 0) {
            output.setAnimated();
        }
    }

    @Override
    public Set<TextureAtlasSprite> getHitEffects(BlockHitResult traceResult, BlockState state, BlockAndTintGetter world, BlockPos pos, ModelData modelData) {
        Vector3 vec = new Vector3(traceResult.getLocation()).subtract(traceResult.getBlockPos());
        return getAllQuads(state, modelData).stream()
                .filter(quad -> quad.direction() == traceResult.getDirection())
                .filter(quad -> checkDepth(quad, vec, traceResult.getDirection()))
                .map(quad -> quad.materialInfo().sprite())
                .collect(Collectors.toSet());
    }

    protected boolean checkDepth(BakedQuad quad, Vector3 hit, Direction hitFace) {
        Vector3 posVec = new Vector3();
        for (int v = 0; v < 4; v++) {
            Vector3fc pos = quad.position(v);
            posVec.add(pos.x(), pos.y(), pos.z());
        }
        posVec.divide(4);

        double diff = switch (hitFace.getAxis()) {
            case X -> Math.abs(hit.x - posVec.x);
            case Y -> Math.abs(hit.y - posVec.y);
            case Z -> Math.abs(hit.z - posVec.z);
        };
        return !(diff > 0.01);
    }

    @Override
    public Set<TextureAtlasSprite> getDestroyEffects(BlockState state, BlockAndTintGetter world, BlockPos pos, ModelData data) {
        return getAllQuads(state, data).stream().map(quad -> quad.materialInfo().sprite()).collect(Collectors.toSet());
    }

    @Nullable
    @Override
    public PerspectiveModelState getModelState() {
        return properties instanceof ModelProperties.PerspectiveProperties props ? props.getTransforms() : null;
    }
}
