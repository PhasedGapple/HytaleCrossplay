package org.PhasedGapple;

import org.geysermc.mcprotocollib.network.ClientSession;
import org.geysermc.mcprotocollib.network.Session;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.level.ServerboundPlayerInputPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundMovePlayerPosPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.player.ServerboundMovePlayerPosRotPacket;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;

public class TCPServer {
    private Socket client;
    MinecraftBridge bridge = new MinecraftBridge();
    private final Map<String, ClientSession> clients = new ConcurrentHashMap<>();

    public void start(int port, Logger logger, String authkey) {
        new Thread(() -> {
            try (ServerSocket server = new ServerSocket(port)) {
                logger.info("[HytaleCrossplay] TCP Server successfully started!");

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
            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));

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
                    // Format: JOIN <USERNAME>
                    String username = command[1];

                    ClientSession mcsession = bridge.connectOffline(username);

                    clients.put(username, mcsession);
                } else if (Objects.equals(command[0], "MOVE")) {
                    Session session = clients.get(command[1]);

                    double x = Double.parseDouble(command[2]);
                    double y = Double.parseDouble(command[3]);
                    double z = Double.parseDouble(command[4]);
                    float yaw = Float.parseFloat(command[5]);
                    float pitch = Float.parseFloat(command[6]);

                    session.send(new ServerboundMovePlayerPosRotPacket(true, true, x, y, z, yaw, pitch));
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
}
