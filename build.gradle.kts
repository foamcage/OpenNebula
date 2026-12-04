import java.util.Locale
import org.gradle.api.artifacts.ExternalModuleDependency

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

fun resolveSkikoRuntimeArtifact(): String {
    val osName = System.getProperty("os.name", "").lowercase(Locale.ROOT)
    val osArch = System.getProperty("os.arch", "").lowercase(Locale.ROOT)
    val arm64 = osArch.contains("aarch64") || osArch.contains("arm64")
    return when {
        osName.contains("win") -> if (arm64) "skiko-awt-runtime-windows-arm64" else "skiko-awt-runtime-windows-x64"
        osName.contains("mac") || osName.contains("darwin") -> if (arm64) "skiko-awt-runtime-macos-arm64" else "skiko-awt-runtime-macos-x64"
        else -> if (arm64) "skiko-awt-runtime-linux-arm64" else "skiko-awt-runtime-linux-x64"
    }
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
val skikoVersion = providers.gradleProperty("skiko_version").get()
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

// Separate resolvable configuration for Fabric Jar-in-Jar runtime bundling (does NOT pollute compileClasspath excludes)
val bundle = configurations.create("bundle") {
    isCanBeConsumed = false
    isCanBeResolved = true

    // Exclude libraries already supplied by Minecraft 26.2, Fabric Loader, Fabric API, or Fabric Language Kotlin
    exclude(group = "net.fabricmc")
    exclude(group = "net.fabricmc.fabric-api")
    exclude(group = "com.mojang")
    exclude(group = "net.minecraft")
    exclude(group = "org.lwjgl")
    exclude(group = "org.slf4j")
    exclude(group = "org.apache.logging.log4j")
    exclude(group = "net.java.dev.jna")
    exclude(group = "com.google.code.gson")
    exclude(group = "com.google.guava")
    exclude(group = "com.google.errorprone")
    exclude(group = "com.google.j2objc")
    exclude(group = "it.unimi.dsi")
    exclude(group = "org.apache.commons")
    exclude(group = "commons-io")
    exclude(group = "commons-codec")
    exclude(group = "commons-logging")
    exclude(group = "org.jetbrains.skiko", module = "skiko-awt-runtime-all")
    exclude(group = "org.jetbrains", module = "annotations")
    exclude(group = "org.jetbrains.kotlin")
    exclude(group = "org.jetbrains.kotlinx", module = "atomicfu")
    exclude(group = "org.jetbrains.kotlinx", module = "atomicfu-jvm")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-core")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-core-jvm")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-coroutines-jdk8")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-datetime")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-datetime-jvm")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-io-core")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-io-core-jvm")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-io-bytestring")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-io-bytestring-jvm")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-serialization-core")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-serialization-core-jvm")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-serialization-json")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-serialization-json-jvm")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-serialization-cbor")
    exclude(group = "org.jetbrains.kotlinx", module = "kotlinx-serialization-cbor-jvm")
    exclude(group = "io.netty", module = "netty-buffer")
    exclude(group = "io.netty", module = "netty-codec")
    exclude(group = "io.netty", module = "netty-codec-base")
    exclude(group = "io.netty", module = "netty-codec-compression")
    exclude(group = "io.netty", module = "netty-common")
    exclude(group = "io.netty", module = "netty-handler")
    exclude(group = "io.netty", module = "netty-resolver")
    exclude(group = "io.netty", module = "netty-transport")
    exclude(group = "io.netty", module = "netty-transport-classes-epoll")
    exclude(group = "io.netty", module = "netty-transport-classes-kqueue")
    exclude(group = "io.netty", module = "netty-transport-native-unix-common")
}

fun DependencyHandlerScope.bundled(notation: String, configure: ExternalModuleDependency.() -> Unit = {}) {
    implementation(notation, configure)
    bundle(notation, configure)
}

dependencies {
    // Minecraft 26.2 (unobfuscated, official namespace) & Fabric Loader 0.20.1
    minecraft("com.mojang:minecraft:$minecraftVersion")
    implementation("net.fabricmc:fabric-loader:$loaderVersion")

    // Companion Fabric mods
    implementation("net.fabricmc.fabric-api:fabric-api:$fabricApiVersion")
    implementation("net.fabricmc:fabric-language-kotlin:$fabricKotlinVersion")
    bundled("net.azureaaron:hm-api:$hmApiVersion") {
        exclude(group = "net.fabricmc", module = "fabric-loader")
        exclude(group = "net.fabricmc.fabric-api")
    }
    compileOnly("com.terraformersmc:modmenu:$modmenuVersion") {
        exclude(group = "net.fabricmc", module = "fabric-loader")
        exclude(group = "net.fabricmc.fabric-api")
    }

    // Compose Multiplatform Desktop + Material3 + Resources + OS-aware Skiko native runtime
    bundled("org.jetbrains.compose.desktop:desktop-jvm:$composeVersion")
    bundled("org.jetbrains.compose.material3:material3-desktop:$composeMaterial3Version")
    bundled("org.jetbrains.compose.components:components-resources-desktop:$composeVersion")
    bundled("org.jetbrains.skiko:${resolveSkikoRuntimeArtifact()}:$skikoVersion")

    // Ktor 3.6.1 + OkHttp 5.5.1 + Kotlinx extras
    bundled("io.ktor:ktor-client-core-jvm:$ktorVersion")
    bundled("io.ktor:ktor-client-okhttp-jvm:$ktorVersion")
    bundled("io.ktor:ktor-client-content-negotiation-jvm:$ktorVersion")
    bundled("io.ktor:ktor-client-encoding-jvm:$ktorVersion")
    bundled("io.ktor:ktor-client-websockets-jvm:$ktorVersion")
    bundled("io.ktor:ktor-serialization-kotlinx-json-jvm:$ktorVersion")
    bundled("io.ktor:ktor-websocket-serialization-jvm:$ktorVersion")
    bundled("io.ktor:ktor-openapi-schema-jvm:$ktorVersion")
    bundled("com.squareup.okhttp3:okhttp:$okhttpVersion")
    bundled("org.jetbrains.kotlinx:kotlinx-coroutines-slf4j:$kotlinxCoroutinesVersion")
    bundled("org.jetbrains.kotlinx:kotlinx-serialization-json-io-jvm:$kotlinxSerializationVersion")

    // Caching, YAML, URL encoding, ImageIO WebP, Netty proxy/SOCKS
    bundled("com.github.ben-manes.caffeine:caffeine:$caffeineVersion")
    bundled("com.charleskorn.kaml:kaml-jvm:$kamlVersion")
    bundled("net.thauvin.erik.urlencoder:urlencoder-lib-jvm:$urlencoderVersion")
    bundled("com.twelvemonkeys.imageio:imageio-webp:$twelvemonkeysVersion")
    bundled("io.netty:netty-handler-proxy:$nettyProxyVersion")

    // Commands, Discord IPC, EventBus
    bundled("dev.rollczi:litecommands-fabric:$litecommandsVersion") {
        exclude(group = "net.fabricmc", module = "fabric-loader")
        exclude(group = "net.fabricmc.fabric-api")
    }
    bundled("com.github.caoimhebyrne:KDiscordIPC:$kdiscordipcVersion")
    bundled("com.github.NebulaClientTeam:keventbus:$keventbusVersion")

    testImplementation("org.junit.jupiter:junit-jupiter:5.11.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Register every resolved runtime JAR in `bundle` as a Fabric Jar-in-Jar `include`
afterEvaluate {
    val includeConfig = configurations.getByName("include")
    bundle.resolvedConfiguration.resolvedArtifacts.forEach { artifact ->
        val id = artifact.moduleVersion.id
        val classifier = artifact.classifier
        if (artifact.extension == "jar") {
            val notation = if (classifier.isNullOrEmpty()) {
                "${id.group}:${id.name}:${id.version}"
            } else {
                "${id.group}:${id.name}:${id.version}:$classifier"
            }
            val dep = dependencies.create(notation) as ExternalModuleDependency
            dep.isTransitive = false
            includeConfig.dependencies.add(dep)
        }
    }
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

tasks.test {
    useJUnitPlatform()
}

tasks.processResources {
    inputs.property("version", project.version)
}
