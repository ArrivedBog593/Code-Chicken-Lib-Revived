package velrondevs.codechickenlib.model;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.neoforged.neoforge.client.model.block.CustomUnbakedBlockStateModel;
import org.joml.Matrix4fc;

import velrondevs.codechickenlib.render.item.IItemRenderer;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public class ClassModelLoader {

    private static final Codec<String> CLASS_CODEC = Codec.STRING;

    public record Item(String className) implements ItemModel.Unbaked {

        public static final MapCodec<Item> MAP_CODEC = CLASS_CODEC.fieldOf("class").xmap(Item::new, Item::className);

        @Override
        public MapCodec<Item> type() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
            Object instance = instantiate(className, Object.class);
            if (instance instanceof ItemModel model) return model;
            if (instance instanceof IItemRenderer renderer) return new ItemRendererModel(renderer);
            throw new IllegalStateException("Class " + className + " is neither an ItemModel nor an IItemRenderer");
        }
    }

    public record Block(String className) implements CustomUnbakedBlockStateModel {

        public static final MapCodec<Block> MAP_CODEC = CLASS_CODEC.fieldOf("class").xmap(Block::new, Block::className);

        @Override
        public MapCodec<Block> codec() {
            return MAP_CODEC;
        }

        @Override
        public void resolveDependencies(ResolvableModel.Resolver resolver) {
        }

        @Override
        public BlockStateModel bake(ModelBaker baker) {
            return instantiate(className, BlockStateModel.class);
        }
    }

    private static <T> T instantiate(String className, Class<T> expected) {
        try {
            Class<?> clazz = Class.forName(className);
            Constructor<?> ctor = clazz.getConstructor();
            Object instance = ctor.newInstance();
            if (!expected.isInstance(instance)) {
                throw new IllegalStateException("Class " + className + " is not a " + expected.getName());
            }
            return expected.cast(instance);
        } catch (ClassNotFoundException | NoSuchMethodException ex) {
            throw new RuntimeException("Failed to find class or public no-args constructor for model: " + className, ex);
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException ex) {
            throw new RuntimeException("Failed to construct class.", ex);
        }
    }
}
