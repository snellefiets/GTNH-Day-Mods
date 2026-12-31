plugins {
    id("net.fabricmc.fabric-loom") version "1.20.2"
    id("com.diffplug.spotless") version "8.10.2"
}

val modId: String by project
val modName: String by project
val modVersion: String by project
val modGroup: String by project
val minecraftVersion: String by project
val loaderVersion: String by project

group = modGroup
version = modVersion
base.archivesName = modId

loom {
    // Whatever draws or listens to the mouse stays out of reach for the code a server runs
    splitEnvironmentSourceSets()
    mods.register(modId) {
        sourceSet(sourceSets["main"])
        sourceSet(sourceSets["client"])
    }
}

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    // The only thing a player needs beside Minecraft. The mod does not use Fabric API
    implementation("net.fabricmc:fabric-loader:$loaderVersion")

    testImplementation(platform("org.junit:junit-bom:5.14.1"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

// Drives the game while we test it. A mod of its own, so that nothing of it gets into ours
val gametest: SourceSet by sourceSets.creating {
    val client = sourceSets["client"]
    compileClasspath += client.output + client.compileClasspath
}

tasks.register<Jar>("gametestJar") {
    archiveClassifier = "gametest"
    from(gametest.output)
}

java {
    toolchain.languageVersion = JavaLanguageVersion.of(25)
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 25
}

// The same format as in the version for GTNH, because most files are in both
spotless {
    java {
        target("src/*/java/**/*.java")
        toggleOffOn()
        importOrder("java", "javax", "net", "org", "com")
        removeUnusedImports()
        eclipse().configFile("gradle/spotless.eclipseformat.xml")
    }
}

tasks.test {
    useJUnitPlatform()
}

tasks.processResources {
    val values = mapOf(
        "modId" to modId, "modName" to modName, "modVersion" to modVersion,
        "minecraftVersion" to minecraftVersion, "loaderVersion" to loaderVersion,
    )
    inputs.properties(values)
    filesMatching("fabric.mod.json") { expand(values) }
}
