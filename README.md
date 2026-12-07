<p align="center">
  <img
    src="https://github.com/Jojoaky/Substance/blob/mc/1.20.1-fabric/src/main/resources/assets/substance/icon.png?raw=true"
    width="200"
    style="image-rendering: pixelated;"
  />
</p>

<h1 align="center">Substance</h1>

**Substance** is a humorous Minecraft mod centered around fictional substances, questionable chemistry,
smokables, and items inspired by **Breaking Bad**.

Rather than simply adding consumable items, the mod gives them their own survival progression.
Ingredients can be **grown, found, traded, and processed** through multistep production chains.

When **Create** is installed, many of these processes gain additional recipes and
can be integrated into automated production lines. Vanilla dispensers loaded with Shears can also harvest
mature Large Herb, Tobacco, and Chili plants.

Substances can provide a variety of gameplay and visual effects, and many items interact with villagers,
loot, world generation, and other existing Minecraft systems.

> This mod is fictional and intended purely for entertainment.
> It does not encourage or promote real-life drug use or illegal substances.

## Quick Start

This branch targets **Minecraft 1.21.1 with NeoForge 21.1.251**. The Fabric 1.20.1 version remains on `master`.

1. Install Substance for the matching Minecraft version and mod loader.
2. Install [Yet Another Config Lib 3.8.2 for NeoForge 1.21.1](https://modrinth.com/mod/yacl/version/7TVdVtxF).
3. Optionally install [Create 6.0.10 for NeoForge 1.21.1](https://modrinth.com/mod/create/version/UjX6dr61).
   - Create adds additional processing recipes and allows many production chains to be automated.
4. Open the Substance creative tab to explore the available content or discover it naturally through survival progression.

For a more detailed overview of the mod's content and progression, see [docs/content.md](docs/content.md).
Alternatively, EMI, JEI, or REI can be used to view almost all relevant crafting and processing recipes.

Changes since 1.0.0 are listed in [the changelog](docs/CHANGELOG.md).

## Development and building

Use a Java 21 JDK and run `./gradlew build`. The built mod is in `build/libs/`.

Run `./gradlew runData` to refresh generated resources. Run `./gradlew runGameTestServer` for the Create configuration and `./gradlew -PwithoutCreate runGameTestServer` for the standalone configuration.

Use `./gradlew runClient -PrecipeViewer=emi` to try EMI. The `recipeViewer` property also accepts `jei`, `rei`, or `none`. Use `./gradlew copyDevMods` to copy the pinned Create, YACL, and EMI releases into `run/mods` for a standalone profile.

See the [NeoForge port notes and verification](docs/neoforge-port.md) for the source inventory, compatibility changes, and test coverage.

## Credits

Most of the code for **Substance** was developed by me, while **Zute** created most of the textures.

Substance's chemistry content is heavily inspired by [Create: Broken Bad](https://www.curseforge.com/minecraft/mc-mods/create-broken-bad), and its herbs are inspired by [Nirvana](https://www.curseforge.com/minecraft/mc-mods/nirvana).

Some sound effects are sourced from [Freesound](https://freesound.org/) and used under their respective Creative Commons licenses and legal tools. See [Third-party audio attributions](THIRD_PARTY_LICENSES.md) for individual credits and licensing information.

## Downloads & Source
- [Source code and issues](https://github.com/Jojoaky/Substance)
- [Modrinth](https://modrinth.com/project/EiAqNYtB)
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/substance-create-compatible)

## Licensing
- [License](LICENSE)
- [Third-party audio attributions](THIRD_PARTY_LICENSES.md)
