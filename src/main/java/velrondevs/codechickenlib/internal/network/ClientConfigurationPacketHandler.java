package velrondevs.codechickenlib.internal.network;

import velrondevs.codechickenlib.config.ConfigSyncManager;
import velrondevs.codechickenlib.packet.ICustomPacketHandler;
import velrondevs.codechickenlib.packet.PacketCustom;
import net.minecraft.client.Minecraft;

import static velrondevs.codechickenlib.internal.network.CCLNetwork.L_CONFIG_SYNC;

/**
 * Created by covers1624 on 5/3/20.
 */
public class ClientConfigurationPacketHandler implements ICustomPacketHandler.IClientConfigurationPacketHandler {

    @Override
    public void handlePacket(PacketCustom packet, Minecraft mc) {
        switch (packet.getType()) {
            case L_CONFIG_SYNC -> ConfigSyncManager.readSyncPacket(packet);
        }
    }
}
