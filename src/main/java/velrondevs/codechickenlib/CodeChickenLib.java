package velrondevs.codechickenlib;

import velrondevs.codechickenlib.config.ConfigCategory;
import velrondevs.codechickenlib.config.ConfigFile;
import velrondevs.codechickenlib.config.ConfigSyncManager;
import velrondevs.codechickenlib.internal.ClientInit;
import velrondevs.codechickenlib.internal.DataGenerators;
import velrondevs.codechickenlib.internal.TileChunkLoadHook;
import velrondevs.codechickenlib.internal.command.CCLCommands;
import velrondevs.codechickenlib.internal.network.CCLNetwork;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.nio.file.Paths;

import static java.util.Objects.requireNonNull;

/**
 * Created by covers1624 on 12/10/2016.
 */
@Mod (CodeChickenLib.MOD_ID)
public class CodeChickenLib {

    static {
        if (Boolean.getBoolean("ccl.noModUpdateChecking")) {
            FMLConfig.updateConfig(FMLConfig.ConfigValue.VERSION_CHECK, false);
        }
    }

    public static final String MOD_ID = "codechickenlib";

    private static @Nullable ModContainer container;

    public static ConfigCategory config;

    public CodeChickenLib(ModContainer container, IEventBus modBus) {
        CodeChickenLib.container = container;
        config = new ConfigFile(MOD_ID)
                .path(Paths.get("config/ccl.cfg"))
                .load();
        if (FMLEnvironment.getDist().isClient()) {
            ClientInit.init(modBus);
        }

        ConfigSyncManager.init(modBus);

        CCLCommands.init();
        CCLNetwork.init(modBus);
        TileChunkLoadHook.init();
//        ConditionalIngredient.Serializer.init();
        DataGenerators.init(modBus);
    }

    public static ModContainer container() {
        return requireNonNull(container);
    }
}
