plugins {
    id("net.fabricmc.fabric-loom") version "1.19.6"
    kotlin("jvm") version "2.4.21"
    java
}

version = providers.gradleProperty("mod_version").get()
group = providers.gradleProperty("maven_group").get()

base {
    archivesName.set(providers.gradleProperty("archives_base_name").get())
}

repositories {
    mavenCentral()
    google()
    maven("https://maven.fabricmc.net/") {
        name = "Fabric"
    }
    maven("https://maven.azureaaron.net/releases") {
        name = "AzureAaron"
    }
    maven("https://maven.terraformersmc.com/releases") {
        name = "TerraformersMC"
    }
    maven("https://repo.panda-lang.org/releases") {
        name = "PandaLang"
    }
    maven("https://jitpack.io") {
        name = "JitPack"
    }
}

loom {
    accessWidenerPath.set(file("src/main/resources/nebula-game-access.accesswidener"))
}

val minecraftVersion = providers.gradleProperty("minecraft_version").get()
val loaderVersion = providers.gradleProperty("loader_version").get()
val fabricApiVersion = providers.gradleProperty("fabric_api_version").get()
val fabricKotlinVersion = providers.gradleProperty("fabric_kotlin_version").get()
val hmApiVersion = providers.gradleProperty("hm_api_version").get()
val modmenuVersion = providers.gradleProperty("modmenu_version").get()

val composeVersion = providers.gradleProperty("compose_version").get()
val composeMaterial3Version = providers.gradleProperty("compose_material3_version").get()
val ktorVersion = providers.gradleProperty("ktor_version").get()
val kotlinxCoroutinesVersion = providers.gradleProperty("kotlinx_coroutines_version").get()
val kotlinxSerializationVersion = providers.gradleProperty("kotlinx_serialization_version").get()
val okhttpVersion = providers.gradleProperty("okhttp_version").get()
val caffeineVersion = providers.gradleProperty("caffeine_version").get()
val kamlVersion = providers.gradleProperty("kaml_version").get()
val urlencoderVersion = providers.gradleProperty("urlencoder_version").get()
val twelvemonkeysVersion = providers.gradleProperty("twelvemonkeys_version").get()
val nettyProxyVersion = providers.gradleProperty("netty_proxy_version").get()
val litecommandsVersion = providers.gradleProperty("litecommands_version").get()
val kdiscordipcVersion = providers.gradleProperty("kdiscordipc_version").get()
val keventbusVersion = providers.gradleProperty("keventbus_version").get()

dependencies {
    // Minecraft 26.2 (unobfuscated, official namespace) & Fabric Loader 0.20.1
    minecraft("com.mojang:minecraft:$minecraftVersion")
    implementation("net.fabricmc:fabric-loader:$loaderVersion")

    // Companion Fabric mods
    implementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    implementation("net.fabricmc:fabric-language-kotlin:$fabricKotlinVersion")
    implementation("net.azureaaron:hm-api:$hmApiVersion") {
        exclude(group = "net.fabricmc", module = "fabric-loader")
        exclude(group = "net.fabricmc.fabric-api")
    }
    compileOnly("com.terraformersmc:modmenu:$modmenuVersion") {
        exclude(group = "net.fabricmc", module = "fabric-loader")
        exclude(group = "net.fabricmc.fabric-api")
    }

    // Compose Multiplatform Desktop + Material3 + Resources
    implementation("org.jetbrains.compose.desktop:desktop-jvm:$composeVersion")
    implementation("org.jetbrains.compose.material3:material3-desktop:$composeMaterial3Version")
    implementation("org.jetbrains.compose.components:components-resources-desktop:$composeVersion")

    // Ktor 3.6.1 + OkHttp 5.5.1 + Kotlinx extras
    implementation("io.ktor:ktor-client-core-jvm:$ktorVersion")
    implementation("io.ktor:ktor-client-okhttp-jvm:$ktorVersion")
    implementation("io.ktor:ktor-client-content-negotiation-jvm:$ktorVersion")
    implementation("io.ktor:ktor-client-encoding-jvm:$ktorVersion")
    implementation("io.ktor:ktor-client-websockets-jvm:$ktorVersion")
    implementation("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktorVersion")
    implementation("io.ktor:ktor-websocket-serialization-jvm:$ktorVersion")
    implementation("io.ktor:ktor-openapi-schema-jvm:$ktorVersion")
    implementation("com.squareup.okhttp3:okhttp:$okhttpVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-slf4j:$kotlinxCoroutinesVersion")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json-io-jvm:$kotlinxSerializationVersion")

    // Caching, YAML, URL encoding, ImageIO WebP, Netty proxy/SOCKS
    implementation("com.github.ben-manes.caffeine:caffeine:$caffeineVersion")
    implementation("com.charleskorn.kaml:kaml-jvm:$kamlVersion")
    implementation("net.thauvin.erik.urlencoder:urlencoder-lib-jvm:$urlencoderVersion")
    implementation("com.twelvemonkeys.imageio:imageio-webp:$twelvemonkeysVersion")
    implementation("io.netty:netty-handler-proxy:$nettyProxyVersion")

    // Commands, Discord IPC, EventBus
    implementation("dev.rollczi:litecommands-fabric:$litecommandsVersion") {
        exclude(group = "net.fabricmc", module = "fabric-loader")
        exclude(group = "net.fabricmc.fabric-api")
    }
    implementation("com.github.caoimhebyrne:KDiscordIPC:$kdiscordipcVersion")
    implementation("com.github.NebulaClientTeam:keventbus:$keventbusVersion")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
    withSourcesJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

kotlin {
    jvmToolchain(25)
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_25)
        freeCompilerArgs.addAll(
            "-jvm-default=enable",
            "-opt-in=androidx.compose.ui.InternalComposeUiApi",
            "-opt-in=androidx.compose.ui.ExperimentalComposeUiApi",
            "-opt-in=androidx.compose.ui.text.ExperimentalTextApi"
        )
    }
}

tasks.processResources {
    inputs.property("version", project.version)
}
