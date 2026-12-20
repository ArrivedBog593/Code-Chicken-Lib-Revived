package velrondevs.codechickenlib.model.bakedmodels;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.Direction;
import velrondevs.codechickenlib.model.bakedmodels.ModelProperties.PerspectiveProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Deprecated // These may go away unless there is sufficient need for generic implementations like these.
public class PerspectiveAwareLayeredModel extends PerspectiveAwareBakedModel {

    public PerspectiveAwareLayeredModel(Map<ChunkSectionLayer, Map<Direction, List<BakedQuad>>> faceQuads, PerspectiveProperties properties) {
        this(faceQuads, ImmutableMap.of(), properties);
    }

    public PerspectiveAwareLayeredModel(Map<ChunkSectionLayer, Map<Direction, List<BakedQuad>>> faceQuads, Map<ChunkSectionLayer, List<BakedQuad>> unculledQuads, PerspectiveProperties properties) {
        super(flattenFaces(faceQuads), flattenUnculled(unculledQuads), properties);
    }

    private static Map<Direction, List<BakedQuad>> flattenFaces(Map<ChunkSectionLayer, Map<Direction, List<BakedQuad>>> faceQuads) {
        Map<Direction, List<BakedQuad>> merged = new java.util.EnumMap<>(Direction.class);
        for (Map<Direction, List<BakedQuad>> perLayer : faceQuads.values()) {
            for (Map.Entry<Direction, List<BakedQuad>> entry : perLayer.entrySet()) {
                merged.computeIfAbsent(entry.getKey(), e -> new ArrayList<>()).addAll(entry.getValue());
            }
        }
        return merged;
    }

    private static List<BakedQuad> flattenUnculled(Map<ChunkSectionLayer, List<BakedQuad>> unculledQuads) {
        ImmutableList.Builder<BakedQuad> builder = ImmutableList.builder();
        unculledQuads.values().forEach(builder::addAll);
        return builder.build();
    }
}
