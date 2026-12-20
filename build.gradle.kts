import net.neoforged.moddevgradle.legacyforge.dsl.LegacyForgeExtension
import net.neoforged.moddevgradle.legacyforge.dsl.MixinExtension
import net.neoforged.moddevgradle.legacyforge.dsl.ObfuscationExtension
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.language.jvm.tasks.ProcessResources
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    idea
    `java-library`
    `maven-publish`
    id("org.jetbrains.kotlin.jvm") version "2.3.20"
    id("net.neoforged.moddev.legacyforge") version "2.0.91"
}

val modId = providers.gradleProperty("mod_id").get()
val minecraftVersionValue = providers.gradleProperty("minecraft_version").get()
val forgeVersionValue = providers.gradleProperty("forge_version").get()
version = providers.gradleProperty("mod_version").get()
group = providers.gradleProperty("mod_group_id").get()

base {
    archivesName.set(modId)
}

repositories {
    maven {
        url = uri("https://server.cjsah.net:1002/maven/releases")
        mavenContent { releasesOnly() }
        content { includeModule("com.y271727uy", "computatio") }
    }
    maven {
        url = uri("https://server.cjsah.net:1002/maven/snapshots")
        mavenContent { snapshotsOnly() }
        content { includeModule("com.y271727uy", "computatio") }
    }
    // Long-lived development mods are resolved from lib before any remote repository.
    flatDir {
        dirs("lib")
    }
    flatDir {
        dirs("mods")
    }
    // Plain (non-mod) Java libraries that are shipped inside our jar via jarJar.
    flatDir {
        dirs("libs")
    }
    mavenLocal()
    mavenCentral()
    maven {
        name = "JaredsMaven"
        url = uri("https://maven.blamejared.com/")
    }
    maven {
        name = "ModMaven"
        url = uri("https://modmaven.dev")
    }
    maven {
        name = "KotlinForForge"
        url = uri("https://thedarkcolour.github.io/KotlinForForge/")
    }
    exclusiveContent {
        forRepository {
            maven {
                name = "Modrinth"
                url = uri("https://api.modrinth.com/maven")
            }
        }
        filter { includeGroup("maven.modrinth") }
    }
    exclusiveContent {
        forRepository {
            maven { url = uri("https://maven.tterrag.com/") }
        }
        filter { includeGroup("com.tterrag.registrate") }
    }
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(17))
}

kotlin {
    jvmToolchain(17)
}

// Long-lived development dependencies. ModDevGradle remaps these before the
// Forge run, while the regular jar tasks never package them.
val libModFiles = listOf(
    file("lib/GlitchCore-forge-1.20.1-0.0.1.1.jar"),
    file("lib/SereneSeasons-forge-1.20.1-9.1.0.3.jar"),
    file("lib/sereneseasonsfix-1.20.2-1.1.1.0.jar"),
    file("lib/Jade-1.20.1-Forge-11.13.3.jar"),
    file("lib/jei-1.20.1-forge-15.20.0.129.jar"),
    file("lib/farmersdelight-1.20.1-1.2.9.jar"),
    file("lib/list-3.0.7.jar"),
    file("lib/kubejs-forge-2001.6.5-build.26.jar"),
    file("lib/CraftTweaker-forge-1.20.1-14.0.60.jar"),
    file("lib/forestry-1.20.1-2.11.1.jar"),
    file("lib/alexsmobs-1.22.9.jar"),
    file("lib/Patchouli-1.20.1-85-FORGE.jar"),
    file("lib/StellarView-1.20.1-0.5.3-Forge.jar"),
    file("lib/ldlib-forge-1.20.1-1.0.52.a.jar"),
    file("lib/letsdo-farm_and_charm-forge-1.0.14.jar"),
    file("lib/overweightfarming-1.20.1-2.1.0-forge.jar"),
    file("lib/ftb-library-forge-2001.2.13.jar"),
    file("lib/seasonhud-forge-1.20.1-2.0.11.jar"),
    file("lib/xaerominimap-forge-1.20.1-26.6.0.jar"),
    file("lib/xaeroworldmap-forge-1.20.1-1.47.0.jar"),
    file("lib/curios-forge-5.12.1+1.20.1.jar"),
    file("lib/geckolib-forge-1.20.1-4.8.2.jar"),
    file("lib/untitledduckmod-1.7.0-fix-forge-1.20.1.jar"),
    file("lib/crabbersdelight-1.20.1-1.2.3.jar"),

).filter(File::exists)
// Temporary test mods. Their coordinates are derived from each file name and
// resolved from this local directory, so adding a JAR requires no Gradle edits.
val testModFiles = fileTree(layout.projectDirectory.dir("mods")) {
    include("*.jar")
}

val testModInput = configurations.maybeCreate("testModInput").apply {
    isCanBeConsumed = false
}
val testModRuntime = extensions
    .getByType<ObfuscationExtension>()
    .createRemappingConfiguration(testModInput)

val libRuntime = configurations.maybeCreate("libRuntime")
configurations.named("runtimeClasspath") {
    extendsFrom(libRuntime)
    extendsFrom(testModInput)
}

val modLibRuntime = extensions
    .getByType<ObfuscationExtension>()
    .createRemappingConfiguration(libRuntime)

fun localModCoordinate(file: File): String {
    val stem = file.nameWithoutExtension
    val separator = stem.lastIndexOf('-')
    require(separator > 0) { "Local mod JAR must contain a name-version separator: ${file.name}" }
    return "local:${stem.substring(0, separator)}:${stem.substring(separator + 1)}"
}

val libModCoordinates = libModFiles.map(::localModCoordinate)

extensions.configure<LegacyForgeExtension> {
    version = "$minecraftVersionValue-$forgeVersionValue"

    parchment {
        mappingsVersion = providers.gradleProperty("parchment_mappings_version").get()
        minecraftVersion = providers.gradleProperty("parchment_minecraft_version").get()
    }

    runs {
        register("client") {
            client()
            systemProperty("mixin.env.remapRefMap", "true")
            systemProperty("forge.enabledGameTestNamespaces", modId)
        }
        register("server") {
            server()
            programArgument("--nogui")
            systemProperty("forge.enabledGameTestNamespaces", modId)
        }
        register("gameTestServer") {
            type = "gameTestServer"
            systemProperty("forge.enabledGameTestNamespaces", modId)
        }
        register("data") {
            data()
            programArguments.addAll(
                "--mod", modId,
                "--all",
                "--output", file("src/generated/resources/").absolutePath,
                "--existing", file("src/main/resources/").absolutePath
            )
        }

        configureEach {
            systemProperty("forge.logging.markers", "REGISTRIES")
            logLevel = org.slf4j.event.Level.DEBUG
        }
    }

    mods {
        create(modId) {
            sourceSet(sourceSets.main.get())
        }
    }
}

extensions.configure<MixinExtension> {
    config("farmerstales.mixin.json")
    add(sourceSets.main.get(), "farmerstales.refmap.json")
}

sourceSets.named("main") {
    resources.srcDir("src/generated/resources")
}

// Xaero ships its config API inside the minimap JAR. Reuse that local copy for
// compilation; neither optional integration JAR is included in our mod.
val xaeroMinimapApi = file("lib/xaerominimap-forge-1.20.1-26.6.0.jar")
val extractXaeroLibApi = tasks.register<Sync>("extractXaeroLibApi") {
    from(zipTree(xaeroMinimapApi)) {
        include("META-INF/jarjar/*.jar")
    }
    into(layout.buildDirectory.dir("xaeroLibApi"))
}

dependencies {
    jarJar(modApi(libs.registrate.get())!!)

    // Forge userdev needs plain libraries on its legacy classpath.
    val computatio = "com.y271727uy:computatio:0.1.5"
    jarJar(implementation(computatio)!!)
    add("additionalRuntimeClasspath", computatio) { isTransitive = false }

    modImplementation("thedarkcolour:kotlinforforge:4.12.0")
    annotationProcessor("org.spongepowered:mixin:0.8.5:processor")
    compileOnly("io.github.llamalad7:mixinextras-common:0.5.0")
    annotationProcessor("io.github.llamalad7:mixinextras-common:0.5.0")

    libModCoordinates.forEach { add(modLibRuntime.name, it) }
    testModFiles.files
        .map(::localModCoordinate)
        .forEach { add(testModRuntime.name, it) }

    // Optional API jars are compile-time only; the actual mods stay development-only.
    // GlitchCore is a hard dependency of Serene Seasons: its SeasonChangedEvent
    // extends glitchcore.event.Event and is dispatched through glitchcore.event.EventManager.
    add("compileOnly", files("lib/GlitchCore-forge-1.20.1-0.0.1.1.jar"))
    add("compileOnly", files("lib/Jade-1.20.1-Forge-11.13.3.jar"))
    add("compileOnly", files("lib/jei-1.20.1-forge-15.20.0.129.jar"))
    add("compileOnly", files("lib/ldlib-forge-1.20.1-1.0.52.a.jar"))
    add("compileOnly", files("lib/SereneSeasons-forge-1.20.1-9.1.0.3.jar"))
    add("compileOnly", files("lib/kubejs-forge-2001.6.5-build.26.jar"))
    add("compileOnly", files("lib/CraftTweaker-forge-1.20.1-14.0.60.jar"))
    add("compileOnly", files("lib/StellarView-1.20.1-0.5.3-Forge.jar"))
    add("compileOnly", files("lib/forestry-1.20.1-2.11.1.jar"))
    add("compileOnly", files("lib/curios-forge-5.12.1+1.20.1.jar"))
    add("compileOnly", files("lib/overweightfarming-1.20.1-2.1.0-forge.jar"))
    // Photon: compile-time reference only. Deliberately absent from libModFiles,
    // so it is never loaded into the development client run.
    // modCompileOnly remaps Photon's SRG names for compilation only; still not on the runtime classpath.
    add("modCompileOnly", localModCoordinate(file("lib/photon-forge-1.20.1-1.1.17.jar")))
    add("compileOnly", files(xaeroMinimapApi))
    add("compileOnly", files(fileTree(layout.buildDirectory.dir("xaeroLibApi")) {
        include("**/*.jar")
    }).builtBy(extractXaeroLibApi))

}

val generateModMetadata = tasks.register<ProcessResources>("generateModMetadata") {
    val replaceProperties = mapOf(
        "minecraft_version" to providers.gradleProperty("minecraft_version").get(),
        "minecraft_version_range" to providers.gradleProperty("minecraft_version_range").get(),
        "forge_version" to providers.gradleProperty("forge_version").get(),
        "forge_version_range" to providers.gradleProperty("forge_version_range").get(),
        "loader_version_range" to providers.gradleProperty("loader_version_range").get(),
        "mod_id" to modId,
        "mod_name" to providers.gradleProperty("mod_name").get(),
        "mod_license" to providers.gradleProperty("mod_license").get(),
        "mod_version" to providers.gradleProperty("mod_version").get(),
        "mod_authors" to providers.gradleProperty("mod_authors").get(),
        "mod_description" to providers.gradleProperty("mod_description").get()
    )

    inputs.properties(replaceProperties)
    expand(replaceProperties)
    from("src/main/templates")
    into(layout.buildDirectory.dir("generated/sources/modMetadata"))
}

sourceSets.named("main") {
    resources.srcDir(generateModMetadata)
}

extensions.configure<LegacyForgeExtension> {
    ideSyncTask(generateModMetadata)
}

tasks.jar {
    from("COPYING", "COPYING.LESSER", "Additional Attributio.txt")
    manifest.attributes("MixinConfigs" to "farmerstales.mixin.json")
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions.jvmTarget.set(JvmTarget.JVM_17)
}

publishing {
    publications {
        create<MavenPublication>("mavenJava") {
            from(components["java"])
        }
    }
    repositories {
        maven { url = uri(layout.projectDirectory.dir("repo")) }
    }
}

idea {
    module {
        isDownloadSources = true
        isDownloadJavadoc = true
    }
}
