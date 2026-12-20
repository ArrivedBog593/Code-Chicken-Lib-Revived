package velrondevs.codechickenlib.datagen.recipe;

import net.minecraft.advancements.*;
import net.minecraft.advancements.criterion.InventoryChangeTrigger;
import net.minecraft.advancements.criterion.ItemPredicate;
import net.minecraft.advancements.criterion.RecipeUnlockedTrigger;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;

import java.util.*;
import java.util.function.Function;

import static net.covers1624.quack.util.SneakyUtils.unsafeCast;

/**
 * Created by covers1624 on 28/12/20.
 */
public abstract class AbstractRecipeBuilder<R, T extends AbstractRecipeBuilder<R, T>> implements RecipeBuilder {

    protected final Throwable created = new Throwable("Created at");
    protected final Advancement.Builder advancementBuilder = Advancement.Builder.advancement();
    protected final List<ICondition> conditions = new LinkedList<>();
    protected final Identifier id;
    protected final R result;
    private final Set<ItemLike> criteriaItems = new LinkedHashSet<>();
    private final Set<TagKey<Item>> criteriaTags = new LinkedHashSet<>();
    protected boolean generateCriteria = false;
    protected boolean enableUnlocking = false;
    protected String group = "";

    protected AbstractRecipeBuilder(Identifier id, R result) {
        this.id = id;
        this.result = result;
    }

    protected T getThis() {
        return unsafeCast(this);
    }

    public T withCondition(ICondition cond) {
        conditions.add(cond);
        return getThis();
    }

    public T enableUnlocking() {
        enableUnlocking = true;
        return getThis();
    }

    public T autoCriteria() {
        enableUnlocking();
        generateCriteria = true;
        return getThis();
    }

    public T setGroup(String group) {
        this.group = group;
        return getThis();
    }

    public T addCriterion(String name, Criterion<?> criterion) {
        if (!enableUnlocking) {
            throw new IllegalStateException("Recipe unlocking must be enabled with 'enableUnlocking'");
        }
        advancementBuilder.addCriterion(name, criterion);
        return getThis();
    }

    @Override
    public final Identifier getId() {
        return id;
    }

    @Override
    public final BuiltRecipe build(HolderLookup.Provider registries) {
        validate();
        HolderGetter<Item> items = registries.lookupOrThrow(Registries.ITEM);
        int criteriaCounter = 0;
        for (ItemLike item : criteriaItems) {
            advancementBuilder.addCriterion("has_ingredient_" + criteriaCounter++, hasItem(items, item));
        }
        for (TagKey<Item> tag : criteriaTags) {
            advancementBuilder.addCriterion("has_ingredient_" + criteriaCounter++, hasItem(items, tag));
        }
        if (enableUnlocking) {
            ResourceKey<Recipe<?>> recipeKey = ResourceKey.create(Registries.RECIPE, id);
            advancementBuilder.parent(Identifier.withDefaultNamespace("recipes/root"))
                    .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(recipeKey))
                    .rewards(AdvancementRewards.Builder.recipe(recipeKey))
                    .requirements(AdvancementRequirements.Strategy.OR);
        }
        AdvancementHolder advancement = advancementBuilder.build(id.withPrefix("recipes/"));
        if (advancement.value().criteria().isEmpty()) {
            advancement = null;
        }
        return new BuiltRecipe(_build(registries), advancement, conditions);
    }

    protected void validate() {
    }

    protected abstract Recipe<?> _build(HolderLookup.Provider registries);

    protected void addAutoCriteria(ItemLike item) {
        if (generateCriteria) {
            criteriaItems.add(item);
        }
    }

    protected void addAutoCriteria(TagKey<Item> tag) {
        if (generateCriteria) {
            criteriaTags.add(tag);
        }
    }

    protected static Function<HolderGetter<Item>, Ingredient> tagIngredient(TagKey<Item> tag) {
        return items -> Ingredient.of(items.getOrThrow(tag));
    }

    protected static Function<HolderGetter<Item>, Ingredient> itemIngredient(ItemLike item) {
        return items -> Ingredient.of(item);
    }

    protected static Function<HolderGetter<Item>, Ingredient> rawIngredient(Ingredient ingredient) {
        return items -> ingredient;
    }

    protected static Criterion<?> hasItem(HolderGetter<Item> items, ItemLike itemIn) {
        return hasItem(ItemPredicate.Builder.item().of(items, itemIn).build());
    }

    protected static Criterion<?> hasItem(HolderGetter<Item> items, TagKey<Item> tagIn) {
        return hasItem(ItemPredicate.Builder.item().of(items, tagIn).build());
    }

    protected static Criterion<?> hasItem(ItemPredicate... predicates) {
        return CriteriaTriggers.INVENTORY_CHANGED.createCriterion(
                new InventoryChangeTrigger.TriggerInstance(
                        Optional.empty(),
                        InventoryChangeTrigger.TriggerInstance.Slots.ANY,
                        List.of(predicates)
                )
        );
    }
}
