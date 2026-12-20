package velrondevs.codechickenlib.model.bakedmodels;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class WrappedItemModel implements ItemModel {

    protected final ItemModel wrapped;
    protected @Nullable LivingEntity entity;
    protected @Nullable ClientLevel world;

    public WrappedItemModel(ItemModel wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        capture(level, owner);
        updateWrapped(output, item, resolver, displayContext, level, owner, seed);
    }

    protected void capture(@Nullable ClientLevel level, @Nullable ItemOwner owner) {
        this.entity = owner != null ? owner.asLivingEntity() : null;
        this.world = level != null ? level : owner != null && owner.level() instanceof ClientLevel clientLevel ? clientLevel : null;
    }

    protected void updateWrapped(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver, ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
        wrapped.update(output, item, resolver, displayContext, level, owner, seed);
    }
}
