
plugins {
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT"
    id("me.modmuss50.mod-publish-plugin") version "2.2.0"
}

val modVersion = property("mod.version").toString()
val minecraftVersion = stonecutter.current.project.substringBeforeLast('-')
val loader = stonecutter.current.project.substringAfterLast('-').substringBeforeLast('+')

version = "$modVersion+$minecraftVersion-$loader"
group = project.property("maven_group").toString()

base {
    archivesName.set(property("archives_base_name").toString())
}

repositories {
    maven("https://maven.nucleoid.xyz")
    mavenLocal()
}

val configuredVersion = "0.4"

dependencies {
    // Fabric
    minecraft("com.mojang:minecraft:$minecraftVersion")
    implementation("net.fabricmc:fabric-loader:${property("deps.fabric_loader")}")
    implementation("net.fabricmc.fabric-api:fabric-api:${property("deps.fabric_api")}")
    // GUI Library
    implementation(include("${property("deps.gui_library")}")!!)
    // Update Checker
    implementation(include("de.clickism:modrinth-update-checker:1.0")!!)
    // Configured
    implementation(include("de.clickism:configured-core:${configuredVersion}")!!)
    implementation(include("de.clickism:configured-yaml:${configuredVersion}")!!)
    implementation(include("de.clickism:configured-json:${configuredVersion}")!!)
    implementation(include("de.clickism:configured-command-adapter:${configuredVersion}+${property("deps.configured_command_adapter")}")!!)
    // Configured Dependency
    implementation(include("org.yaml:snakeyaml:2.0")!!)
}

val awPath = "26.1.clickvillagers.accesswidener"

tasks.processResources {
    val props = mapOf(
        "mod_version" to version,
        "minecraft_version" to project.property("mod.minecraft_version"),
        "fabric_loader_version" to project.property("deps.fabric_loader"),
        "access_widener_path" to awPath
    )
    filesMatching("fabric.mod.json") {
        expand(props)
    }
    inputs.properties(props)
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
    sourceCompatibility = JavaVersion.VERSION_25
    targetCompatibility = JavaVersion.VERSION_25
}

tasks.jar {
    from("LICENSE") {
        rename { "${it}_${project.base.archivesName.get()}" }
    }
}

publishMods {
    displayName.set("ClickVillagers ${property("mod.version")} for Fabric")
    file.set(tasks.jar.get().archiveFile)
    version.set(project.version.toString())
    changelog.set(rootProject.file("mod/CHANGELOG.md").readText())
    type.set(STABLE)
    modLoaders.add("fabric")
    val mcVersions = property("mod.publishing_target_minecraft_versions").toString().split(',')
    modrinth {
        accessToken.set(System.getenv("MODRINTH_TOKEN"))
        projectId.set("BITzwT7B")
        requires("fabric-api")
        minecraftVersions.addAll(mcVersions)
        environment.set(SERVER_ONLY)
    }
    curseforge {
        accessToken.set(System.getenv("CURSEFORGE_TOKEN"))
        projectId.set("1162587")
        client.set(false)
        server.set(true)
        requires("fabric-api")
        minecraftVersions.addAll(mcVersions)
    }
    github {
        tagName.set("${property("mod.version")}-$loader")
        allowEmptyFiles.set(true)
        displayName.set("${property("mod.version")} ($loader)")
        accessToken.set(System.getenv("GITHUB_TOKEN"))
        repository.set("Clickism/ClickVillagers")
        changelog.set(rootProject.file("mod/CHANGELOG.md").readText())
        commitish = "master"
    }
}

loom {
    this.accessWidenerPath.set(rootProject.file("mod/src/main/resources/${awPath}"))
    runConfigs.all {
        ideConfigGenerated(true)
        runDir = "../../run"
    }
}