# NeoForge 1.21.1 port plan

Compares `master` (Fabric 1.20.1, `fea1e1d`) with `mc/1.21.1-neoforge`. Updated 2026-10-25 after the port.

Status: ✅ ported, ⚠️ ported with a known gap, ❌ missing.

## Build and tooling

| Feature | Status | Notes |
|---|---|---|
| Gradle build (ModDevGradle 2.0.147, NeoForge 21.1.251) | ✅ | `jar` no longer breaks the configuration cache. |
| JUnit tests | ✅ | `neoForge.unitTest` enabled; 36 tests. |
| Game tests | ✅ | `gradlew runGameTestServer` boots a server and runs 6 data-loading tests. |
| Data generation | ✅ | `gradlew runData`; runs in `run/data` so jars in `run/mods` don't load. |
| Conditional Create mixin | ✅ | `SubstanceMixinPlugin`. |

## Content and registration

| Feature | Status | Notes |
|---|---|---|
| Items, blocks, crops, trays, flasks, chemical fluids, creative tab | ✅ | |
| Effects | ✅ | |
| Potions and brewing | ✅ | `ModPotions`, `RegisterBrewingRecipesEvent`. |
| Surge elytra/Keen mining (`PlayerMixin`) | ✅ | Registered; `LocalPlayerMixin` lets the NeoForge client take off with Surge, and Surge refreshes its speed bonus when the server config reloads. |
| Dispenser shears harvesting | ✅ | Now registered. |
| Other dispenser behaviours | ✅ | |
| Villager ephedra farming | ✅ | |
| Pipes | ✅ | |
| Flask fluid handling | ✅ | `FlaskFluidHandler`. |
| Sounds and ambient trip sounds | ✅ | `ModSounds`, files moved to `sounds/effects`. |
| Welcome message | ✅ | NeoForge attachment type. |
| Mob equipment data format | ✅ | Uses the vanilla `minecraft:equipment` loot type instead of master's `substance:equipment`. |

## Data

| Feature | Status | Notes |
|---|---|---|
| Recipes (crafting, cooking, Create) | ✅ | Recipe datagen ported; same 55 recipes as master. Create recipes are written as Create 6 JSON with a `mod_loaded` condition. |
| Loot patches | ✅ | `LootTableLoadEvent` plus loot accessor mixins for weighted entries. |
| Villager and wandering trader trades | ✅ | `VillagerTradesEvent`, `WandererTradesEvent`. |
| Advancements | ✅ | Moved to `advancement/`, 1.21 icon and component predicates. |
| Loot tables, tags | ✅ | Singular 1.21 folder names. |
| Fluid blockstates | ✅ | |
| Furnace fuels | ✅ | NeoForge data map. |
| Compost values | ✅ | NeoForge `compostables` data map (missed in the first pass). |
| Create potato cannon ammo | ✅ | Format matches Create 6. |
| Programmer Art pack | ✅ | `AddPackFindersEvent`. |
| Translations | ✅ | `en_us` and `de_de` cover config and world interactions. |

## Configuration

| Feature | Status | Notes |
|---|---|---|
| Gameplay and client settings | ✅ | `ModConfigSpec`; server config syncs automatically. |
| Config screen | ✅ | NeoForge `ConfigurationScreen`. |

## Client

| Feature | Status | Notes |
|---|---|---|
| Render layers, colours, fluid textures | ✅ | |
| Pipe and smokable item models | ✅ | |
| Smoking animations and mob poses | ✅ | |
| Post-processing shaders | ✅ | |
| Trip visuals | ✅ | |
| Audio processing and ambient sounds | ✅ | `SoundEngineMixin`, `ChannelMixin`. |
| JEI / REI / EMI world interactions | ⚠️ | Compiles against each API; not yet checked in a client with the viewers installed. |

## Not verified

Client-side features (shaders, trip visuals, audio, item renderers, recipe viewers) compile and their mixins are registered, but they have not been run in a game client during this port.
