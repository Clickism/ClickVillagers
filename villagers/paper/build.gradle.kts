plugins {
    id("common-paper")
}

dependencies {
    implementation(libs.click.gui)
}

publishMods {
    file.set(tasks.shadowJar.get().archiveFile)

    val pluginVersion = property("plugin_version").toString()
    displayName.set("ClickVillagers $pluginVersion for Paper")
    version.set(project.version.toString())
    changelog.set(file("CHANGELOG.md").readText())

    type.set(STABLE)
    modLoaders.add("paper")
    modLoaders.add("purpur")
    modLoaders.add("folia")
    val mcVersionStart = "1.21"
    val mcVersionEnd = "26.3"
    modrinth {
        accessToken.set(System.getenv("MODRINTH_TOKEN"))
        projectId.set("BITzwT7B")
        minecraftVersionRange {
            start = mcVersionStart
            end = mcVersionEnd
        }
    }
    github {
        displayName.set("$pluginVersion (Paper)")
        accessToken.set(System.getenv("GITHUB_TOKEN"))
        repository.set("Clickism/ClickVillagers")
        commitish.set("master")
    }
}