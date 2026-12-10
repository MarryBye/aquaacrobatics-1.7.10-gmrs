# Aqua Acrobatics

Modern water movement for Minecraft 1.7.10 on the GT New Horizons stack.

Swimming, sprint-swimming, crawling, and bubble columns behave like 1.13 and later: the player has a swimming pose, water physics and drag follow the modern values, and the water fog, colors, and air meter match the modern client. The mod is built on early mixins that are selected by the mods that are actually loaded, so AE2, Galacticraft, Et Futurum Requiem, Hats, Morph, and OptiFine integration stays optional.

## Build

```bash
./gradlew build
```

The jar is written to `build/libs/`. Dependencies are declared in `dependencies.gradle`.

## Requirements

- Minecraft 1.7.10, Forge 10.13.4.1614
- lwjgl3ify, UniMixins, GTNHLib, Hodgepodge, Angelica

## Licence

Backport of Aqua Acrobatics by Fuzs. The original licence and attribution are kept in `LICENSE` and in the source headers.
