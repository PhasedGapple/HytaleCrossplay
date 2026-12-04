package org.PhasedGapple;

import org.bukkit.Bukkit;
import org.geysermc.mcprotocollib.network.ClientSession;
import org.geysermc.mcprotocollib.network.event.session.SessionAdapter;
import org.geysermc.mcprotocollib.network.factory.ClientNetworkSessionFactory;
import org.geysermc.mcprotocollib.network.session.ClientNetworkSession;
import org.geysermc.mcprotocollib.protocol.MinecraftProtocol;

import java.net.InetSocketAddress;
import java.util.logging.Logger;

public class MinecraftBridge {
    public ClientSession connectOffline(String username)
    {
        String prefix = "!HT!";

        username = prefix + username;

        MinecraftProtocol protocol = new MinecraftProtocol(username);

        ClientSession client = ClientNetworkSessionFactory.factory().setRemoteSocketAddress(new InetSocketAddress("127.0.0.1", Bukkit.getPort())).setProtocol(protocol).create();

        client.addListener(new SessionAdapter() {

        });

        client.connect();

        return client;
    }
}
