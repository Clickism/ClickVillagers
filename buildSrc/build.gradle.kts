plugins {
    `kotlin-dsl`
}

repositories {
    gradlePluginPortal()
    mavenCentral()
}

// Helper to turn a plugin alias from libs.versions.toml into a plugin dependency
fun pluginDep(plugin: Provider<PluginDependency>) = plugin.map {
    "${it.pluginId}:${it.pluginId}.gradle.plugin:${it.version}"
}

dependencies {
    implementation(pluginDep(libs.plugins.shadow))
    implementation(pluginDep(libs.plugins.run.paper))
    implementation(pluginDep(libs.plugins.mod.publish))
    implementation(pluginDep(libs.plugins.paperweight.userdev))

    implementation(files(libs.javaClass.superclass.protectionDomain.codeSource.location))
}

gradlePlugin {
    plugins {
        register("common-paper") {
            id = "common-paper"
            implementationClass = "CommonPaperPlugin"
        }
    }
}