# OpenNebula

Clean-room open-source Java 25 / Kotlin Fabric mod reconstruction of Nebula Client `2.5.10` targeting Minecraft `26.2` (Fabric Loader `0.20.1`, Fabric API `0.161.0+26.2`, Fabric Language Kotlin `1.14.2+kotlin.2.4.21`).

All source files are organized into cohesive domain packages (`0` packages exceeding 30 files, `0` files exceeding 2,000 lines) with zero proprietary authentication gates, zero external loader/runtime dependencies, and standalone Fabric Jar-in-Jar runtime bundling.

## Project Layout

```text
OpenNebula/
├── build.gradle.kts              # Fabric Loom 1.19.6 + Kotlin 2.4.21 + Java 25 build & JiJ bundling
├── settings.gradle.kts           # Root project + Foojay JDK toolchain resolver
├── gradle.properties             # Minecraft, Fabric, Kotlin, and runtime dependency versions
├── gradlew / gradlew.bat         # Portable Gradle 9.9.3 wrapper
├── gradle/wrapper/               # Gradle wrapper JAR and distribution properties
└── src/
    └── main/
        ├── java/                 # Java 25 mod sources (zip.nebula.client.*)
        ├── kotlin/               # Kotlin 2.4.21 Compose / coroutine / utility adapters
        └── resources/            # fabric.mod.json, nebula.mixins.json, shaders, fonts, audio, textures
```

## Build Commands

### Requirements

- **JDK 25** (automatically provisioned via Gradle Toolchains / Foojay if not already installed locally)
- **Gradle 9.9.3** (included via `./gradlew` / `gradlew.bat`)

### Full Clean Build

**Linux / macOS:**

```bash
./gradlew clean build
```

**Windows:**

```bat
gradlew.bat clean build
```

### Build Outputs

| Artifact | Path | Notes |
|---|---|---|
| Standalone Fabric mod JAR | `build/libs/OpenNebula-2.5.10-open.jar` | Remapped Fabric mod with bundled Jar-in-Jar runtime libraries (Compose Desktop, Skiko OS runtime, Ktor, OkHttp, Caffeine, Kaml, LiteCommands, KDiscordIPC, KEventBus) |
| Mod sources JAR | `build/libs/OpenNebula-2.5.10-open-sources.jar` | Complete Java + Kotlin source archive |

## Runtime Requirements (Fabric / Prism Launcher)

Install the built `OpenNebula-2.5.10-open.jar` into your Minecraft `26.2` Fabric `0.20.1` instance's `mods/` folder alongside:

- **Fabric API** (`0.161.0+26.2`)
- **Fabric Language Kotlin** (`1.14.2+kotlin.2.4.21`)
- **Hypixel Mod API** (`hm-api-1.0.4+26.2`)

All other UI, networking, caching, serialization, command, and event-bus runtime libraries are bundled inside `OpenNebula-2.5.10-open.jar` via Fabric Jar-in-Jar (`META-INF/jars/`), with OS-aware Skiko native runtime selection (`linux-x64`, `windows-x64`, `macos-arm64`, `macos-x64`) resolved at build time.

## Package Architecture Map

| Domain | Packages | Description |
|---|---|---|
| **Entrypoint & Client Core** | `zip.nebula.client`, `zip.nebula.client.bootstrap`, `zip.nebula.client.core`, `zip.nebula.client.identity`, `zip.nebula.client.command` | Fabric `OpenNebulaEntrypoint`, `NebulaClient` lifecycle, local Minecraft user profile (`IdentityService`), client bootstrap, LiteCommands registration |
| **Modules & Config** | `zip.nebula.client.module`, `zip.nebula.client.config` | `ModuleBase`, `ModuleRegistry`, per-module config persistence, serialization helpers |
| **SkyBlock Features & Macros** | `zip.nebula.client.feature.*` | Dungeons, Farming, Foraging, Fishing, Mining, Garden, Slayer, Kuudra, Diana, Combat, Hunting, Miscellaneous, Cosmetics, Visuals, HUD overlays, macro scheduling, and failsafes |
| **Compose & Skia UI** | `zip.nebula.client.ui.*` | Compose Desktop / Skiko HUD & ClickGUI renderer, color/theme palettes, component widgets, shaders, and custom font assets |
| **Event Bus & Mixins** | `zip.nebula.client.event`, `zip.nebula.client.mixins.*` | KEventBus event hierarchy and Sponge Mixin hooks across GUI, HUD, input, network, rendering, Compose/GLFW, world, and accessors |
| **Networking & Utilities** | `zip.nebula.client.network.*`, `zip.nebula.client.util.*`, `zip.nebula.client.nativebridge` | HTTP/WebSocket clients, pathfinding, rotation, inventory, entity/world math, and JNA OS window/scroll helpers |
