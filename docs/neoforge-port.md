# NeoForge 1.21.1 port

The behavioral baseline is Fabric `master` at `fea1e1d`. The initial port followed that source and its assets. After it compiled and generated data, independent reviews compared gameplay, client code, and data against `master`, then checked `mc/1.21.1-neoforge-old` at `1bd657c` for migration fixes.

## Plan and source tracker

1. Inventory Java, mixins, data generators, registries, resource packs, optional integrations, and config on `master`.
2. Set up Java 21 and ModDevGradle with NeoForge 21.1.251. Pin Create 6.0.10, YACL 3.8.2, EMI 1.1.24, JEI 19.57.0.445, and REI 16.0.799.
3. Keep the existing unit tests and add GameTests for behavior exposed to the new loader and Minecraft APIs.
4. Port registry and lifecycle hooks, data codecs, networking, containers, and client hooks. Compare generated data and static resources by registry ID and content.
5. Review the current implementation against both baselines and verify builds, automated tests, data generation, and runtime loading.

The [source ledger](neoforge-port-source.tsv) lists all 190 Java files on `master`, their original method and constructor declarations, and the destination of retired classes. A number after a method name gives its parameter count. The table below records behavior and verification by subsystem. A source comparison covers code paths that need manual playtesting.

| Area | Behavior carried forward | Verification |
|---|---|---|
| Bootstrap, registries, creative tab | Registry paths, names, item properties, tab entries and ordering, bucket and flask tints, dispenser dispatch | Registration GameTests and client load |
| Config and welcome | YACL controls, `substance.json` settings and defaults, server gameplay snapshot, local visual and audio settings, delayed welcome attachment | Config codec unit test, client and server load, integrated join |
| Consumables and pipes | Smoke and sniff timing, stacking effects, cooldowns, pipe ingredient order, inventory and menu, real break and destruction paths, old item data reads | GameTests for consumption, effect scaling, legacy pipes and wear, both hands, and real break |
| Crops, trays, and gas bottles | Crop growth and regrowth, player and dispenser harvesting, Create harvester handling, tray filling, drying and shattering, air composition by dimension | GameTests for harvesting, recipes and tags, tray lifecycle, and stacked bottle dispenser behavior |
| Chemicals, flasks, and brewing | Fluid IDs, amounts, flow constants, toxic effects, flask crafting remainder and 200-tick lava fuel, 7 potion families | GameTests for fluid registration and toxicity, filling from water, flask capabilities and Create automation, fuel, compost, and potion variants |
| Mobs and effects | Goal installation and idle use, reloadable equipment, farmer seeds, Relaxation targeting, Keen mining, Surge flight and rockets | Equipment unit tests, GameTests for mob setup and effects, source comparison of the client input path |
| Loot, trades, and progression | Weighted barter, independent loot rolls, trades and offers, all advancements, crop sources, potato cannon projectiles | GameTests for weighting, pools, trade costs, recipe gating, Create processing, tags, and advancement loading |
| Recipes, datagen, and world data | Vanilla and Create recipes, optional conditions, recipe IDs, original generated models, tags and equipment loot | Data generation, source and JSON comparison, reloads with and without Create |
| Client presentation | Seven active effect shaders, trip entities and blocks, first- and third-person item animations, pipe and consumable models, sound filtering, Programmer Art | Client loads, shader initialization, and source review. Detailed visual and audio parity still needs playtesting. |
| EMI, JEI, and REI | World interaction categories, display IDs, catalysts, amounts, overlays, and timed outputs | Shared display unit tests and per-viewer client smoke |

## Compatibility choices

- NeoForge data components replace pipe and consumable item NBT. The item code reads the old inventory and consumption keys. A pipe drops contents at its actual break. This preserves ingredients when damage is prevented, including by Unbreaking.
- NeoForge attachments handle the welcome message. A player migrating Fabric save data may see the message once more because the loaders use different attachment storage. A complete cross-loader world upgrade was outside the runtime checks.
- Config keeps the YACL interface and JSON file. The NeoForge Mods screen opens the same settings. The old port used a different TOML configuration.
- Chemical fluids share a NeoForge fluid type between each source and flowing pair. NeoForge tracks immersion in custom fluids, so entity travel and immersion can differ from Fabric. The fluid flow, toxicity, no-source-conversion rule, and tint values retain their original definitions.
- A flask holds 10 mB, the same volume as 810 Fabric droplets. Its item capability simulates a single exchange from a stack and executes only after the caller isolates one item. Create's spout and drain use that capability. The unused experimental honey and chocolate flask registration remains out of the active content.
- Right-clicking a water source returns the filled flask through Minecraft's item-use result. This keeps the filled flask in hand when the last empty one is used. Stacked flask exchanges use vanilla inventory and overflow handling.
- Mob equipment loot tables use the vanilla `minecraft:equipment` context. It has the same required parameters as `substance:equipment`. Custom data packs must update that type and use the 1.21.1 data directories.
- Crop models and trays use NeoForge model render types. Relaxation uses Minecraft's 1.21.1 box blur with the original blur radius and direction. Sampling can produce small pixel-level differences.
- Create conditions guard its serializers so both Create and standalone worlds load. Recipe-book unlocks now point to the existing `substance:` recipes. The new vanilla Crafter can use manual recipes under vanilla crafting rules. Create automation still honors the `_manual_only` recipe suffix.
- Common content classes and data definitions keep their package and structure where the target APIs allow it. For cross-branch changes, backport the shared gameplay or recipe definition and leave the loader-specific registration, item persistence, menus, and events in their branch.

## Runtime verification

The Java 21 build passed 14 JUnit tests. The dedicated GameTest server passed all 24 tests both with Create and without it. The Create-specific assertions run only when Create is loaded. Data generation with Create produced 143 files, and a repeat run made no changes. The artifact includes the generated data. GameTest classes and their fixture are development resources.

Commands used for the build and data checks:

```text
./gradlew build
./gradlew runGameTestServer
./gradlew -PwithoutCreate runGameTestServer
./gradlew runData
```

The dedicated GameTest runs exercised server startup, registries and data loading, gameplay, and shutdown. A separate conventional dedicated server run and a remote multiplayer client connection remain unverified. In-game verification still needs visual and audio inspection of individual effects, full keyboard-to-server Surge flight, the Programmer Art pack toggle, and Snow! Real Magic! placement with the optional mod installed. The Snow integration uses its published NeoForge block tag. [Snow! Real Magic! block tag](https://github.com/Snownee/SnowRealMagic/blob/1.21-neoforge/src/main/resources/data/snowrealmagic/tags/block/not_containables.json)

Separate Create client runs joined a local world and registered each Substance integration with EMI, JEI, and REI. A final run loaded the packaged JAR through an isolated `mods` folder, joined the world with Create and EMI, and saved on exit.

Launch logs included third-party development refmap warnings, vanilla shader uniform and sampler diagnostics, offline authentication errors, and EMI warnings about untranslated third-party tags. The test runs showed no failed Substance mixin injections or data-loading failures.

The loader and dependency APIs were checked against the installed NeoForge/Minecraft and Create sources. [NeoForge 1.21.1 docs](https://docs.neoforged.net/docs/1.21.1/) · [ModDevGradle](https://github.com/neoforged/ModDevGradle) · [Create 6 development dependencies](https://wiki.createmod.net/developers/depend-on-create/neoforge-1.21.1)
