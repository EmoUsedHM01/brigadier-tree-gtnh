# Brigadier Tree GTNH

A Minecraft 1.7.10 Forge mod that brings modern Brigadier-style command autocomplete and suggestions to the [GT: New Horizons](https://github.com/GTNewHorizons) modpack.

## Features

- Real-time command suggestions as you type in chat
- Visual suggestions dropdown with scrolling and keyboard navigation (Tab, arrow keys)
- Coloured syntax highlighting for parsed command arguments
- Player name autocomplete
- Server-to-client command tree synchronisation
- Mod compatibility system for richer argument suggestions on supported commands

## How It Works

The mod has three main layers:

### Server Side
When a player joins, `PlayerJoinHandler` iterates over all registered commands via `ICommandManager.getCommands()`, builds a [Brigadier](https://github.com/Mojang/brigadier) command tree, and sends it to the client as a custom network packet (`CommandTreePacket`) over Forge's `SimpleNetworkWrapper`.

Commands with compatibility definitions (`.commodore` files) get detailed argument type trees. All other commands get a basic `<command> [params]` structure.

### Client Side
Three Mixins modify the client to support the suggestion UI:

- **GuiChatMixin** - Hooks into the chat GUI to intercept keystrokes and display `CommandSuggestions`
- **GuiTextFieldMixin** - Extends the text field renderer to draw suggestion highlights and formatted text
- **NetHandlerPlayClientMixin** - Receives the command tree packet and stores the `CommandDispatcher` for client-side suggestion lookups

The `CommandSuggestions` class handles the dropdown UI, parsing the current input against the Brigadier tree, and requesting/displaying completions.

### Compatibility Layer
`CompatRegistry` loads `.commodore` command definition files from the JAR for known commands, providing richer argument suggestions. Currently supported:

- **Minecraft vanilla** - `/gamemode`, `/difficulty`, `/defaultgamemode`, `/gamerule`, `/time`, `/weather`, `/whitelist`, etc.
- **Modded** - (when a mod with commands is present it will auto-parse the commands for it)

Custom `.commodore` files can be added under `src/main/resources/assets/brigo/commands/<modid>/`.

### Shadowed Dependencies
The mod bundles (shadowed) its own copies of:
- **Brigadier** - Mojang's command parsing library (`dev.xhyrom.brigo.shadow.brigadier`)
- **tinylog** - Lightweight logging framework (`dev.xhyrom.brigo.shadow.tinylog`)
- **Commodore file reader** - Parses `.commodore` command definition files (`me.lucko.commodore.file`)

## Requirements

- Minecraft 1.7.10
- Forge 10.13.4.1614
- [UniMixins](https://github.com/LegacyModdingMC/UniMixins) 0.1.23+ (provides SpongePowered Mixin 0.8.7 at runtime)

Developed and tested against the GTNH modpack (v2.8.4).

## Building

Prerequisites: JDK 8+ (JDK 17+ recommended for the Gradle toolchain).

```bash
git clone https://github.com/EmoUsedHM01/brigadier-tree-gtnh.git
cd brigadier-tree-gtnh
./gradlew build
```

The output JAR will be at `build/libs/brigadier-tree-gtnh-<version>.jar`.

### Development Environment

```bash
./gradlew setupDecompWorkspace
./gradlew genIntellijRuns    # IntelliJ IDEA
./gradlew genEclipseRuns     # Eclipse
```

## Installation

Drop the built JAR into your `.minecraft/mods/` folder alongside UniMixins.

## Credits

- [Mojang](https://github.com/Mojang/brigadier) - Brigadier command framework
- [lucko](https://github.com/lucko/commodore) - Commodore file format and reader

## License

[MIT](LICENSE)
