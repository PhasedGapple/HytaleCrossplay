package org.PhasedGapple;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.mcprotocollib.network.ClientSession;
import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.factory.ClientNetworkSessionFactory;
import org.geysermc.mcprotocollib.network.packet.Packet;
import org.geysermc.mcprotocollib.network.session.ClientNetworkSession;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundLoginPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.player.ClientboundPlayerPositionPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.ServerboundPlayerLoadedPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundAcceptTeleportationPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundMovePlayerPosPacket;

import java.net.InetSocketAddress;
import java.util.logging.Logger;

public class MinecraftBridge {
    public ClientSession connectOffline(String username, double x, double y, double z)
    {
        String prefix = "!HT!";

        username = prefix + username;

        MinecraftProtocol protocol = new MinecraftProtocol(username);

        ClientSession client = ClientNetworkSessionFactory.factory().setRemoteSocketAddress(new InetSocketAddress("127.0.0.1", Bukkit.getPort())).setProtocol(protocol).create();

        String finalUsername = username;
        client.addListener(new SessionAdapter() {
            @Override
            public void packetReceived(Session session, Packet packet)
            {
                if (packet instanceof ClientboundLoginPacket)
                    session.send(ServerboundPlayerLoadedPacket.INSTANCE);
                else if (packet instanceof ClientboundPlayerPositionPacket pos)
                    session.send(new ServerboundAcceptTeleportationPacket(pos.getId()));
            }
        });

        client.connect();

        return client;
    }
}
