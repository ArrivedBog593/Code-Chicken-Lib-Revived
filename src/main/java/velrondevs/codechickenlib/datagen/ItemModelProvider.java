package velrondevs.codechickenlib.datagen;

import com.google.gson.JsonObject;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ItemModelUtils;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;
import velrondevs.codechickenlib.model.ClassModelLoader;

import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static java.util.Objects.requireNonNull;

/**
 * Created by covers1624 on 15/10/20.
 */
public abstract class ItemModelProvider extends ModelProvider {

    private static final Logger LOGGER = LogManager.getLogger();

    protected static final ModelFile.UncheckedModelFile GENERATED = new ModelFile.UncheckedModelFile("item/generated");
    protected static final ModelFile.UncheckedModelFile HANDHELD = new ModelFile.UncheckedModelFile("item/handheld");

    private final Map<Identifier, SimpleItemModelBuilder> builders = new LinkedHashMap<>();
    private final Map<Item, SimpleItemModelBuilder> itemBuilders = new LinkedHashMap<>();

    public ItemModelProvider(PackOutput output, String modid) {
        super(output, modid);
    }

    protected abstract void registerModels();

    @Override
    protected final void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {
        builders.clear();
        itemBuilders.clear();
        registerModels();

        Set<Identifier> writtenModels = new HashSet<>();
        for (SimpleItemModelBuilder builder : itemBuilders.values()) {
            builder.writeModel(itemModels.modelOutput, writtenModels);
            itemModels.itemModelOutput.accept(builder.item, builder.resolveDeferred(), ClientItem.Properties.DEFAULT);
        }
        for (SimpleItemModelBuilder builder : builders.values()) {
            builder.writeModel(itemModels.modelOutput, writtenModels);
        }
    }

    @Override
    protected Stream<? extends Holder<Block>> getKnownBlocks() {
        return Stream.empty();
    }

    @Override
    protected Stream<? extends Holder<Item>> getKnownItems() {
        return Stream.empty();
    }

    @Override
    public String getName() {
        return modId + " Item models.";
    }

    //region Location helpers
    protected Identifier modLoc(String path) {
        return Identifier.fromNamespaceAndPath(modId, path);
    }

    protected String name(ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
    }

    protected Identifier itemTexture(ItemLike item) {
        return itemTexture(item, "");
    }

    protected Identifier itemTexture(Supplier<? extends Item> item) {
        return itemTexture(item, "");
    }

    protected Identifier itemTexture(ItemLike item, String folder) {
        String f = "";
        if (!StringUtils.isEmpty(folder)) {
            f = StringUtils.appendIfMissing(folder, "/");
        }
        return modLoc("item/" + f + name(item));
    }

    protected Identifier itemTexture(Supplier<? extends Item> item, String folder) {
        return itemTexture(item.get(), folder);
    }

    protected Identifier blockTexture(Block block) {
        return blockTexture(block, "");
    }

    protected Identifier blockTexture(Supplier<? extends Block> block) {
        return blockTexture(block, "");
    }

    protected Identifier blockTexture(Block block, String folder) {
        String f = "";
        if (!StringUtils.isEmpty(folder)) {
            f = StringUtils.appendIfMissing(folder, "/");
        }
        return modLoc("block/" + f + name(block));
    }

    protected Identifier blockTexture(Supplier<? extends Block> block, String folder) {
        return blockTexture(block.get(), folder);
    }
    //endregion

    //region Simple builder
    protected SimpleItemModelBuilder getSimple(ItemLike item) {
        return itemBuilders.computeIfAbsent(item.asItem(), i -> new SimpleItemModelBuilder(this, i, name(i)));
    }

    protected SimpleItemModelBuilder getSimple(Supplier<? extends Item> item) {
        return getSimple(item.get());
    }

    protected SimpleItemModelBuilder generated(ItemLike item) {
        return getSimple(item)
                .parent(GENERATED);
    }

    protected SimpleItemModelBuilder generated(Supplier<? extends Item> item) {
        return generated(item.get());
    }

    protected SimpleItemModelBuilder handheld(ItemLike item) {
        return getSimple(item)
                .parent(HANDHELD);
    }

    protected SimpleItemModelBuilder handheld(Supplier<? extends Item> item) {
        return handheld(item.get());
    }

    protected void simpleItemBlock(Block block) {
        getSimple(block)
                .parent(new ModelFile.UncheckedModelFile(modLoc("block/" + name(block))))
                .noTexture();
    }

    protected SimpleItemModelBuilder clazz(Supplier<? extends Item> item, Class<?> clazz) {
        return clazz(item.get(), clazz);
    }

    protected SimpleItemModelBuilder clazz(ItemLike item, Class<?> clazz) {
        return generated(item)
                .noTexture()
                .customLoader(ClassCustomLoaderBuilder::new)
                .clazz(clazz)
                .end();
    }
    //endregion

    public static class ModelFile {

        private final Identifier location;

        protected ModelFile(Identifier location) {
            this.location = location;
        }

        public Identifier getLocation() {
            return location;
        }

        public static class UncheckedModelFile extends ModelFile {

            public UncheckedModelFile(String location) {
                this(Identifier.parse(location));
            }

            public UncheckedModelFile(Identifier location) {
                super(location);
            }
        }
    }

    public static class SimpleItemModelBuilder {

        private final ItemModelProvider provider;
        private final Item item;
        private final String modelName;
        private final Map<String, Identifier> layers = new LinkedHashMap<>();
        private @Nullable ModelFile parent;
        private boolean noTexture = false;
        private String folder = "";

        private @Nullable CustomLoaderBuilder loader;
        private @Nullable ItemModel.Unbaked itemModel;

        private SimpleItemModelBuilder(ItemModelProvider provider, Item item, String modelName) {
            this.provider = provider;
            this.item = item;
            this.modelName = modelName;
        }

        public SimpleItemModelBuilder parent(ModelFile parent) {
            this.parent = requireNonNull(parent);
            return this;
        }

        public SimpleItemModelBuilder texture(@Nullable Identifier texture) {
            if (texture == null) throw new IllegalStateException("Use '.noTexture()' instead of '.texture(null)'");
            return texture("layer0", texture);
        }

        public SimpleItemModelBuilder texture(String layer, Identifier texture) {
            if (noTexture) throw new IllegalStateException("Unable to set texture. NoTexture set.");
            if (!StringUtils.isEmpty(folder)) throw new IllegalArgumentException("Adding texture would ignore existing folder.");

            Identifier existing = layers.put(layer, requireNonNull(texture));
            if (existing != null) {
                LOGGER.warn("Overwriting layer '{}' texture '{}' with '{}'", layer, existing, texture);
            }
            return this;
        }

        public SimpleItemModelBuilder folder(String folder) {
            if (!layers.isEmpty()) throw new IllegalStateException("Textures set, folder would be ignored.");
            if (noTexture) throw new IllegalStateException("No Texture set, folder would be ignored.");

            this.folder = requireNonNull(folder);
            return this;
        }

        public SimpleItemModelBuilder noTexture() {
            if (!layers.isEmpty()) throw new IllegalStateException("Setting No Texture would ignore textures.");
            if (!StringUtils.isEmpty(folder)) throw new IllegalArgumentException("Setting No Texture would ignore existing folder.");
            this.noTexture = true;
            return this;
        }

        public SimpleItemModelBuilder itemModel(ItemModel.Unbaked model) {
            this.itemModel = requireNonNull(model);
            return this;
        }

        public ItemModel.Unbaked model(String name, Consumer<SimpleItemModelBuilder> cons) {
            SimpleItemModelBuilder child = provider.makeNested(item, modelName + "_" + name);
            cons.accept(child);
            provider.builders.put(child.modelId(), child);
            return child.resolveDeferred();
        }

        public <L extends CustomLoaderBuilder> L customLoader(Function<SimpleItemModelBuilder, L> factory) {
            if (loader != null) throw new IllegalStateException("Loader already set!");

            L loader = factory.apply(this);
            this.loader = loader;
            return loader;
        }

        public Identifier modelId() {
            return provider.modLoc("item/" + modelName);
        }

        public ModelFile getModel() {
            return new ModelFile.UncheckedModelFile(modelId());
        }

        private ItemModel.Unbaked resolveDeferred() {
            if (itemModel != null) return itemModel;
            if (loader != null) return loader.toItemModel();
            return ItemModelUtils.plainModel(modelId());
        }

        private void writeModel(BiConsumer<Identifier, ModelInstance> modelOutput, Set<Identifier> written) {
            if (loader != null || itemModel != null) return;
            Identifier id = modelId();
            if (!written.add(id)) return;

            JsonObject json = new JsonObject();
            json.addProperty("parent", requireNonNull(parent, "Model requires a parent.").getLocation().toString());
            if (!noTexture) {
                JsonObject textures = new JsonObject();
                if (layers.isEmpty()) {
                    textures.addProperty("layer0", provider.itemTexture(item, folder).toString());
                } else {
                    layers.forEach((k, v) -> textures.addProperty(k, v.toString()));
                }
                json.add("textures", textures);
            }
            modelOutput.accept(id, () -> json);
        }
    }

    private SimpleItemModelBuilder makeNested(Item item, String modelName) {
        return new SimpleItemModelBuilder(this, item, modelName);
    }

    public static abstract class CustomLoaderBuilder {

        protected final SimpleItemModelBuilder parent;

        protected CustomLoaderBuilder(SimpleItemModelBuilder parent) {
            this.parent = parent;
        }

        public SimpleItemModelBuilder end() {
            return parent;
        }

        protected abstract ItemModel.Unbaked toItemModel();
    }

    public static class ClassCustomLoaderBuilder extends CustomLoaderBuilder {

        private @Nullable Class<?> clazz;

        protected ClassCustomLoaderBuilder(SimpleItemModelBuilder parent) {
            super(parent);
        }

        public ClassCustomLoaderBuilder clazz(Class<?> clazz) {
            try {
                Constructor<?> ctor = clazz.getConstructor();
                if (!Modifier.isPublic(ctor.getModifiers())) {
                    throw new IllegalArgumentException("Expected single no-args public constructor.");
                }
            } catch (NoSuchMethodException ex) {
                throw new IllegalStateException("Expected single no-args public constructor.", ex);
            }
            this.clazz = clazz;
            return this;
        }

        @Override
        protected ItemModel.Unbaked toItemModel() {
            return new ClassModelLoader.Item(requireNonNull(clazz).getName());
        }
    }

    public static class CompositeLoaderBuilder extends CustomLoaderBuilder {

        private final Map<String, SimpleItemModelBuilder> children = new LinkedHashMap<>();
        private final List<String> order = new ArrayList<>();

        protected CompositeLoaderBuilder(SimpleItemModelBuilder parent) {
            super(parent);
        }

        public static CompositeLoaderBuilder forge(SimpleItemModelBuilder parent) {
            return new CompositeLoaderBuilder(parent);
        }

        public static CompositeLoaderBuilder ccl(SimpleItemModelBuilder parent) {
            return new CompositeLoaderBuilder(parent);
        }

        public CompositeLoaderBuilder nested(String name, Consumer<SimpleItemModelBuilder> cons) {
            if (children.containsKey(name)) throw new IllegalArgumentException("Child with name " + name + " is already registered.");

            SimpleItemModelBuilder nested = parent.provider.makeNested(parent.item, parent.modelName + "_" + name);
            cons.accept(nested);
            parent.provider.builders.put(nested.modelId(), nested);
            children.put(name, nested);
            order.add(name);
            return this;
        }

        public CompositeLoaderBuilder order(String... names) {
            for (String name : names) {
                if (!children.containsKey(name)) {
                    throw new IllegalArgumentException("Child with name " + name + " does not exist.");
                }
            }
            order.clear();
            Collections.addAll(order, names);
            return this;
        }

        @Override
        protected ItemModel.Unbaked toItemModel() {
            List<ItemModel.Unbaked> models = new ArrayList<>();
            for (String name : order) {
                models.add(children.get(name).resolveDeferred());
            }
            return ItemModelUtils.composite(models.toArray(new ItemModel.Unbaked[0]));
        }
    }
}
