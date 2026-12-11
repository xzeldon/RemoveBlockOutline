plugins {
    id("com.modrinth.minotaur") version "2.10.0" apply false
}

stonecutter active "26.4"

tasks.register("printMinecraftVersions") {
    group = "help"
    description = "Prints the supported Minecraft versions on one line, separated by spaces."

    val versions = stonecutter.versions.map { it.version }
    doLast { println(versions.joinToString(" ")) }
}
