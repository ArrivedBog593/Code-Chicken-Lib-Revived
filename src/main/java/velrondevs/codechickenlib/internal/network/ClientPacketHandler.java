package velrondevs.codechickenlib.internal.network;

import velrondevs.codechickenlib.inventory.container.modular.ModularGuiContainerMenu;
import velrondevs.codechickenlib.packet.ICustomPacketHandler.IClientPacketHandler;
import velrondevs.codechickenlib.packet.PacketCustom;
import velrondevs.codechickenlib.render.particle.CustomParticleHandler;
import velrondevs.codechickenlib.vec.Vector3;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

import static velrondevs.codechickenlib.internal.network.CCLNetwork.C_ADD_LANDING_EFFECTS;
import static velrondevs.codechickenlib.internal.network.CCLNetwork.C_GUI_SYNC;
import static java.util.Objects.requireNonNull;

/**
 * Created by covers1624 on 14/07/2017.
 */
public class ClientPacketHandler implements IClientPacketHandler {

    @Override
    public void handlePacket(PacketCustom packet, Minecraft mc) {
        switch (packet.getType()) {
            case C_ADD_LANDING_EFFECTS -> {
                BlockPos pos = packet.readPos();
                Vector3 vec = packet.readVector();
                int numParticles = packet.readVarInt();
                BlockState state = requireNonNull(mc.level).getBlockState(pos);
                CustomParticleHandler.addLandingEffects(mc.level, pos, state, vec, numParticles);
            }
            case C_GUI_SYNC -> ModularGuiContainerMenu.handlePacketFromServer(requireNonNull(mc.player), packet);
        }
    }
}
