# HytaleCrossplay
Crossplay between Minecraft and Hytale!
<img width="1027" height="607" alt="image" src="https://github.com/user-attachments/assets/16a46c0b-41b3-4c63-90ac-afa7ac7613c1" />

> My PC cannot keep up with the rescources making this uses (I have a Ryzen 5 5600, 16GB RAM, RTX4060TI) and hytale server is limiting me so I have to stop development.
## How does it work
There are 2 instances where you need to run this plugin. The host (a minecraft server) and a client (a hytale server). \
\
The hytale server talks to the host, the plugin sees it and attempts to convince the host (the minecraft server) to believe that its an actual minecraft player. This happens by using [Geyser's MCProtocolLib](https://github.com/GeyserMC/MCProtocolLib). \
\
And on hytale the host tells the client to tell hytale to make fake players to do the task which the host players do. So expect the players to behave like lagging players on minecraft and buggy on hytale.
## How much is it ported
- Translation for **some** (not all) blocks so you can place and break them in minecraft and hytale
- Simple movement from both sides
- Simple map syncing with those some blocks (at /sync-hytalemap, read more on that in this readme)
## When will it be finished
Honestly, my project is something which I wouldn't want to finish. It's just too hard and unstable to pull off with the Hytale Server software and there hasnt been any project for a custom one, which means my biggest limitation is their server. It's the speeds and stability on bulk tasks which lack my skill to make it work on official hytale servers.
## Hytale & Minecraft versions
- Hytale: Any version which is made after December 2026
- Minecraft: 1.21.11
## How to use
1. Download the minecraft plugin jar and hytale plugin jar from [here](https://github.com/PhasedGapple/HytaleCrossplay/releases)
2. Place the minecraft plugin jar into the minecraft server's plugins folder and the hytale plugin jar into the hytale server's mods folder.
3. Start the minecraft server and hytale server. The minecraft server will start listening while the hytale server will crash.
4. Change the configurations however you want, just make sure hytale connects to minecraft and the authkeys are the same.
5. Make sure online-mode on the minecraft server is false! Else the hytale player will NOT be able to connect to the minecraft server.
6. Restart both servers and make sure hytale's start position has relevant blocks in minecraft. Check your hytale spawn coords by clicking F7. After that teleport the hytale player inside of minecraft to that position and place a plattform there. Make sure to do this fast enough before hytale player gets kicked for flying.
## Commands
- `/sync-hytalemap` - Syncs the map from minecraft to hytale. **NOTE: VERY BUGGY, TIMES OUT BOTH HYTALE AND MINECRAFT PLAYERS, IS TIME CONSUMING AND BUGGY AND DOESNT WORK IN ITS REGION AND I DOUBT YOU'LL FINISH IT BEFORE HOURS WITH A CPU WHICH IS NOT A MONSTER.** The range is 256x256 and syncs height 0 to 200.
## Disclaimer
This plugin is not affiliated with Mojang or Hytale. It is a fan-made project and is not responsible for any issues that may arise from using it. **We absolutely do not recommend using this in public servers outside of testing.**
## Usage of AI
AI was used for some parts of the code and documentations of the Hytale and Bukkit API.
