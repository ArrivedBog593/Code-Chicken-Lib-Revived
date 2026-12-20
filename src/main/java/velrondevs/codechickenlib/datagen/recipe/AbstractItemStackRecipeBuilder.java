package velrondevs.codechickenlib.datagen.recipe;

import net.minecraft.core.HolderLookup;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Recipe;

/**
 * Created by covers1624 on 28/12/20.
 */
public abstract class AbstractItemStackRecipeBuilder<T extends AbstractRecipeBuilder<ItemStackTemplate, T>> extends AbstractRecipeBuilder<ItemStackTemplate, T> {

    protected AbstractItemStackRecipeBuilder(Identifier id, ItemStackTemplate result) {
        super(id, result);
    }

    protected ItemStackTemplate resultTemplate() {
        return result;
    }

    @Override
    public abstract Recipe<?> _build(HolderLookup.Provider registries);
}
