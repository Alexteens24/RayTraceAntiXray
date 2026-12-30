import io.papermc.paperweight.userdev.ReobfArtifactConfiguration
import xyz.jpenilla.runpaper.task.RunServer

plugins {
    `my-conventions`
    id("io.papermc.paperweight.userdev")
    id("com.gradleup.shadow") version "9.6.1"
    id("xyz.jpenilla.run-paper") version "3.1.0"
}

group = "com.vanillage.raytraceantixray"
version = "1.18.1"
description = "Paper plugin for server-side async multithreaded ray tracing to hide ores that are exposed to air using Paper Anti-Xray engine-mode 1."

// PacketEvents is a hard runtime dependency (plugin.yml `depend`). Test servers must install it or Paper
// refuses to load RayTraceAntiXray, so the run tasks download the matching build from Modrinth.
// The Modrinth build carries the `+spigot` suffix; the compile dependency below uses the CodeMC version.
val packetEventsVersion = "2.15.1"
val packetEventsModrinthVersion = "$packetEventsVersion+spigot"

java {
    disableAutoTargetJvm()
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
    withSourcesJar()
}

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
    maven("https://repo.codemc.io/repository/maven-releases/")
    maven("https://repo.faststats.dev/releases")
}

dependencies {
    paperweight.paperDevBundle("26.4.1.build.94-beta")
    compileOnly("com.github.retrooper:packetevents-spigot:$packetEventsVersion")
    implementation("org.bstats:bstats-bukkit:3.2.1")
    implementation("dev.faststats.metrics:bukkit:0.29.4")

    runtimeOnly(project(":paper_1_21_11"))
    runtimeOnly(project(":paper_26_1_2"))
    runtimeOnly(project(":paper_26_2"))
    runtimeOnly(project(":paper_26_3"))

    testImplementation(platform("org.junit:junit-bom:6.1.3"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testImplementation("org.mockito:mockito-junit-jupiter:5.23.0")
    testImplementation(paperweight.paperDevBundle("26.4.1.build.94-beta"))
    testImplementation(sourceSets.main.get().output.classesDirs)
}

paperweight.reobfArtifactConfiguration = ReobfArtifactConfiguration.MOJANG_PRODUCTION

sourceSets {
    named("main") {
        java.setSrcDirs(listOf("RayTraceAntiXray/src/main/java"))
        resources.setSrcDirs(listOf("RayTraceAntiXray/src/main/resources"))
    }
    named("test") {
        java.setSrcDirs(listOf("RayTraceAntiXray/src/test/java"))
        resources.setSrcDirs(listOf("RayTraceAntiXray/src/test/resources"))
    }
}

tasks {
    compileJava {
        options.encoding = "UTF-8"
        options.release.set(21)
    }

    compileTestJava {
        options.encoding = "UTF-8"
        options.release.set(21)
    }

    test {
        useJUnitPlatform {
            excludeTags("bench")
        }
    }

    register<Test>("bench") {
        group = "verification"
        description = "Section-leap vs pure DDA micro-benchmark (prints timing table to stdout)"
        testClassesDirs = sourceSets["test"].output.classesDirs
        classpath = sourceSets["test"].runtimeClasspath
        useJUnitPlatform {
            includeTags("bench")
        }
        testLogging {
            showStandardStreams = true
            events("passed")
        }
    }

    processResources {
        filteringCharset = "UTF-8"
        filesMatching("plugin.yml") {
            expand(
                mapOf(
                    "pluginVersion" to project.version,
                ),
            )
        }
    }

    jar {
        archiveBaseName.set("RayTraceAntiXray")
        archiveClassifier.set("plain")
        manifest.attributes("paperweight-mappings-namespace" to "mojang")
    }
}

tasks.shadowJar {
    archiveBaseName.set("RayTraceAntiXray")
    archiveClassifier.set("")

    mergeServiceFiles()
    filesMatching("META-INF/services/**") {
        duplicatesStrategy = DuplicatesStrategy.INCLUDE
    }

    dependsOn(":paper_1_21_11:jar", ":paper_26_1_2:jar", ":paper_26_2:jar", ":paper_26_3:jar")
    from(project(":paper_1_21_11").tasks.jar.map { zipTree(it.archiveFile) })
    from(project(":paper_26_1_2").tasks.jar.map { zipTree(it.archiveFile) })
    from(project(":paper_26_2").tasks.jar.map { zipTree(it.archiveFile) })
    from(project(":paper_26_3").tasks.jar.map { zipTree(it.archiveFile) })

    dependencies {
        include(dependency("org.bstats:bstats-bukkit:.*"))
        include(dependency("org.bstats:bstats-base:.*"))
        include(dependency("dev.faststats.metrics:.*:.*"))
    }

    relocate("org.bstats", project.group.toString())
    relocate("dev.faststats", project.group.toString())

    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
}

tasks.assemble {
    dependsOn(tasks.shadowJar)
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

tasks.runServer {
    minecraftVersion("26.4.1")
    pluginJars.from(tasks.shadowJar.flatMap { it.archiveFile })
    runDirectory = layout.projectDirectory.dir("run")
    downloadPlugins {
        modrinth("packetevents", packetEventsModrinthVersion)
    }
}

tasks.register<RunServer>("run1_21_11") {
    group = "runpaper"
    description = "Run a Paper 1.21.11 test server with the plugin"
    minecraftVersion("1.21.11")
    pluginJars.from(tasks.shadowJar.flatMap { it.archiveFile })
    runDirectory = layout.projectDirectory.dir("run1_21_11")
    systemProperties["Paper.IgnoreJavaVersion"] = true
    downloadPlugins {
        modrinth("packetevents", packetEventsModrinthVersion)
    }
}

tasks.register<RunServer>("run26_1_2") {
    group = "runpaper"
    description = "Run a Paper 26.1.2 test server with the plugin"
    minecraftVersion("26.1.2")
    pluginJars.from(tasks.shadowJar.flatMap { it.archiveFile })
    runDirectory = layout.projectDirectory.dir("run26_1_2")
    downloadPlugins {
        modrinth("packetevents", packetEventsModrinthVersion)
    }
}

tasks.register<RunServer>("run26_2") {
    group = "runpaper"
    description = "Run a Paper 26.2 test server with the plugin"
    minecraftVersion("26.2")
    pluginJars.from(tasks.shadowJar.flatMap { it.archiveFile })
    runDirectory = layout.projectDirectory.dir("run26_2")
    downloadPlugins {
        modrinth("packetevents", packetEventsModrinthVersion)
    }
}

tasks.register<RunServer>("run26_3") {
    group = "runpaper"
    description = "Run a Paper 26.3 test server with the plugin"
    minecraftVersion("26.3")
    pluginJars.from(tasks.shadowJar.flatMap { it.archiveFile })
    runDirectory = layout.projectDirectory.dir("run26_3")
    downloadPlugins {
        modrinth("packetevents", packetEventsModrinthVersion)
    }
}

tasks.register<RunServer>("run26_4") {
    group = "runpaper"
    description = "Run a Paper 26.4 test server with the plugin"
    minecraftVersion("26.4")
    pluginJars.from(tasks.shadowJar.flatMap { it.archiveFile })
    runDirectory = layout.projectDirectory.dir("run26_4")
    downloadPlugins {
        modrinth("packetevents", packetEventsModrinthVersion)
    }
}

tasks.register<RunServer>("run26_4_1") {
    group = "runpaper"
    description = "Run a Paper 26.4.1 test server with the plugin"
    minecraftVersion("26.4.1")
    pluginJars.from(tasks.shadowJar.flatMap { it.archiveFile })
    runDirectory = layout.projectDirectory.dir("run26_4_1")
    downloadPlugins {
        modrinth("packetevents", packetEventsModrinthVersion)
    }
}
