# AL-TeamChatMod

Optional **client-side Fabric mod** for the TeamChat Plugin.
Displays the team chat as a clean **overlay** on your screen.

Without the server plugin (or without the `teamchat.use` permission), nothing happens,
the mod simply receives no data and stays out of your way.

You can find the TeamChat Plugin [here](https://www.spigotmc.org/resources/al-teamchat-mod-integration.136533/)

## Installation

1. Install **Fabric Loader** for Minecraft **1.21.11**
2. Drop these into your `mods/` folder:
   - `teamchat-mod-1.0.0.jar` (this mod)
   - **Fabric API** `0.141.4 + 1.21.11` (required)
   - *optional:* **ModMenu** for in-list settings access
3. Launch Minecraft and join a server running the TeamChat plugin

## Settings

Open the settings menu with **`/tcmod config`** (or via ModMenu).

Customize position, size, colors, opacity, display time, and more — all live.

## Security

The mod only displays what the server sends. Without `teamchat.use`, the plugin
sends nothing — no mod setting can bypass this.

## Compatibility

Built and tested for **Minecraft 1.21.11** (Fabric, Java 21).
The mod is version-specific — other 1.21.x subversions may need their own build.

## License

MIT
