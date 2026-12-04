# HytaleCrossplay
Crossplay between Minecraft and Hytale!
## How does it work
There are 2 instances where you need to run this plugin. The host (a minecraft server) and a client (a hytale server). \
\
The hytale server talks to the host, the plugin sees it and attempts to convince the host (the minecraft server) to believe that its an actual minecraft player. This happens by using [Geyser's MCProtocolLib](https://github.com/GeyserMC/MCProtocolLib). \
\
And on hytale the host tells the client to tell hytale to make fake players to do the task which the host players do. So expect the players to behave like lagging players on minecraft and buggy on hytale.
