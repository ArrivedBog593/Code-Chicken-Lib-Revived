package velrondevs.codechickenlib.block;

import velrondevs.codechickenlib.block.ModularTileBlock.TileComponent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.MustBeInvokedByOverriders;

import static net.covers1624.quack.util.SneakyUtils.unsafeCast;

/**
 * Created by covers1624 on 19/7/22.
 */
@ApiStatus.Experimental
public abstract class ModularBlockEntity extends BlockEntity {

    private final ModularTileBlock<?> block;
    private final DataComponent[] components;

    public ModularBlockEntity(BlockEntityType<?> tileType, BlockPos pos, BlockState state) {
        super(tileType, pos, state);
        Block bl = state.getBlock();
        if (!(bl instanceof ModularTileBlock)) {
            throw new IllegalStateException("ModularBlockEntity constructed with the incorrect Block! Expected a ModularTileBlock. Got: " + bl.getClass().getName() + " State: " + state);
        }
        block = (ModularTileBlock<?>) bl;

        components = new DataComponent[block.namedComponents.size()];
        for (TileComponent<?> component : block.namedComponents.values()) {
            components[component.id] = component.createData(this);
        }
    }

    public final <T extends DataComponent> T getData(TileComponent<T> component) {
        assert block.namedComponents.get(component.name) == component;

        return unsafeCast(components[component.id]);
    }

    @Override
    @MustBeInvokedByOverriders
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);

        HolderLookup.Provider registries = level != null ? level.registryAccess() : RegistryAccess.EMPTY;
        for (DataComponent component : components) {
            CompoundTag componentTag = new CompoundTag();
            component.save(componentTag, registries);
            output.store(component.tileComponent.name, CompoundTag.CODEC, componentTag);
        }
    }

    @Override
    @MustBeInvokedByOverriders
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);

        HolderLookup.Provider registries = input.lookup();
        for (DataComponent component : components) {
            input.read(component.tileComponent.name, CompoundTag.CODEC).ifPresent(componentTag -> component.load(componentTag, registries));
        }
    }

    public static abstract class DataComponent {

        protected final ModularBlockEntity tile;
        protected final TileComponent<?> tileComponent;

        protected DataComponent(ModularBlockEntity tile, TileComponent<?> tileComponent) {
            this.tile = tile;
            this.tileComponent = tileComponent;
        }

        protected void save(CompoundTag tag, HolderLookup.Provider registries) {
        }

        protected void load(CompoundTag tag, HolderLookup.Provider registries) {
        }
    }
}
