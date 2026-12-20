package velrondevs.codechickenlib.internal;

import velrondevs.codechickenlib.CodeChickenLib;
import velrondevs.codechickenlib.config.ConfigCategory;
import velrondevs.codechickenlib.config.ConfigSyncManager;
import velrondevs.codechickenlib.gui.modular.lib.CursorHelper;
import velrondevs.codechickenlib.gui.modular.sprite.GuiTextures;
import velrondevs.codechickenlib.model.ClassModelLoader;
import velrondevs.codechickenlib.model.CompositeItemModel;
import velrondevs.codechickenlib.render.CCRenderEventHandler;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.AddClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterBlockStateModels;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.common.NeoForge;

import static velrondevs.codechickenlib.CodeChickenLib.MOD_ID;

/**
 * Created by covers1624 on 8/9/23.
 */
public class ClientInit {

    private static final CrashLock LOCK = new CrashLock("Already Initialized.");

    public static boolean catchBlockRenderExceptions;
    public static boolean messagePlayerOnRenderExceptionCaught;

    public static void init(IEventBus modBus) {
        LOCK.lock();

        loadClientConfig();
        CCRenderEventHandler.init();
        HighlightHandler.init();
        ExceptionMessageEventHandler.init();

        GuiTextures.CCL.init(modBus);

        modBus.addListener(ClientInit::onClientSetup);
        modBus.addListener(ClientInit::onRegisterModelLoaders);
        modBus.addListener(ClientInit::onRegisterItemModels);
        modBus.addListener(ClientInit::onRegisterBlockStateModels);
        modBus.addListener(ClientInit::onResourceReload);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
    }

    private static void loadClientConfig() {
        ConfigCategory clientTag = CodeChickenLib.config.getCategory("client");
        clientTag.delete("block_renderer_dispatcher_misc");
        clientTag.delete("catchItemRenderExceptions");
        clientTag.delete("attemptRecoveryOnItemRenderException");

        catchBlockRenderExceptions = clientTag.getValue("catchBlockRenderExceptions")
                .setComment(
                        "With this enabled, CCL will catch all exceptions thrown whilst rendering blocks.",
                        "If an exception is caught, the block will not be rendered."
                )
                .setDefaultBoolean(true)
                .getBoolean();
        messagePlayerOnRenderExceptionCaught = clientTag.getValue("messagePlayerOnRenderExceptionCaught")
                .setComment(
                        "With this enabled, CCL will message the player upon an exception from rendering blocks or items.",
                        "Messages are Rate-Limited to one per 5 seconds in the event that the exception continues."
                )
                .setDefaultBoolean(true)
                .getBoolean();

        clientTag.save();
    }

    private static void onRegisterModelLoaders(ModelEvent.RegisterLoaders event) {
        event.register(Identifier.fromNamespaceAndPath(MOD_ID, "item_composite"), new CompositeItemModel());
    }

    private static void onRegisterItemModels(RegisterItemModelsEvent event) {
        event.register(Identifier.fromNamespaceAndPath(MOD_ID, "class"), ClassModelLoader.Item.MAP_CODEC);
    }

    private static void onRegisterBlockStateModels(RegisterBlockStateModels event) {
        event.registerModel(Identifier.fromNamespaceAndPath(MOD_ID, "class"), ClassModelLoader.Block.MAP_CODEC);
    }

    private static void onResourceReload(AddClientReloadListenersEvent event) {
        event.addListener(Identifier.fromNamespaceAndPath(MOD_ID, "cursor_helper"), (ResourceManagerReloadListener) e -> CursorHelper.onResourceReload());
    }
}
