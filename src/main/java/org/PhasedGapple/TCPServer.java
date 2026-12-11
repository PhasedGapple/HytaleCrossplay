package org.PhasedGapple;

import io.papermc.paper.event.player.AsyncChatEvent;
import io.papermc.paper.event.player.ChatEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.*;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.mcprotocollib.network.ClientSession;
import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundPlayerInputPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundMovePlayerPosPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundMovePlayerPosRotPacket;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class TCPServer implements Listener {
    private Socket client;
    MinecraftBridge bridge = new MinecraftBridge();
    private final Map<String, ClientSession> clients = new ConcurrentHashMap<>();
    public String prefix;
    PrintWriter out;

    public void start(int port, Logger logger, String authkey, String prefix) {
        new Thread(() -> {
            try (ServerSocket server = new ServerSocket(port)) {
                logger.info("[HytaleCrossplay] TCP Server successfully started!");
                this.prefix = prefix;
                while (true) {
                    client = server.accept();

                    logger.info("[HytaleCrossplay] Hytale Connection Received: " + client.getInetAddress());

                    new Thread(() -> handleServer(logger, authkey)).start();
                }
            }
            catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void handleServer(Logger logger, String authkey) {
        boolean authenticated = false;

        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
            out = new PrintWriter(new OutputStreamWriter(client.getOutputStream(), StandardCharsets.UTF_8), true);
            String read = in.readLine();

            if (!Objects.equals(authkey, read)) {
                logger.warning("[HytaleCrossplay] Invalid authkey from " + client.getInetAddress());
                logger.warning("Given authkey: " + read);
                client.close();
                return;
            }

            logger.info("[HytaleCrossplay] Hytale Server authenticated!");


            while ((read = in.readLine()) != null) {
                // This is the process of receiving events :D
                String[] command = read.split(" ");

                if (Objects.equals(command[0], "JOIN"))
                {
                    // Format: JOIN USERNAME X Y Z
                    String username = command[1];

                    ClientSession mcsession = bridge.connectOffline(username, Double.parseDouble(command[2]), Double.parseDouble(command[3]), Double.parseDouble(command[4]));

                    clients.put(username, mcsession);
                    /* commenting this because its buggy
                    // Sending a UPDCHUNK
                    // Format: UPDCHUNK [98048 BLOCKS IN FORMAT: X Y Z BLOCK]
                    String msg = "UPDCHUNK ";

                    Player player = Bukkit.getPlayer(prefix + username);
                    if (player == null) return;

                    int xoffset = (int) player.getLocation().getX();
                    int zoffset = (int) player.getLocation().getZ();

                    World world = Bukkit.getWorld("world");

                    for (int z = 0; z < 16; z++) {
                        for (int x = 0; x < 16; x++) {
                            for (int y = -64; y < 200; y++) {
                                Location loc = new Location(world, x + xoffset, y, z + zoffset);
                                String block = loc.getBlock().getType().getKey().toString();
                                msg += (x + xoffset) + " " + y + " " + (z + zoffset) + " " + block + " ";
                            }
                        }
                    }

                    out.println(msg); */

                } else if (Objects.equals(command[0], "MOVE")) {
                    // Format: MOVE USERNAME X Y Z YAW PITCH SNEAK SPRINT
                    Session session = clients.get(command[1]);

                    double x = Double.parseDouble(command[2]);
                    double y = Double.parseDouble(command[3]);
                    double z = Double.parseDouble(command[4]);
                    float yaw = Float.parseFloat(command[5]);
                    float pitch = Float.parseFloat(command[6]);
                    boolean sneak  = command.length > 7 && Boolean.parseBoolean(command[7]);
                    boolean sprint = command.length > 8 && Boolean.parseBoolean(command[8]);

                    session.send(new ServerboundMovePlayerPosRotPacket(true, true, x, y, z, yaw, pitch));

                    String botName = prefix + command[1];
                    Bukkit.getScheduler().runTask(JavaPlugin.getProvidingPlugin(HytaleCrossplay.class), () -> {
                        Player bot = Bukkit.getPlayer(botName);
                        if (bot == null) return;
                        if (bot.isSneaking()  != sneak)  bot.setSneaking(sneak);
                        if (bot.isSprinting() != sprint) bot.setSprinting(sprint);
                    });
                } else if (Objects.equals(command[0], "GETPOS")) {
                    // Format: GETPOS USERNAME
                    // Returns: CLPOS USERNAME X Y Z
                    Session session = clients.get(command[1]);

                    Location pos = Bukkit.getPlayer(prefix + command[1]).getLocation();

                    out.println("CLPOS " + command[1] + " " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
                } else if (Objects.equals(command[0], "BLOCKPLACE")) {
                    // Format: BLOCKPLACE USERNAME X Y Z BLOCK DIMENSION

                    // IntelliJ autofill got me covered here :D
                    String username = command[1];
                    double x = Double.parseDouble(command[2]);
                    double y = Double.parseDouble(command[3]);
                    double z = Double.parseDouble(command[4]);
                    String block = command[5];
                    String dim = command[6];

                    Bukkit.getScheduler().runTask(JavaPlugin.getProvidingPlugin(HytaleCrossplay.class), () -> {
                        Player player = Bukkit.getPlayer(prefix + username);
                        if (player == null) return;

                        Location loc = new Location(Bukkit.getWorld("world"), x, y, z);

                        if (block.equals("minecraft:air")) {
                            loc.getBlock().breakNaturally();
                        } else {
                            loc.getBlock().setType(org.bukkit.Material.matchMaterial(block));
                        }
                    });
                }
                else
                    logger.info("Invalid Command received: " + command[0]);
            }

        } catch (IOException e) {
            if (!client.isClosed()) {
                logger.warning("[HytaleCrossplay] Connection error: " + e.getMessage());
            }
        }
    }

    @EventHandler
    public void BlockPlaceEvent(BlockPlaceEvent event)
    {
        // Format: BLOCKPLACE USERNAME X Y Z BLOCK DIMENSION

        Player player   = event.getPlayer();
        String username = player.getName();
        Location loc    = event.getBlock().getLocation();

        if (username.startsWith(prefix)) return;

        int x           = loc.getBlockX();
        int y           = loc.getBlockY();
        int z           = loc.getBlockZ();

        String block    = event.getBlock().getType().getKey().toString();
        String dim      = loc.getWorld().getUID().toString();

        out.println("BLOCKPLACE " + username + " " + x + " " + y + " " + z + " " + block + " " + dim);
    }

    @EventHandler
    public void BlockBreakEvent(BlockBreakEvent event)
    {
        // Format: BLOCKPLACE USERNAME X Y Z minecraft:air DIMENSION

        Player player   = event.getPlayer();
        String username = player.getName();
        Location loc    = event.getBlock().getLocation();

        if (username.startsWith(prefix)) return;

        int x           = loc.getBlockX();
        int y           = loc.getBlockY();
        int z           = loc.getBlockZ();

        String dim      = loc.getWorld().getName();

        out.println("BLOCKPLACE " + username + " " + x + " " + y + " " + z + " minecraft:air " + dim);
    }

    @EventHandler
    public void PlayerJoinEvent(PlayerJoinEvent event)
    {
        Player player   = event.getPlayer();
        String username = player.getName();
        Location loc    = player.getLocation();

        if (username.startsWith(prefix)) return;

        double        x = loc.getX();
        double        y = loc.getY();
        double        z = loc.getZ();

        out.println("JOIN " + username + " " + x + " " + y + " " + z);
    }

    @EventHandler
    public void PlayerMoveEvent(PlayerMoveEvent event)
    {
        Player     player = event.getPlayer();
        String   username = player.getName();
        Location      loc = player.getLocation();

        double          x = loc.getX();
        double          y = loc.getY();
        double          z = loc.getZ();

        float         yaw = loc.getYaw();
        float       pitch = loc.getPitch();

        boolean sprinting = player.isSprinting();
        boolean  sneaking = player.isSneaking();

        if (username.startsWith(prefix)) return;

        out.println("MOVE " + username + " " + x + " " + y + " " + z + " " + yaw + " " + pitch + " " + sprinting + " " + sneaking);
    }

    @EventHandler
    void PlayerDisconnectEvent(PlayerQuitEvent event)
    {
        Player player   = event.getPlayer();
        String username = player.getName();

        if (username.startsWith(prefix)) return;

        out.println("DISCONNECT " + username);
    }

    @EventHandler
    void ChatEvent(AsyncChatEvent event)
    {
        Player player   = event.getPlayer();
        String username = player.getName();

        if (username.startsWith(prefix)) return;

        String message  = event.message().toString();

        out.println("CHAT " + username + " " + message);
    }

    @EventHandler
    void PlayerDeathEvent(PlayerDeathEvent event)
    {
        Player player = event.getPlayer();
        String username = player.getName();

        if (username.startsWith(prefix)) return;

        out.println("DEATH " + username);
    }

    @EventHandler
    void PlayerRespawnEvent(PlayerRespawnEvent event)
    {
        Player player = event.getPlayer();
        String username = player.getName();

        if (username.startsWith(prefix)) return;

        Location loc = event.getRespawnLocation();

        out.println("RESPAWN " + username + " " + loc.getX() + " " + loc.getY() + " " + loc.getZ());
    }

    @EventHandler
    void PlayerSleepEvent(PlayerBedEnterEvent event)
    {
        Player player = event.getPlayer();
        String username = player.getName();

        if (username.startsWith(prefix)) return;

        Location loc = event.getBed().getLocation();

        out.println("SLEEP " + username + " " + loc.getX() + " " + loc.getY() + " " + loc.getZ());
    }

    public void syncmap()
    {
        // ai helped with this one because i'm lazy and one string would use too much ram - sam altman would be angru
        World world = Bukkit.getWorld("world");

        int[] coords = { -320, -64, -320 };
        int[] count = { 0 };

        Bukkit.getScheduler().runTaskTimer(JavaPlugin.getProvidingPlugin(HytaleCrossplay.class), task -> {
            StringBuilder msg = new StringBuilder("UPDCHUNK ");
            int processed = 0;

            while (processed < 2000) {
                int x = coords[0];
                int y = coords[1];
                int z = coords[2];

                String block = world.getBlockAt(x, y, z)
                        .getType().getKey().toString();

                msg.append(x).append(" ")
                        .append(y).append(" ")
                        .append(z).append(" ")
                        .append(block).append(" ");

                processed++;
                count[0]++;

                coords[1]++;

                if (coords[1] >= 200) {
                    coords[1] = -64;
                    coords[0]++;
                }

                if (coords[0] >= 320) {
                    coords[0] = -320;
                    coords[2]++;
                }

                if (coords[2] >= 320) {
                    task.cancel();
                    break;
                }
            }

            if (processed > 0) {
                out.println(msg);
            }

            if (count[0] % 100000 == 0) {
                Bukkit.getLogger().info("Synced " + count[0] + " blocks");
            }

        }, 0L, 1L);
    }
}
