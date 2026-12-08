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

Substance 1.0.2 is available for [**Minecraft 1.20.1 (Fabric)**](https://www.curseforge.com/minecraft/mc-mods/substance-create-compatible/files/10115474) and [**Minecraft 1.21.1 (NeoForge)**](https://www.curseforge.com/minecraft/mc-mods/substance-create-compatible/files/10115528).
Use the file for your Minecraft version and mod loader. For NeoForge setup, see the [NeoForge Quick Start](https://github.com/Jojoaky/Substance/blob/mc/1.21.1-neoforge/README.md#quick-start).

### Fabric setup

1. Install the Fabric build of Substance.
2. Install [Yet Another Config Lib (YACL)](https://modrinth.com/mod/yacl), 
   which is required by the mod's configuration
3. Optionally install [**Create Fabric**](https://modrinth.com/mod/create-fabric).
   - Create adds additional processing recipes and allows many production chains to be automated.
4. Open the Substance creative tab to explore the available content or discover it naturally through survival progression.

For a more detailed overview of the mod's content and progression, see [docs/content.md](docs/content.md).
Alternatively, EMI, JEI, or REI can be used to view almost all relevant crafting and processing recipes.

See the [repository changelog](docs/CHANGELOG.md) for earlier changes and the CurseForge download pages above for the 1.0.2 release notes.

## Development and building

Substance targets Java 17.
Build the project with: ```./gradlew build```

Build artifacts are written to: `build/libs/`

Generated resources can be refreshed using the Gradle datagen run configuration.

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
