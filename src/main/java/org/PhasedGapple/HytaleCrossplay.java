package org.PhasedGapple;

import org.bukkit.plugin.java.JavaPlugin;

import java.net.ServerSocket;

public final class HytaleCrossplay extends JavaPlugin {

    @Override
    public void onEnable() {
        int port = 23474;
        String authkey = "W395iWoFb9VMR3";

        getLogger().info("[HytaleCrossplay] Initializing Plugin...");
        getLogger().info("[HytaleCrossplay] Starting TCP Server at port " + String.valueOf(port));

        TCPServer tcp = new TCPServer();
        tcp.start(port, getLogger(), authkey);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
