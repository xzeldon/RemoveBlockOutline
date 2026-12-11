import groovy.json.JsonOutput
import groovy.json.JsonSlurper

plugins {
    id("dev.kikugie.loom-back-compat")
    id("com.modrinth.minotaur")
}

val modId = sc.properties["mod.id"]
val modVersion = providers.gradleProperty("mod_version").get()
val minecraftVersion = sc.current.version

version = "$modVersion+$minecraftVersion"
base.archivesName = modId

val requiredJava: JavaVersion = when {
    sc.current.parsed >= "26.1" -> JavaVersion.VERSION_25
    else -> JavaVersion.VERSION_21
}

// Must match the Stonecutter condition in RemoveBlockOutlineMixin
val outlineMixin = sc.current.version == "1.21.9"

dependencies {
    minecraft("com.mojang:minecraft:$minecraftVersion")
    loomx.applyMojangMappings()

    // loom-back-compat maps the mod* configurations on 26.1+
    modImplementation("net.fabricmc:fabric-loader:${sc.properties["deps.fabric_loader"]}")
    modImplementation("net.fabricmc.fabric-api:fabric-api:${sc.properties["deps.fabric_api"]}")

    testImplementation("net.fabricmc:fabric-loader-junit:${sc.properties["deps.fabric_loader"]}")
}

java {
    withSourcesJar()
    targetCompatibility = requiredJava
    sourceCompatibility = requiredJava

    toolchain {
        languageVersion = JavaLanguageVersion.of(requiredJava.majorVersion)
    }
}

tasks {
    test {
        useJUnitPlatform()
    }

    processResources {
        val props = mapOf(
            "version" to project.version.toString(),
            "minecraft" to minecraftVersion,
            "java" to requiredJava.majorVersion,
            "loader" to sc.properties["deps.min_fabric_loader"],
        )
        inputs.properties(props)
        filesMatching("fabric.mod.json") { expand(props) }

        val mixinConfig = "$modId.mixins.json"
        inputs.property("outline_mixin", outlineMixin)
        if (outlineMixin) {
            val modJson = destinationDir.resolve("fabric.mod.json")
            doLast {
                @Suppress("UNCHECKED_CAST")
                val json = JsonSlurper().parse(modJson) as MutableMap<String, Any>
                json["mixins"] = listOf(mixinConfig)
                modJson.writeText(JsonOutput.prettyPrint(JsonOutput.toJson(json)))
            }
        } else {
            exclude(mixinConfig)
        }
    }

    withType<Jar> {
        val name = modId
        inputs.property("mod_id", name)
        from(rootProject.file("LICENSE")) { rename { "${it}_$name" } }
    }
}

val modrinthDryRun = providers.gradleProperty("modrinth_dry_run").map { it == "true" }.orElse(false)

modrinth {
    // Minotaur builds its API client from the token even in debug mode
    token = providers.environmentVariable("MODRINTH_TOKEN").orElse(modrinthDryRun.map { dryRun ->
        if (dryRun) "" else throw GradleException("Set the MODRINTH_TOKEN environment variable to publish to Modrinth.")
    })
    projectId = modId
    versionNumber = project.version.toString()
    versionName = "$modVersion for $minecraftVersion"
    versionType = "release"
    uploadFile.set(loomx.modJar)
    gameVersions.set(listOf(minecraftVersion))
    loaders.set(listOf("fabric", "quilt"))
    dependencies {
        required.project("fabric-api")
    }
    changelog = providers.gradleProperty("changelog_file").map { path ->
        val file = rootProject.file(path)
        if (!file.isFile) throw GradleException("Changelog file '$file' from -Pchangelog_file does not exist.")
        file.readText()
    }.orElse(providers.provider {
        throw GradleException("Set -Pchangelog_file=<path to the release notes> to publish to Modrinth.")
    })
    debugMode = modrinthDryRun
}

tasks.named("modrinth") {
    notCompatibleWithConfigurationCache("Minotaur 2.10.0 reads the project at execution time")
}
