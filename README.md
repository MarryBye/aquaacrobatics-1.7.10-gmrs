# Aqua Acrobatics

Modern water movement and ocean content for Minecraft 1.7.10 on the GT New Horizons stack.

Swimming, sprint-swimming, crawling, and bubble columns behave like 1.13 and later: the player has a swimming pose, water physics and drag follow the modern values, and the water fog, colors, and air meter match the modern client. The mod is built on early mixins that are selected by the mods that are actually loaded, so AE2, Galacticraft, Et Futurum Requiem, Hats, Morph, and OptiFine integration stays optional.

## Ocean content

The update adds the modern ocean set to 1.7.10 world generation:

- warm, lukewarm, cold, and frozen oceans with deep variants;
- coral blocks, coral plants, and coral fans, plus sea pickles, seagrass, and kelp;
- prismarine, dark prismarine, prismarine bricks, sea lanterns, sponges, dried kelp blocks, and magma blocks;
- ocean monuments with guardians and elder guardians, ocean ruins, and buried treasure chests;
- cod, salmon, tropical fish, pufferfish, drowned, guardians, tridents, nautilus shells, hearts of the sea, and conduits;
- working bubble columns from magma blocks and soul sand.

All textures and entity models are adapted from the Minecraft 26.4 assets and the original sources. Every feature has a
server-side config option, and the in-game config screen exposes them under Ocean and Fluid Logging.

## Fluid logging

Supported blocks can hold water without leaving an air pocket. Chests, doors, fences, fence gates, slabs, stairs, iron
bars, enchanting tables, lecterns from our mods, and blocks added through the config list are waterlogged by flowing
water or by placement in water. The water is rendered inside the block, counts as water for entity movement, and
hydrates farmland like a water source. Breaking a waterlogged block releases the water.

The built-in list can be extended with registry names in the Fluid Logging category of the config screen.

## Requirements

Aqua Acrobatics runs on Minecraft 1.7.10 with Forge 10.13.4.1614 and the GT New Horizons runtime stack. Every entry
below is mandatory: the mod does not work without it.

| Dependency | Minimum version | Manual download |
| --- | --- | --- |
| Minecraft Forge | 10.13.4.1614 | [Forge 1.7.10 downloads](https://files.minecraftforge.net/net/minecraftforge/forge/index_1.7.10.html) |
| lwjgl3ify | 3.1.1 | [Modrinth](https://modrinth.com/mod/lwjgl3ify) |
| UniMixins | 0.3.2-all | [Modrinth](https://modrinth.com/mod/unimixins) |
| GTNHLib | 0.12.17 | [Modrinth](https://modrinth.com/mod/gtnhlib) |
| Hodgepodge | 2.8.23 | [Modrinth](https://modrinth.com/mod/hodgepodge) |
| Angelica | 2.2.52 | [Modrinth](https://modrinth.com/mod/angelica) |
| Config UI | 1.3.0 | [GitHub releases](https://github.com/MarryBye/ConfigUI-1.7.10-GMRS/releases) |

lwjgl3ify provides the Java 25 runtime and UniMixins provides Mixin; neither can be skipped. Config UI is our own
library, so download the release jar rather than adding it as a Gradle dependency.

Optional: Applied Energistics 2, Galacticraft, Et Futurum Requiem, Hats, Morph, Not Enough Items, OptiFine.

## Installation

### From a release

1. Download `AquaAcrobatics-<version>-1.7.10-GMRS.jar` from
   [Releases](https://github.com/MarryBye/AquaAcrobatics-1.7.10-GMRS/releases). The plain jar is the playable one; the
   `-dev` and `-sources` jars are not.
2. Put it in the `mods/` folder of the instance.
3. Add every dependency from the table above to the same `mods/` folder.
4. Start the game with Forge 1.7.10.

### From source

1. Install JDK 25. The build pins it in `.java-version` and `gradle/gradle-daemon-jvm.properties`.
2. Build the mod:

   ```bash
   ./gradlew build
   ```

3. The playable jar is written to `build/libs/` as `AquaAcrobatics-<version>-1.7.10-GMRS.jar`. Gradle resolves the
   dependencies from `dependencies.gradle`; assets are part of the repository, so the build downloads nothing else.
   Do not place dependency jars in `libs/`.
4. `./gradlew runClient` starts a development client with the dependencies already on the classpath.

## Licence

Backport of Aqua Acrobatics by Fuzs. The original licence and attribution are kept in `LICENSE` and in the source headers.
