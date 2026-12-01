plugins {
    java
}

group = providers.gradleProperty("maven_group").get()
version = providers.gradleProperty("mod_version").get()

repositories {
    mavenCentral()
}

val asmVersion = providers.gradleProperty("asm_version").get()

dependencies {
    implementation("org.ow2.asm:asm:$asmVersion")
}

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(25))
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(25)
}

val sessionSetupJar = tasks.register<Jar>("sessionSetupJar") {
    archiveBaseName.set("session-setup")
    archiveVersion.set("")
    from(sourceSets.main.get().output) {
        include("ExportSessionSetupAgent*.class")
    }
    manifest {
        attributes(
            "Manifest-Version" to "1.0",
            "Premain-Class" to "ExportSessionSetupAgent"
        )
    }
}

val ktorTransportGuardJar = tasks.register<Jar>("ktorTransportGuardJar") {
    archiveBaseName.set("ktor-transport-guard")
    archiveVersion.set("")
    from(sourceSets.main.get().output) {
        include("KtorTransportGuardAgent*.class")
    }
    manifest {
        attributes(
            "Manifest-Version" to "1.0",
            "Premain-Class" to "KtorTransportGuardAgent",
            "Can-Retransform-Classes" to "true"
        )
    }
}

val transportGuardJar = tasks.register<Jar>("transportGuardJar") {
    archiveBaseName.set("transport-guard")
    archiveVersion.set("")
    from(sourceSets.main.get().output) {
        include("OfflineTransportGuardAgent*.class")
    }
    manifest {
        attributes(
            "Manifest-Version" to "1.0",
            "Premain-Class" to "OfflineTransportGuardAgent",
            "Can-Retransform-Classes" to "true"
        )
    }
}

tasks.assemble {
    dependsOn(sessionSetupJar, ktorTransportGuardJar, transportGuardJar)
}
