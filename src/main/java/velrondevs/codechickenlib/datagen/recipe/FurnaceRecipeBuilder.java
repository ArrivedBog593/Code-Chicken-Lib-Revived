package velrondevs.codechickenlib.datagen.recipe;

import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.ItemLike;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;
import java.util.function.Supplier;

import static java.util.Objects.requireNonNull;

/**
 * Created by covers1624 on 28/12/20.
 */
public class FurnaceRecipeBuilder extends AbstractItemStackRecipeBuilder<FurnaceRecipeBuilder> {

    private static final Logger logger = LogManager.getLogger();

    private final Factory factory;

    private CookingBookCategory category = CookingBookCategory.MISC;
    private @Nullable Function<HolderGetter<Item>, Ingredient> ingredient;
    private float experience = 0.0F;
    private int cookingTime = 200;

    protected FurnaceRecipeBuilder(Identifier id, ItemStackTemplate result, Factory factory) {
        super(id, result);
        this.factory = factory;
    }

    //region Smelting
    public static FurnaceRecipeBuilder smelting(ItemLike result) {
        return smelting(result, 1);
    }

    public static FurnaceRecipeBuilder smelting(ItemLike result, int count) {
        return smelting(new ItemStackTemplate(result.asItem(), count));
    }

    public static FurnaceRecipeBuilder smelting(ItemLike result, int count, Identifier id) {
        return smelting(new ItemStackTemplate(result.asItem(), count), id);
    }

    public static FurnaceRecipeBuilder smelting(Supplier<? extends ItemLike> result) {
        return smelting(result.get(), 1);
    }

    public static FurnaceRecipeBuilder smelting(Supplier<? extends ItemLike> result, int count) {
        return smelting(new ItemStackTemplate(result.get().asItem(), count));
    }

    public static FurnaceRecipeBuilder smelting(Supplier<? extends ItemLike> result, int count, Identifier id) {
        return smelting(new ItemStackTemplate(result.get().asItem(), count), id);
    }

    public static FurnaceRecipeBuilder smelting(ItemStackTemplate result) {
        return smelting(result, BuiltInRegistries.ITEM.getKey(result.item().value()));
    }

    public static FurnaceRecipeBuilder smelting(ItemStackTemplate result, Identifier id) {
        return new FurnaceRecipeBuilder(id, result, (group, category, ingredient, template, xp, time) -> new SmeltingRecipe(
                new Recipe.CommonInfo(true),
                new AbstractCookingRecipe.CookingBookInfo(category, group),
                ingredient,
                template,
                xp,
                time
        ))
                .cookingTime(200);
    }
    //endregion

    //region Blasting
    public static FurnaceRecipeBuilder blasting(ItemLike result) {
        return blasting(result, 1);
    }

    public static FurnaceRecipeBuilder blasting(ItemLike result, int count) {
        return blasting(new ItemStackTemplate(result.asItem(), count));
    }

    public static FurnaceRecipeBuilder blasting(ItemLike result, int count, Identifier id) {
        return blasting(new ItemStackTemplate(result.asItem(), count), id);
    }

    public static FurnaceRecipeBuilder blasting(Supplier<? extends ItemLike> result) {
        return blasting(result.get(), 1);
    }

    public static FurnaceRecipeBuilder blasting(Supplier<? extends ItemLike> result, int count) {
        return blasting(new ItemStackTemplate(result.get().asItem(), count));
    }

    public static FurnaceRecipeBuilder blasting(Supplier<? extends ItemLike> result, int count, Identifier id) {
        return blasting(new ItemStackTemplate(result.get().asItem(), count), id);
    }

    public static FurnaceRecipeBuilder blasting(ItemStackTemplate result) {
        return blasting(result, BuiltInRegistries.ITEM.getKey(result.item().value()));
    }

    public static FurnaceRecipeBuilder blasting(ItemStackTemplate result, Identifier id) {
        return new FurnaceRecipeBuilder(id, result, (group, category, ingredient, template, xp, time) -> new BlastingRecipe(
                new Recipe.CommonInfo(true),
                new AbstractCookingRecipe.CookingBookInfo(category, group),
                ingredient,
                template,
                xp,
                time
        ))
                .cookingTime(100);
    }
    //endregion

    //region Smoking
    public static FurnaceRecipeBuilder smoking(ItemLike result) {
        return smoking(result, 1);
    }

    public static FurnaceRecipeBuilder smoking(ItemLike result, int count) {
        return smoking(new ItemStackTemplate(result.asItem(), count));
    }

    public static FurnaceRecipeBuilder smoking(ItemLike result, int count, Identifier id) {
        return smoking(new ItemStackTemplate(result.asItem(), count), id);
    }

    public static FurnaceRecipeBuilder smoking(Supplier<? extends ItemLike> result) {
        return smoking(result.get(), 1);
    }

    public static FurnaceRecipeBuilder smoking(Supplier<? extends ItemLike> result, int count) {
        return smoking(new ItemStackTemplate(result.get().asItem(), count));
    }

    public static FurnaceRecipeBuilder smoking(Supplier<? extends ItemLike> result, int count, Identifier id) {
        return smoking(new ItemStackTemplate(result.get().asItem(), count), id);
    }

    public static FurnaceRecipeBuilder smoking(ItemStackTemplate result) {
        return smoking(result, BuiltInRegistries.ITEM.getKey(result.item().value()));
    }

    public static FurnaceRecipeBuilder smoking(ItemStackTemplate result, Identifier id) {
        return new FurnaceRecipeBuilder(id, result, (group, category, ingredient, template, xp, time) -> new SmokingRecipe(
                new Recipe.CommonInfo(true),
                new AbstractCookingRecipe.CookingBookInfo(category, group),
                ingredient,
                template,
                xp,
                time
        ))
                .cookingTime(100);
    }
    //endregion

    //region Campfire
    public static FurnaceRecipeBuilder campfire(ItemLike result) {
        return campfire(result, 1);
    }

    public static FurnaceRecipeBuilder campfire(ItemLike result, int count) {
        return campfire(new ItemStackTemplate(result.asItem(), count));
    }

    public static FurnaceRecipeBuilder campfire(ItemLike result, int count, Identifier id) {
        return campfire(new ItemStackTemplate(result.asItem(), count), id);
    }

    public static FurnaceRecipeBuilder campfire(Supplier<? extends ItemLike> result) {
        return campfire(result.get(), 1);
    }

    public static FurnaceRecipeBuilder campfire(Supplier<? extends ItemLike> result, int count) {
        return campfire(new ItemStackTemplate(result.get().asItem(), count));
    }

    public static FurnaceRecipeBuilder campfire(Supplier<? extends ItemLike> result, int count, Identifier id) {
        return campfire(new ItemStackTemplate(result.get().asItem(), count), id);
    }

    public static FurnaceRecipeBuilder campfire(ItemStackTemplate result) {
        return campfire(result, BuiltInRegistries.ITEM.getKey(result.item().value()));
    }

    public static FurnaceRecipeBuilder campfire(ItemStackTemplate result, Identifier id) {
        return new FurnaceRecipeBuilder(id, result, (group, category, ingredient, template, xp, time) -> new CampfireCookingRecipe(
                new Recipe.CommonInfo(true),
                new AbstractCookingRecipe.CookingBookInfo(category, group),
                ingredient,
                template,
                xp,
                time
        ))
                .cookingTime(600);
    }
    //endregion

    //region Custom
    public static FurnaceRecipeBuilder custom(ItemLike result, Factory factory) {
        return custom(result, 1, factory);
    }

    public static FurnaceRecipeBuilder custom(ItemLike result, int count, Factory factory) {
        return custom(new ItemStackTemplate(result.asItem(), count), factory);
    }

    public static FurnaceRecipeBuilder custom(ItemLike result, int count, Identifier id, Factory factory) {
        return custom(new ItemStackTemplate(result.asItem(), count), id, factory);
    }

    public static FurnaceRecipeBuilder custom(Supplier<? extends ItemLike> result, Factory factory) {
        return custom(result.get(), 1, factory);
    }

    public static FurnaceRecipeBuilder custom(Supplier<? extends ItemLike> result, int count, Factory factory) {
        return custom(new ItemStackTemplate(result.get().asItem(), count), factory);
    }

    public static FurnaceRecipeBuilder custom(Supplier<? extends ItemLike> result, int count, Identifier id, Factory factory) {
        return custom(new ItemStackTemplate(result.get().asItem(), count), id, factory);
    }

    public static FurnaceRecipeBuilder custom(ItemStackTemplate result, Factory factory) {
        return custom(result, BuiltInRegistries.ITEM.getKey(result.item().value()), factory);
    }

    public static FurnaceRecipeBuilder custom(ItemStackTemplate result, Identifier id, Factory factory) {
        return new FurnaceRecipeBuilder(id, result, factory);
    }
    //endregion

    public FurnaceRecipeBuilder category(CookingBookCategory category) {
        this.category = category;
        return this;
    }

    public FurnaceRecipeBuilder ingredient(TagKey<Item> tag) {
        addAutoCriteria(tag);
        this.ingredient = tagIngredient(tag);
        return this;
    }

    public FurnaceRecipeBuilder ingredient(ItemLike item) {
        addAutoCriteria(item);
        this.ingredient = itemIngredient(item);
        return this;
    }

    public FurnaceRecipeBuilder ingredient(Supplier<? extends ItemLike> item) {
        addAutoCriteria(item.get());
        this.ingredient = itemIngredient(item.get());
        return this;
    }

    public FurnaceRecipeBuilder ingredient(Ingredient ingredient) {
        if (generateCriteria) {
            logger.warn("Criteria not automatically generated for raw ingredient.", new Throwable("Here, have a stack trace"));
        }
        this.ingredient = rawIngredient(ingredient);
        return this;
    }

    public FurnaceRecipeBuilder experience(float experience) {
        this.experience = experience;
        return this;
    }

    public FurnaceRecipeBuilder cookingTime(int cookingTime) {
        this.cookingTime = cookingTime;
        return this;
    }

    @Override
    public Recipe<?> _build(HolderLookup.Provider registries) {
        HolderGetter<Item> items = registries.lookupOrThrow(Registries.ITEM);
        return factory.build(group, category, requireNonNull(ingredient).apply(items), resultTemplate(), experience, cookingTime);
    }

    @Override
    protected void validate() {
        super.validate();
        if (ingredient == null) {
            throw new IllegalStateException("No ingredient set.");
        }
    }

    public interface Factory {

        Recipe<?> build(String group, CookingBookCategory category, Ingredient ingredient, ItemStackTemplate result, float experience, int cookingTime);
    }
}
