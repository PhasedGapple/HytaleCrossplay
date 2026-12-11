package org.PhasedGapple;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.java.JavaPlugin;

import java.net.ServerSocket;

public final class HytaleCrossplay extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();

        int port = getConfig().getInt("port");
        String authkey = getConfig().getString("authkey");
        String prefix = getConfig().getString("prefix");

        getLogger().info("[HytaleCrossplay] Initializing Plugin...");
        getLogger().info("[HytaleCrossplay] Starting TCP Server at port " + String.valueOf(port));

        TCPServer tcp = new TCPServer();
        LiteralArgumentBuilder<CommandSourceStack> command = Commands.literal("sync-hytalemap").executes(context -> {

            tcp.syncmap();
            return 1;
        });

        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            event.registrar().register(command.build());
        });

        getServer().getPluginManager().registerEvents(tcp, this);
        tcp.start(port, getLogger(), authkey, prefix);

    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
