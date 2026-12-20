package velrondevs.codechickenlib.internal.command;

import velrondevs.codechickenlib.internal.command.admin.CountCommand;
import velrondevs.codechickenlib.internal.command.admin.KillAllCommand;
import velrondevs.codechickenlib.internal.command.admin.MiscCommands;
import velrondevs.codechickenlib.internal.command.client.HighlightCommand;
import velrondevs.codechickenlib.internal.command.client.ItemInfoCommand;
import velrondevs.codechickenlib.internal.command.client.RenderItemToFileCommand;
import velrondevs.codechickenlib.internal.command.dev.DevCommands;
import com.mojang.brigadier.CommandDispatcher;
import net.covers1624.quack.util.CrashLock;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * Created by covers1624 on 17/9/20.
 */
public class CCLCommands {

    private static final CrashLock LOCK = new CrashLock("Already Initialized");

    public static void init() {
        LOCK.lock();

        NeoForge.EVENT_BUS.addListener(CCLCommands::registerServerCommands);
        NeoForge.EVENT_BUS.addListener(CCLCommands::registerClientCommands);
    }

    private static void registerServerCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        CommandBuildContext context = event.getBuildContext();
        CountCommand.register(dispatcher, context);
        KillAllCommand.register(dispatcher, context);
        MiscCommands.register(dispatcher, context);
        DevCommands.register(dispatcher, context);
    }

    private static void registerClientCommands(RegisterClientCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        HighlightCommand.register(dispatcher);
        ItemInfoCommand.register(dispatcher);
        RenderItemToFileCommand.register(dispatcher);
    }
}
