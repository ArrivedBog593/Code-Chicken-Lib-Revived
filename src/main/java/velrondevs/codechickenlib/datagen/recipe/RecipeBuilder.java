package velrondevs.codechickenlib.datagen.recipe;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.neoforge.common.conditions.ICondition;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Created by covers1624 on 27/12/20.
 */
public interface RecipeBuilder {

    Identifier getId();

    BuiltRecipe build(HolderLookup.Provider registries);

    // Compat with vanilla's Recipe Provider.
    default void build(RecipeOutput output, HolderLookup.Provider registries) {
        BuiltRecipe built = build(registries);
        output.accept(ResourceKey.create(Registries.RECIPE, getId()), built.recipe, built.advancement, built.conditions.toArray(ICondition[]::new));
    }

    record BuiltRecipe(
            Recipe<?> recipe,
            @Nullable AdvancementHolder advancement,
            List<ICondition> conditions
    ) { }
}
