package velrondevs.codechickenlib.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.mojang.datafixers.util.Either;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.model.CompositeUnbakedGeometry;
import net.neoforged.neoforge.client.model.CompositeUnbakedModel;
import net.neoforged.neoforge.client.model.StandardModelParameters;
import net.neoforged.neoforge.client.model.UnbakedModelLoader;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CompositeItemModel implements UnbakedModelLoader<CompositeUnbakedModel> {

    @Override
    public CompositeUnbakedModel read(JsonObject jsonObject, JsonDeserializationContext ctx) throws JsonParseException {
        JsonObject childrenObj = jsonObject.getAsJsonObject("children");
        if (childrenObj == null) throw new JsonParseException("Composite model requires children.");

        Map<String, Either<Identifier, UnbakedModel>> children = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> entry : childrenObj.entrySet()) {
            Either<Identifier, UnbakedModel> child = switch (entry.getValue()) {
                case JsonPrimitive reference -> Either.left(Identifier.parse(reference.getAsString()));
                case JsonObject inline -> Either.right(ctx.deserialize(inline, UnbakedModel.class));
                default -> throw new JsonParseException("Invalid child " + entry.getKey() + ", expected a model reference or an inline model.");
            };
            children.put(entry.getKey(), child);
        }

        List<String> itemPasses;
        JsonArray itemPassesArr = jsonObject.getAsJsonArray("item_render_order");
        if (itemPassesArr != null) {
            ImmutableList.Builder<String> builder = ImmutableList.builder();
            for (JsonElement element : itemPassesArr) {
                String name = element.getAsString();
                if (!children.containsKey(name)) {
                    throw new JsonParseException("Invalid child in item_render_order." + name + " does not exist.");
                }
                builder.add(name);
            }
            itemPasses = builder.build();
        } else {
            itemPasses = ImmutableList.copyOf(children.keySet());
        }

        ImmutableMap.Builder<String, Either<Identifier, UnbakedModel>> ordered = ImmutableMap.builder();
        for (String pass : itemPasses) {
            ordered.put(pass, children.get(pass));
        }

        StandardModelParameters parameters = StandardModelParameters.parse(jsonObject, ctx);
        return new CompositeUnbakedModel(parameters, new CompositeUnbakedGeometry(ordered.build()));
    }
}
