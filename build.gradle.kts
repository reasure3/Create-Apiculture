plugins {
    `java-library`
    `maven-publish`
    idea
    kotlin("jvm") version "2.4.21"
    id("net.neoforged.gradle.userdev") version "7.1.39"
}

tasks.wrapper {
    distributionType = Wrapper.DistributionType.BIN
}

fun prop(key: String) = providers.gradleProperty(key).get()

val modId = prop("mod_id")
val minecraft = prop("minecraft_version")
version = prop("mod_version")
group = prop("mod_group_id")
base.archivesName.set(modId)

java.toolchain.languageVersion.set(JavaLanguageVersion.of(21))

sourceSets.main {
    resources {
        srcDir("src/generated/resources")
        exclude("**/*.bbmodel", "src/generated/**/.cache")
    }
}

repositories {
    maven("https://thedarkcolour.github.io/KotlinForForge/") {
        content { includeGroup("thedarkcolour") }
    }
    maven("https://maven.createmod.net") {
        content {
            includeGroup("com.simibubi.create")
            includeGroup("net.createmod.ponder")
            includeGroup("dev.engine-room.flywheel")
        }
    }
    maven("https://maven.ithundxr.dev/snapshots") {
        content { includeGroup("com.tterrag.registrate") }
    }
    maven("https://maven.blamejared.com/") {
        content {
            includeGroup("mezz.jei")
            includeGroup("net.mezzdev.config")
        }
    }
    maven("https://api.modrinth.com/maven") {
        content { includeGroup("maven.modrinth") }
    }
}

runs {
    configureEach {
        systemProperty("forge.logging.markers", "REGISTRIES")
        systemProperty("forge.logging.console.level", "debug")
        workingDirectory.set(layout.projectDirectory.dir("run/$name"))
        modSource(sourceSets.main.get())
    }

    listOf("client", "server", "gameTestServer").forEach { runName ->
        maybeCreate(runName).apply {
            systemProperty("neoforge.enabledGameTestNamespaces", modId)
            if (runName == "server") argument("--nogui")
        }
    }
    maybeCreate("data").apply {
        arguments.addAll(
            "--mod", modId, "--all",
            "--output", file("src/generated/resources").absolutePath,
            "--existing", file("src/main/resources").absolutePath
        )
    }
}

val localRuntime by configurations.getting
configurations.runtimeClasspath {
    extendsFrom(localRuntime)
}

dependencies {
    implementation("net.neoforged:neoforge:${prop("neo_version")}")
    implementation("thedarkcolour:kotlinforforge-neoforge:${prop("kff_version")}")

    implementation("com.simibubi.create:create-$minecraft:${prop("create_version")}:slim") {
        isTransitive = false
    }
    implementation("net.createmod.ponder:ponder-neoforge:${prop("ponder_version")}+mc$minecraft")
    compileOnly("dev.engine-room.flywheel:flywheel-neoforge-api-$minecraft:${prop("flywheel_version")}")
    runtimeOnly("dev.engine-room.flywheel:flywheel-neoforge-$minecraft:${prop("flywheel_version")}")
    implementation("com.tterrag.registrate:Registrate:${prop("registrate_version")}")

    compileOnly("mezz.jei:jei-$minecraft-neoforge-api:${prop("jei_version")}")
    localRuntime("mezz.jei:jei-$minecraft-neoforge:${prop("jei_version")}")
    val jade = "maven.modrinth:jade:${prop("jade_version")}"
    compileOnly(jade)
    localRuntime(jade)

    localRuntime("maven.modrinth:jade-addons-forge:${prop("jade_addons_version")}")
}

val modProperties = listOf(
    "minecraft_version_range", "neo_version", "loader_version_range",
    "mod_id", "mod_name", "mod_license", "mod_version"
).associateWith(::prop)

tasks.processResources {
    inputs.properties(modProperties)
    filesMatching("META-INF/neoforge.mods.toml") { expand(modProperties) }
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") { from(components["java"]) }
    }
    repositories { maven(layout.projectDirectory.dir("repo")) }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

idea.module {
    isDownloadSources = true
    isDownloadJavadoc = true
}
