# RemoveBlockOutline

RemoveBlockOutline is a client-side Fabric mod. It hides the outline that Minecraft draws around the block you look at.

![Screenshot with the block outline hidden](https://i.imgur.com/jTeW1nQ.jpg)
![Screenshot with the block outline shown](https://i.imgur.com/znVbxXC.jpg)

The idea comes from [Remove Mouseover Highlight Mod](https://www.curseforge.com/minecraft/mc-mods/remove-mouseover-highlight). That mod is for Forge, and this mod is for Fabric.

## Download

- [Modrinth](https://modrinth.com/mod/removeblockoutline)
- [GitHub Releases](https://github.com/xzeldon/RemoveBlockOutline/releases)

Each Minecraft version has its own jar. Download the jar that matches your game version.

Requirements:

- [Fabric Loader](https://fabricmc.net/use/installer/) (Quilt also works)
- [Fabric API](https://modrinth.com/mod/fabric-api)
- Minecraft 1.21.1 to 1.21.11, 26.1, 26.1.1, 26.1.2, 26.2, 26.3 or 26.4

Put the jar in the `mods` folder.

## Use

The outline is hidden by default. Press the grave key (`` ` ``, under Esc) to show or hide it.

To change the key, open Options > Controls > Key Binds.

The mod keeps your choice in `config/removeblockoutline.properties`:

```properties
enableBlockOutline=true
```

Set `enableBlockOutline` to `true` to show the outline and to `false` to hide it.

## Build the mod

Use any JDK 17 or later to start the Gradle wrapper. You do not need to set up another JDK. Gradle runs on JDK 25. It downloads JDK 25 and the Java 21 toolchain for 1.21.x into `~/.gradle/jdks`. The file `gradle/gradle-daemon-jvm.properties` sets this.

| Task | Command |
|---|---|
| Build all versions | `./gradlew build` |
| Build one version | `./gradlew :1.21.1:build` |
| Run the game | `./gradlew :1.21.1:runClient` |

The jars are in `versions/<version>/build/libs/`.

### Stonecutter

The build uses [Stonecutter](https://stonecutter.kikugie.dev/) to support many Minecraft versions from one source tree. The `src/` folder holds the code for the version in `vcsVersion` (`settings.gradle.kts`), which is now 26.4. Code that differs between versions uses `//? if` comments.

To edit the code for another version in your IDE, make that version active:

```
./gradlew "Set active project to 1.21.1"
```

Before you commit, restore the committed version. Do not commit the switch.

```
./gradlew "Reset active project"
```

## Commits

Use [Conventional Commits](https://www.conventionalcommits.org/). The release notes include these types:

- `feat` (Added)
- `fix` (Fixed)
- `refactor`, `build` and `perf` (Changed)

Other types are not in the release notes.

## Release a version

1. Set `mod_version` in `gradle.properties`.
2. Commit and push.
3. Push a signed tag `vX.Y.Z` that matches `mod_version`.

The `release` workflow then does these steps:

1. It checks that the tag matches `mod_version`.
2. It writes the release notes with git-cliff.
3. It publishes each Minecraft version to Modrinth.
4. It creates the GitHub release with the jars.

The workflow needs the repository secret `MODRINTH_TOKEN`. Create it as a Modrinth personal access token with the "Create versions" scope.

## Add a Minecraft version

1. Add the version to `versions(...)` in `settings.gradle.kts`.
2. Add a section with its Fabric API and minimum Fabric Loader versions to `stonecutter.properties.toml`.
3. If the Minecraft API changed, add `//? if` code.
4. Commit.
5. In GitHub, open Actions > release > Run workflow.
6. Enter the new version in `minecraft_versions`.

The `dry_run` option is on by default, so the first run uploads nothing. Clear it to publish. The workflow always skips versions that already exist on Modrinth.

## License

[MIT](LICENSE)
