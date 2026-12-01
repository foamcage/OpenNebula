# OpenNebula

Clean-room deobfuscated, zero-artifact Java 25 / Kotlin Gradle source reconstruction of Nebula Client `2.5.10` targeting Minecraft `26.2` (Fabric Loader `0.20.1`, Fabric API `0.161.0+26.2`). All ZKM string/constant decryption loops, 64-character `I`/`l` homoglyphs, `varN` / `idxN` decompiler locals, `LambdaFactoryBridge` wrappers, `WhenMappings` ordinal switch tables, `TypeSwitchDispatch` tables, Vineflower stubs, `ComposerKt.sourceInformation*` noise, numbered placeholder classes/members, and flat `impl/` dumping grounds have been completely eliminated and organized into **199 cohesive domain packages** (`0` packages exceeding 30 files, `0` files exceeding 2,000 lines).

## Project Layout

```text
OpenNebula/
├── build.gradle.kts              # Root Fabric Loom 1.19.6 + Kotlin 2.4.21 + Java 25 build
├── settings.gradle.kts           # Root project + :agents subproject
├── gradle.properties             # Minecraft, Fabric, Compose, Ktor, and library versions
├── src/
│   ├── main/
│   │   ├── java/                 # 2,310 idiomatic Java 25 files (844,479 LOC) across 197 packages
│   │   ├── kotlin/               # 8 Kotlin files (1,817 LOC) across 2 packages
│   │   │   └── zip/nebula/client/ui/compose/
│   │   │       ├── adapter/      # ComposeAdapters.kt (18 Compose value-class interface adapters), ValueClassBox.kt
│   │   │       └── facade/       # 6 @JvmName facades (Graphics, Interaction, Key, Layout, Unit, KotlinStdlib)
│   │   └── resources/            # 507 resources (fabric.mod.json, nebula.mixins.json, accesswidener, assets)
└── agents/                       # Standalone Java 25 JVM instrumentation agent subproject (3 files, 475 LOC)
    ├── build.gradle.kts
    └── src/main/java/
        ├── ExportSessionSetupAgent.java
        ├── KtorTransportGuardAgent.java
        └── OfflineTransportGuardAgent.java
```

## Build Instructions

Uses the bundled **Gradle 9.9.3** wrapper and **JDK 25** (automatically provisioned via the Foojay toolchain resolver if not installed locally).

### Full Clean Build (Mod + Agents)

**Linux / macOS:**

```bash
./gradlew clean :agents:build :build
```

**Windows:**

```bat
gradlew.bat clean :agents:build :build
```

### Compile Only

```bash
./gradlew :compileKotlin :compileJava
```

### Built Output Artifacts

| Artifact | Path | Verified Output |
| --- | --- | --- |
| Main mod JAR | `build/libs/OpenNebula-2.5.10-open.jar` | 20.2 MB (`20,197,268` bytes; `5,739` `.class` entries, `6,505` total entries) |
| Sources JAR | `build/libs/OpenNebula-2.5.10-open-sources.jar` | 9.9 MB (`9,946,833` bytes) packaged Java & Kotlin source archive |
| Combined agents JAR | `agents/build/libs/agents-2.5.10-open.jar` | 17.5 KB (`17,537` bytes; all three Java agents) |
| Session setup agent | `agents/build/libs/session-setup.jar` | 4.8 KB (`4,833` bytes; `Premain-Class: ExportSessionSetupAgent`) |
| Ktor transport guard | `agents/build/libs/ktor-transport-guard.jar` | 7.3 KB (`7,250` bytes; `Premain-Class: KtorTransportGuardAgent`) |
| Offline transport guard | `agents/build/libs/transport-guard.jar` | 6.1 KB (`6,141` bytes; `Premain-Class: OfflineTransportGuardAgent`) |

## Domain Package Architecture (`199` Packages)

`zip.nebula.client.impl` and `zip.nebula.client.internal` are completely dissolved (`0` files). No package exceeds `30` `.java` files (max `30` in `util.pathfinding.engine`) and no file exceeds `2,000` lines:

| Domain Group | Subpackages | Files | Responsibility |
| --- | --- | ---: | --- |
| **Client Core & Bootstrap** | `zip.nebula.client` (`NebulaClient`, `ComposeSkiaPlugin` only), `core`, `bootstrap`, `assets`, `api`, `model` | 38 | Entrypoints, `MacroBase` / `SubTaskBase` / `MacroLifecycleManager`, `ClientBootstrap`, `AssetRepository`, cross-domain contracts & shared models (`Role`, `HypixelRank`) |
| **Identity** | `zip.nebula.client.identity` | 2 | `IdentityService` & `UserProfile` — authentication and session logic preserved unmodified |
| **Configuration & Commands** | `config.*`, `command` | 53 | Client settings, typed setting delegates (`MinMaxValue`, `SerializedKeybind`), config sharing codecs, LiteCommands command tree |
| **Events** | `zip.nebula.client.event` | 17 | Consolidated domain event files (KEventBus-compatible `public static final class` nested events) |
| **Modules** | `module` + `{combat, dev, dungeons, farming, general, mining, misc, skills}` | 42 | `ModuleBase`, `ModuleRegistry`, and domain category modules registering features |
| **Features** | `feature` (`FeatureBase` only) + 24 feature domains (`autonucleus`, `carnival`, `combat`, `debug`, `dojo`, `dungeonsolvers`, `dungeonutils`, `economy`, `failsafes`, `farming`, `fishing`, `foraging`, `hunting`, `inventoryqol`, `kuudrautils`, `mining`, `miningqol`, `misc`, `pelthunter`, `qol`, `rift`, `routes`, `slayer`, `visuals`) and cohesive subpackages | 1,320 | All gameplay features, macros, solvers, HUD overlays, failsafes, and route planners organized strictly into domain subpackages with co-located helpers and states |
| **UI & Rendering** | `ui.*` (incl. `compose.adapter`, `compose.facade`, `font`, `hud.*`, `image`, `render.*`, `screen.*`, `shader`, `text`, `theme`, `widget.*`) | 326 (incl. 8 `.kt`) | Compose Multiplatform Desktop / Skiko integration, Kotlin value-class interface adapters & `@JvmName` facades, screens, HUD overlays, shaders, themes, and widgets |
| **Networking** | `network.{dto, http, irc, packet, proxy, telemetry, ws}` | 81 | Hypixel/Nebula HTTP clients, consolidated WebSocket & protocol packet families (`15` files), IRC, proxy management, telemetry, and DTOs |
| **SkyBlock Domain** | `skyblock.{area, item, menu, npc, party, pet, scoreboard, tab, wardrobe}` | 42 | SkyBlock area/profile/tab/party/pet/wardrobe state, `ItemIdentifierType`, `ArrowQuiverRefillTask`, wiki NPC lookup, menu helpers |
| **Utilities** | `util.{crypto, entity, inventory, io, kotlin, math, pathfinding.*, player, render, rotation.*, text, world}` | 239 | Decomposed pathfinding & walk engine (`util.pathfinding.walk`), rotation/mouse trajectory modeling, `BlockQueryUtil`, inventory/player/world/entity/render helpers, and clean Kotlin interop utilities (`ComposeStateUtils`, `CoroutineUtils`, `JsonUtils`, `KotlinResultUtils`, `KotlinStringUtils`, `KotlinReflectBridge`) |
| **Mixins** | `zip.nebula.client.mixins` (`120/120` synced with `nebula.mixins.json`) | 125 | Fabric Mixins and accessors targeting Minecraft 26.2 rendering, GUI, containers, input, audio, Skiko, and Vulkan/GL surfaces |
| **Native & Loader Glue** | `zip.nebula.client.nativebridge`, `dev.obliqa`, `zip.nebula.loader`, `zip.nebula.restoration` | 33 | JNI native bridge declarations, OS/JNA interop (`MacOpenGL`, `ObjC`, `WindowsScrollSettings`, `Win32WindowProcListener`), `KeepNative`, Obliqa bootstrapper (`ObliqaBootstrapGuard`), Fabric entrypoint, and local/offline restoration helpers |

## Native JNI Boundary & `@jniSymbol` Notes

- **Scope:** `688` `native` method declarations across `166` Java classes (`510` renamed native methods carry explicit `@jniSymbol` Javadoc tags recording the exact original JNI symbol name, plus `DLL` and bootstrap `RVA` Javadoc metadata).
- **Source-Export Cleanliness:** All obfuscated 64-character `I`/`l` native method identifiers were renamed to semantic camelCase names in source while documenting their exact original JNI symbol in `@jniSymbol {@code ...}` Javadoc comments so runtime/native mapping remains 100% traceable.
- **Bootstrap & Auth:** Original `ObliqaBootstrapGuard.ensureBootstrapped(); $obliqa();` registration sequences and all authentication/identity code paths (`zip.nebula.client.identity`, `NebulaClient`, `ModuleBase`) remain intact without behavioral alteration.
- **Zero Checked-In Binaries:** Precompiled `.jar`, `.dll`, `.so`, `.class`, `.bin`, `.tmp`, and `.dat` artifacts are excluded from `OpenNebula/`; the repository contains strictly source code, text/media mod resources, and Gradle build scripts.
