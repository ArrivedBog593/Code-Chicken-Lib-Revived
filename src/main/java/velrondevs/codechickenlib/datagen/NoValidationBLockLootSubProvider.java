package velrondevs.codechickenlib.datagen;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;

/**
 * Created by covers1624 on 16/9/24.
 */
public abstract class NoValidationBLockLootSubProvider extends BlockLootSubProvider {

    private final Map<ResourceKey<LootTable>, LootTable.Builder> map = new LinkedHashMap<>();

    protected NoValidationBLockLootSubProvider(HolderLookup.Provider registries) {
        this(Set.of(), registries);
    }

    protected NoValidationBLockLootSubProvider(Set<Item> explosionResistant, HolderLookup.Provider registries) {
        this(explosionResistant, FeatureFlagSet.of(), registries);
    }

    protected NoValidationBLockLootSubProvider(Set<Item> explosionResistant, FeatureFlagSet flags, HolderLookup.Provider registries) {
        super(explosionResistant, flags, registries);
    }

    @Override
    protected void add(Block block, LootTable.Builder builder) {
        map.put(block.getLootTable().orElseThrow(() -> new IllegalStateException("Block " + block + " does not have loot table")), builder);
    }

    @Override
    public void generate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> cons) {
        generate();
        map.forEach(cons);
    }
}
