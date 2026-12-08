import com.github.jengelman.gradle.plugins.shadow.tasks.ShadowJar
import io.papermc.paperweight.userdev.PaperweightUserDependenciesExtension
import org.gradle.accessors.dm.LibrariesForLibs
import org.gradle.api.JavaVersion
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.api.file.DuplicatesStrategy
import org.gradle.api.plugins.BasePluginExtension
import org.gradle.api.plugins.JavaPluginExtension
import org.gradle.api.tasks.compile.JavaCompile
import org.gradle.jvm.toolchain.JavaLanguageVersion
import org.gradle.jvm.toolchain.JavaToolchainService
import org.gradle.kotlin.dsl.*
import org.gradle.language.jvm.tasks.ProcessResources
import xyz.jpenilla.runpaper.task.RunServer

class CommonPaperPlugin : Plugin<Project> {
    override fun apply(target: Project) {
        target.configure()
    }
}

const val JAVA_VERSION = 21

private fun Project.configure() {
    val mavenGroup = property("maven_group").toString()
    val pluginVersion = property("plugin_version").toString();

    group = mavenGroup
    version = "paper-$pluginVersion"

    repositories {
        mavenCentral()
        mavenLocal()
        maven("https://repo.papermc.io/repository/maven-public/")
    }

    // Apply common plugins
    pluginManager.apply("java")
    pluginManager.apply("com.gradleup.shadow")
    pluginManager.apply("xyz.jpenilla.run-paper")
    pluginManager.apply("me.modmuss50.mod-publish-plugin")
    pluginManager.apply("io.papermc.paperweight.userdev")

    val libs = the<LibrariesForLibs>()

    dependencies {
        extensions.configure<PaperweightUserDependenciesExtension>{
            paperDevBundle(libs.paper.api.map { it.version!! })
        }
        "compileOnly"(libs.annotations)
        "implementation"(project(":common:paper"))
    }

    extensions.configure<BasePluginExtension> {
        archivesName.set(property("archives_base_name").toString())

        tasks.named("build") {
            dependsOn(tasks.named("shadowJar"))
        }
    }

    // Set up server runner
    val javaToolchains = extensions.getByType<JavaToolchainService>()
    tasks.named<RunServer>("runServer") {
        dependsOn(tasks.named("build"))
        minecraftVersion("26.3")
        javaLauncher.set(javaToolchains.launcherFor {
            languageVersion.set(JavaLanguageVersion.of(25))
        })
    }

    extensions.configure<JavaPluginExtension> {
        withSourcesJar()
        sourceCompatibility = JavaVersion.toVersion(JAVA_VERSION)
        targetCompatibility = JavaVersion.toVersion(JAVA_VERSION)
        toolchain.languageVersion.set(JavaLanguageVersion.of(JAVA_VERSION))
    }

    tasks.withType<JavaCompile> {
        options.encoding = "UTF-8"
        options.release.set(JAVA_VERSION)
    }

    tasks.named<ProcessResources>("processResources") {
        val props = mapOf(
            "version" to pluginVersion,
        )
        inputs.properties(props)
        filesMatching("plugin.yml") {
            expand(props)
        }
    }

    tasks.named<ShadowJar>("shadowJar") {
        archiveClassifier.set("")
        // Merge META-INF/services files from dependencies into the shaded jar
        // Needed for Configured
        mergeServiceFiles()

        duplicatesStrategy = DuplicatesStrategy.INCLUDE
        enableAutoRelocation.set(true)

        // Relocate shadowed dependencies to "<maven_group>.<relocation_namespace>.shadow"
        val relocationNamespace = project.property("relocation_namespace").toString()
        relocationPrefix.set("$mavenGroup.$relocationNamespace.shadow")

        // Don't relocate these dependencies, as they are already shaded in Paper
        fun dontRelocate(dep: String, pkg: String) {
            val group = dep.substringBeforeLast(":")
            relocate(group, group)
            dependencies {
                exclude(dependency(dep))
            }
        }

        dontRelocate("com.google.code.gson:gson", "com.google.gson")
        dontRelocate("org.yaml:snakeyaml", "org.yaml.snakeyaml")
    }
}