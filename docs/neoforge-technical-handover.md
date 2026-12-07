# Fabric to NeoForge technical handover

## Scope and evidence

The comparison uses Fabric 1.20.1 commit `fea1e1d5752da517aa00e9eb95ff9cfee3afd993` on `mc/1.20.1-fabric` and NeoForge 1.21.1 commit `0d4ca0e` on `mc/1.21.1-neoforge`. The latter contains the complete port in one commit, so its history does not attribute individual changes to separate commits. The earlier, independently developed port is preserved on `archive/mc-1.21.1-neoforge-old`. Its commits `2dfff36` and `1bd657c` provide context for Surge flight, offhand handling, and pipe-break tests. They describe the earlier port and do not by themselves prove a Fabric defect.

This report compares the committed source, data and tests. It records intended effects and known differences. Existing test logs support the runtime statements below, but this documentation pass did not rerun the game or benchmarks. The original source-file and method inventory is in [neoforge-port-source.tsv](neoforge-port-source.tsv). A matching file or method in that ledger establishes an inventory entry, not proof of equivalent behavior in every path.

Paths below are repository-relative. “Backport” refers to the Fabric 1.20.1 branch. Recommendations distinguish changes that solve a demonstrated baseline problem, useful tests or ideas, and platform-specific work.

## Changes beyond a mechanical platform migration

### Water-flask item exchange

- **Files and functions** — `src/main/java/jojoaky/substance/content/flask/EmptyFlaskItem.java`, `use`; `src/gameTest/java/jojoaky/substance/RegistrationGameTests.java`, `waterSourceFillsLastFlaskInHand`.
- **Original problem** — Fabric shrinks the empty stack, directly sets or adds the filled flask, then returns `InteractionResultHolder.pass(stack)` with the original stack. The returned stack can conflict with the hand exchange when the last flask is consumed. Its inventory-add path also ignores a failed insertion.
- **Solution** — NeoForge uses `ItemUtils.createFilledResult` and returns the resulting stack with sided success. The vanilla helper handles creative duplicate prevention, inventory insertion, and overflow. A GameTest checks the last-flask result and confirms the water source remains.
- **Backport** — Yes. Adapt the same result-return and overflow behavior to the Fabric 1.20.1 APIs, with a regression test for last-item, stacked, creative and full-inventory cases.
- **Considerations** — The successful use result is now consumed instead of passed through, which can affect later interaction processing. The test exercises the item-use result rather than a remote multiplayer click.

### Recipe-book advancement namespace

- **Files and functions** — `src/main/java/jojoaky/substance/data/generator/recipe/vanilla_processing_types/ShapedGen.java`, `ShapelessGen.java`, `CookingGen.java`, and `VanillaWashingGen.java`, their recipe-building methods; generated files under `src/main/generated/data/substance/advancement/recipes/`.
- **Original problem** — Fabric-generated advancements reference `minecraft:herbal_roll` and other `minecraft:` recipe IDs even though the corresponding recipes are in the `substance` namespace. The recipe-book reward and recipe-unlocked criterion therefore point at a different ID.
- **Solution** — The NeoForge generators pass `Substance.resource(...)` as the recipe ID to `builder.save`, producing matching `substance:` advancement references.
- **Backport** — Yes. Fix the Fabric generators and regenerate and inspect the affected advancements. Preserve recipe IDs and other conditions.
- **Considerations** — Minecraft 1.21.1 also changes data directory names, so generated NeoForge JSON should not be copied wholesale to 1.20.1.

### Shader reload and target resizing

- **Files and functions** — `src/client/java/jojoaky/substance/client/shader/PostShader.java`, `reload`, `render`, `resize`; `PostShaderManager.java`, `registerReloadListener`; `src/client/java/jojoaky/substance/client/mixin/GameRendererMixin.java`.
- **Original problem** — The Fabric reload listener calls `init`, which eagerly reloads a shader but does not clear a prior error when lazy loading is enabled. The original code relies on a renderer resize injection to resize loaded chains. Resize or reload while shaders are disabled creates lifecycle cases that deserve explicit handling.
- **Solution** — The port closes the old chain and clears the error on resource reload, records the dimensions of each chain, and checks the active render-target dimensions before processing. It rebinds the target after processing.
- **Backport** — Consider. The reset-on-reload and dimension checks are useful ideas, but adapt them to Fabric's render lifecycle and test them rather than copying the NeoForge render hook.
- **Considerations** — This is code-level evidence of intended recovery. Window resizing while effects are disabled, subsequent reenabling, repeated resource reloads, shader-pack interaction and GPU resource behavior remain to be tested manually. No performance measurements were recorded.

### Welcome-message lifecycle cleanup

- **Files and functions** — `src/main/java/jojoaky/substance/WelcomeHandler.java`, `onPlayerLogin`, `onEndServerTick`, `onServerStopped`; `Substance.java`, constructor event wiring.
- **Original problem** — The Fabric static pending-message map has no explicit server-stop cleanup. A delayed entry can remain in the process if an integrated server stops before its delay expires.
- **Solution** — NeoForge clears the pending map on `ServerStoppedEvent`.
- **Backport** — Consider adding an equivalent Fabric server-stopped callback and a lifecycle test. The attachment implementation itself is loader-specific.
- **Considerations** — The queue is still in memory and scoped to the process. The attachment remains the persistent source of whether a player has seen the welcome message.

### Recipe generator ownership

- **Files and functions** — `src/main/java/jojoaky/substance/data/generator/recipe/ModRecipeProvider.java`, constructor and `run`; `src/main/java/jojoaky/substance/datagen/DataGen.java`, `gatherData`.
- **Original problem** — Fabric's `ModRecipeProvider.registerAll` appends generator instances to a static list each time it is called. Reinitializing the provider in the same process can accumulate duplicate generators and cause duplicate output work.
- **Solution** — NeoForge owns an immutable list of generators per provider instance and runs them through `CompletableFuture.allOf`.
- **Backport** — Consider replacing the Fabric static mutable generator list with instance-local ownership while preserving its existing provider interfaces and output.
- **Considerations** — This is a maintainability and repeat-initialization improvement. No speedup has been measured, and the original normal single datagen invocation is not shown to fail.

### Source inventory, build configurations and reproducibility

- **Files and functions** — `docs/neoforge-port-source.tsv`; `docs/neoforge-port.md`; `build.gradle`, `sourceSets.gameTest`, `neoForge.runs`, `copyDevMods`; `gradle.properties`; `.github/workflows/build.yml`.
- **Original problem** — The Fabric project has no equivalent class-and-method migration ledger or separate Create/no-Create NeoForge GameTest runs. Reviewing a port by compilation alone leaves behavior and content coverage unclear.
- **Solution** — The port inventories original Java files and methods, adds a dedicated development GameTest source set, pins dependency versions, provides isolated run directories and viewer-selection properties, and adds CI commands for both Create configurations.
- **Backport** — Consider the coverage inventory and a Fabric-compatible GameTest/CI setup. The ModDevGradle tasks and NeoForge dependencies belong to this branch.
- **Considerations** — The ledger was generated from declarations and maps retired classes to replacements. It does not record per-function proof, test coverage, or behavioral equivalence. Generated caches and the pre-existing `Substance.java~` file remain untracked and are not part of the port commit.

### Regression and integration tests

- **Files and functions** — `src/gameTest/java/jojoaky/substance/GameplayTests.java`, `RegistrationGameTests.java`, `data/DatapatchGameTests.java`; `src/gameTest/resources/data/substance/structure/gameplay_test.nbt`; `src/test/java/jojoaky/substance/compat/recipeviewer/WorldInteractionDisplayTest.java`; the migrated existing unit tests under `src/test/java/jojoaky/substance/`.
- **Original problem** — The Fabric baseline contains unit tests for config, loot definitions and mob-equipment data, but has no corresponding committed GameTests for the port's in-world loader and interaction paths.
- **Solution** — The port adds 24 GameTests covering legacy pipe contents, actual break and offhand use, effect behavior, crops and Create harvesting, bottles and trays, fluid identity and transfer, water-flask exchange, toxicity, fuel, compost, potion variants, loot, trades, advancements, tags, Create recipes and projectile data. Two recipe-viewer display unit tests check the shared display model. Existing tests were adapted to the target APIs.
- **Backport** — Yes in principle. Port loader-independent test scenarios with Fabric's test facilities, prioritizing flask exchange, recipe advancement IDs, and pipe behavior. Maintain platform-specific fixtures and assertions separately.
- **Considerations** — Tests with Create-specific assertions skip those assertions without Create. GameTest coverage does not replace dedicated-server/client networking tests or visual inspection. Some tests exercise hooks or API calls in isolation rather than the complete player input sequence.

### Log and text usability for item tags

- **Files and functions** — `src/main/resources/assets/substance/lang/en_us.json`, `tag.item.substance.drugs`, `farmer_plantable_seeds`, `pipes`, and `smokables`.
- **Original problem** — The baseline lacks English translations for these four Substance item tags. EMI reported missing tag translations during the NeoForge client run.
- **Solution** — The port supplies English names.
- **Backport** — Consider, after checking the relevant EMI version's translation keys. Other locales still fall back to English.
- **Considerations** — EMI also reported untranslated tags belonging to other mods. This change only addresses Substance's own tags.

## Platform-driven adaptations with material behavioral implications

These items are included because their behavior or operational implications extend beyond changing imports and signatures. Most are required to make the target platform work. Their exact form should remain loader-specific.

### Item components and old saves

- **Files and functions** — `src/main/java/jojoaky/substance/content/ItemContainer.java`, constructor, `isEmpty`, `readLegacyInventory`, `writeContents`; `content/consumable/framework/ConsumptionDurabilityStrategy.java`, `getCustomDamage`, `setCustomDamage`, `clearLegacyDurability`; `content/pipe/PipeItem.java`, `use`, `onStopConsuming`, `dropContents`.
- **Original problem** — Fabric 1.20.1 writes pipe contents under item NBT `Inventory` and consumable wear under `consumption`. Minecraft 1.21.1 uses data components and moves old custom data into `minecraft:custom_data`. Nested item stacks require their own conversion.
- **Solution** — Pipe contents use `DataComponents.CONTAINER`. The reader converts old nested item entries using the Minecraft data fixer with Fabric data version 3465, and writing removes the old `Inventory` key. Wear uses a persistent, network-synchronized `substance:consumption` integer component with a fallback to the old custom-data key.
- **Backport** — No component conversion is needed on Fabric 1.20.1. Backport the migration tests or preserve their fixtures as cross-version test inputs.
- **Considerations** — The GameTest constructs a legacy stack and checks its contents, slots and removal of duplicate legacy inventory data. It does not establish that every modded nested stack or whole-world Fabric-to-NeoForge migration succeeds. Fabric attachment data has a separate format.

### Pipe break hook and offhand damage

- **Files and functions** — `src/main/java/jojoaky/substance/mixin/ItemStackMixin.java`, `dropBrokenPipeContents`; `content/pipe/PipeItem.java`, `dropContents`; `content/consumable/framework/VanillaDurabilityStrategy.java`, `onConsumeTick`; `src/gameTest/java/jojoaky/substance/GameplayTests.java`, `pipeDropsContentsOnlyOnBreak`, `smokeFromOffhandOnlyDamagesThePipe`.
- **Original problem** — During the earlier NeoForge port, the damage hook ran on every damage tick and ejected contents. Archived commit `1bd657c` moved the hook to actual break. Archived commit `2dfff36` documents offhand damage handling. Fabric's original injection already targets the break callback, so the archived regression is not evidence that Fabric currently drops contents on every tick.
- **Solution** — The current target injection drops pipe contents at the `ItemStack.shrink` call in the server-side break path. The durability strategy damages the active stack. GameTests cover a real break and offhand use.
- **Backport** — Backport the scenarios as Fabric tests. Investigate Fabric offhand behavior before asserting a code fix is needed.
- **Considerations** — The injection depends on the target method and invocation remaining present. Unbreaking and creative behavior should be checked against the exact runtime and test assertions before claiming complete coverage.

### Flask fluid capability and Create transfer

- **Files and functions** — `src/main/java/jojoaky/substance/content/flask/FlaskFluidHandler.java`, `fill`, `drain`, `isFluidValid`; `ModFlasks.java`, `registerCapabilities`; `FlaskItem.java`, `CAPACITY`; `RegistrationGameTests.java`, `fluidCapabilityTransfersWholeFlaskWithoutMutatingOnSimulation`, `createSpoutAndDrainExchangeOneFlask`.
- **Original problem** — Fabric Transfer API uses transactions and 810 droplets per flask. NeoForge fluid handlers use mB and simulation/execution. Create simulates filling on a belt stack before splitting one item, so rejecting simulation on a stack prevents automation.
- **Solution** — The capability represents a full or empty flask by item identity, uses 10 mB, allows simulation on stacked flasks, and performs an item swap only for a single item during execution. Tests check partial transfers, simulation, wrong fluid, single-item exchange, and Create's spout and drain.
- **Backport** — No direct code backport. The integration scenarios are useful Fabric regression tests.
- **Considerations** — The handler creates a replacement stack on exchange. Preservation of arbitrary custom item components across that exchange is not demonstrated. The Create tests use Create's transfer APIs directly, not a fully built contraption.

### Fluid type and environmental behavior

- **Files and functions** — `src/main/java/jojoaky/substance/register/ModFluids.java`, `ChemicalFluidSet`; `content/chemical_fluid/ChemicalFluid.java`, `getFluidType`; `content/chemical_fluid/ChemicalFluidBlock.java`, `entityInside`.
- **Original problem** — NeoForge requires a fluid type for custom-fluid integration and renders and tracks custom fluids through its own hooks.
- **Solution** — Each source and flowing pair shares a registered `FluidType`. The existing flow timing, toxicity and tint definitions are carried forward. The type disables pushing, swimming and drowning.
- **Backport** — No. Compare observable behavior if Fabric and NeoForge releases need matching immersion rules.
- **Considerations** — NeoForge custom-fluid immersion and movement can differ from Fabric. The toxicity and flow-delay tests are not a full check of entity travel, buoyancy, fluid interactions, sounds or third-party fluid systems.

### Configuration networking and effect refresh

- **Files and functions** — `src/main/java/jojoaky/substance/config/ConfigSync.java`, `Payload`, `register`, `onPlayerLogin`, `broadcast`; `src/client/java/jojoaky/substance/client/config/ClientConfigSync.java`, `apply`, `logout`; `content/effects/SurgeEffect.java`, `refreshAfterConfigChange`; `client/config/SubstanceConfigScreen.java`.
- **Original problem** — Fabric networking and Mod Menu hooks cannot be registered on NeoForge. A stale server gameplay snapshot can also incorrectly override local integrated-server edits.
- **Solution** — The port keeps YACL's JSON config, sends a versioned NeoForge play payload, delegates client application through a side-neutral handler, clears the snapshot on logout, and refreshes config-dependent active effects during broadcast. Integrated-server clients clear the snapshot because the server shares the same config object.
- **Backport** — No direct loader-specific payload or screen backport. Fabric already contains server-authoritative snapshots and integrated-server handling. Compare any future fixes to both branches.
- **Considerations** — The Fabric wire format includes an explicit integer protocol value. NeoForge registers version `1` through the payload registrar, so wire compatibility across loaders is not claimed. A real separate-client connection, disconnect/reconnect, and live server config update were not verified in the recorded smoke tests. Retaining YACL differs from the archived old port's native TOML design.

### Surge and other entity event hooks

- **Files and functions** — `src/main/java/jojoaky/substance/content/GameplayEvents.java`, `register`, `queueEquipment`, `onMobJoin`, target, tick, mining and rocket handlers; `src/main/java/jojoaky/substance/content/effects/SurgeEffect.java`; `src/main/java/jojoaky/substance/mixin/LivingEntityMixin.java`; `src/client/java/jojoaky/substance/client/mixin/LocalPlayerMixin.java`.
- **Original problem** — Fabric mixins and Elytra callbacks do not map directly to NeoForge. NeoForge's local-player input path checks whether the equipped item can fly before it requests fall flight, so the server-side Surge takeoff hook alone cannot supply keyboard takeoff.
- **Solution** — NeoForge events cover target selection, ticks, mining, rocket use and mob lifecycle. The client mixin adapts the takeoff gate and the server-side logic permits Surge flight. `canElytraFly` respects NeoForge custom flight equipment. Equipment is queued after spawn and insertion rather than applied directly in the original `finalizeSpawn` tail.
- **Backport** — No direct event or takeoff-gate backport. The flight and equipment test scenarios can be adapted to Fabric.
- **Considerations** — The equipment queue changes timing and interaction with other spawn mods. The recorded GameTests exercise flight/effect logic, while a complete keyboard-to-server test and interoperability with custom flight equipment remain unverified. Weak references prevent the pending-mob set from retaining otherwise unreachable mobs, but there is no benchmark or formal leak test.

### Loot, trades and equipment data

- **Files and functions** — `src/main/java/jojoaky/substance/data/datapatch/runtime/DatapatchLoader.java`, `register`, `init`, `applyLootPatch`, `onVillagerTrades`, `onWandererTrades`; `mixin/LootTableAccessor.java`, `LootPoolAccessor.java`; `content/mob/equipment/MobEquipmentRegistry.java`, `generateItems`; `src/main/resources/data/substance/loot_table/equipment/`.
- **Original problem** — NeoForge loot and trade events differ from Fabric's. Weighted piglin barter entries must join the existing weighted pool, while independent drops must receive their own roll. The custom Fabric equipment loot context is not registered on the target.
- **Solution** — Event handlers apply the hardcoded definitions, independent entries get a new pool, and accessors append weighted entries to the specified pool index. Equipment uses vanilla `minecraft:equipment` parameters. The GameTests sample barter and chest rolls and inspect merchant offers.
- **Backport** — The NeoForge accessors and events are platform-specific. Backport meaningful probability and trade tests if they can run on Fabric.
- **Considerations** — Accessor mixins and pool-index assumptions are sensitive to Minecraft and other mods' loot-table changes. The port logs patch failures. Custom equipment datapacks must update the loot context type from `substance:equipment` to `minecraft:equipment` and use 1.21.1 resource paths. Exact interaction with third-party loot modifiers is not established by the bundled tests.

### Conditions, resource paths, and automation

- **Files and functions** — `src/main/java/jojoaky/substance/data/generator/recipe/TagPopulatedCondition.java`, `test`, `register`; `data/generator/recipe/create_processing_types/*Gen.java`; `src/main/generated/data/substance/recipe/`; `src/main/resources/data/*`.
- **Original problem** — NeoForge resource conditions and Minecraft 1.21.1 use different serialization and singular registry directory names. Create recipe serializers must only load when Create is available.
- **Solution** — A registered condition tests whether a registry tag is populated, generated Create recipes receive mod-loaded conditions, and resource files move to 1.21.1 paths. Existing `_manual_only` IDs are retained for Create.
- **Backport** — No NeoForge codec or directory migration. Verify the Fabric generator's conditional coverage separately before changing it.
- **Considerations** — Vanilla 1.21.1 adds the Crafter. Manual recipes can be automated through its vanilla crafting rules even when their suffix prevents Create automation. Datagen requires Create in this setup. The `full_pipe` advancement uses the new container predicate and has a test for four and five occupied slots; unusual component contents and third-party data packs are unverified.

### Client rendering and resource packs

- **Files and functions** — `src/client/java/jojoaky/substance/client/itemmodel/PipeItemModel.java`, `SmokableItemModel.java`; `client/visual/TripRenderContext.java`, `TripVisualRenderer.java`, `TripVisuals.java`; `client/shader/PostShader.java`, `PostShaderManager.java`; `src/main/resources/assets/substance/shaders/post/relaxation.json`; `src/main/resources/resourcepacks/programmer_art/pack.mcmeta`.
- **Original problem** — Fabric model, rendering, resource reload and shader APIs change in the target version. Several old accessors and custom shader workarounds are no longer required.
- **Solution** — NeoForge client extensions and rendering hooks register item models and colors. A render context adapts trip visuals. Native post-chain APIs replace some mixin accessors. Relaxation uses the target game's box blur. The Programmer Art pack uses the target pack format.
- **Backport** — The native NeoForge extensions and target shader are not applicable directly. Evaluate the shader lifecycle recovery described above separately.
- **Considerations** — Box-blur sampling can differ at the pixel level. Recorded client logs show shader initialization, not visual equivalence. First- and third-person item transforms, hallucination opacity, audio effects, resource reloads, graphics settings and the optional pack toggle need manual inspection.

### Build metadata and dependency contract

- **Files and functions** — `build.gradle`, `gradle.properties`, `settings.gradle`, `src/main/resources/META-INF/neoforge.mods.toml`, `src/main/resources/substance*.mixins.json`, `src/client/resources/substance.client.mixins.json`.
- **Original problem** — Fabric Loom, loader metadata and Java 17 configuration cannot build the target NeoForge 1.21.1 mod.
- **Solution** — ModDevGradle uses Java 21, NeoForge 21.1.251, YACL 3.8.2 and Create 6.0.10. Create is optional at runtime. EMI, JEI and REI are optional integrations. Metadata declares the mod and its mixins and version ranges.
- **Backport** — No. Keep the Fabric branch's loader and build contract.
- **Considerations** — The declared NeoForge range starts at 21.1.251, YACL at 3.8.2, and optional Create is constrained to 6.0.10 through 6.0.x. Those are tested or declared bounds, not evidence that all versions in each range were exercised. Runtime client viewer configurations are mutually selected by the Gradle property. The standalone `run/mods` directory is ignored and not a distributable dependency lock.

## Performance, reliability and security assessment

The shader lifecycle changes, instance-owned datagen providers, weak pending-mob references, legacy inventory migration and simulated fluid exchange are concrete reliability or maintainability measures. Their backport guidance appears above. The available evidence contains no before-and-after performance benchmarks, allocation profiles or quantified speed improvement. Deferred registration and replacement of mixins with events reduce reliance on certain internal hooks, but do not by themselves prove faster runtime behavior.

No separate security hardening or security audit is evidenced by the port. The config payload is registered clientbound and decodes the existing gameplay snapshot, but that is a platform networking adaptation. Treat malformed-payload handling, untrusted datapacks, denial-of-service resistance and cross-mod security as unverified, not completed security improvements.

## Validation evidence and remaining work

The local historical logs `build/neoforge-create-check.log` and `build/neoforge-vanilla-check.log` each report 24 required GameTests passed and a successful build. XML results under `build/test-results/test` record 14 JUnit tests with no reported failures or errors. The Create datagen log reports 143 generated files and zero writes on the repeat run. These files are local build outputs and are not part of the commit.

The local client smoke logs record separate world joins and plugin registration for EMI, JEI and REI. `build/neoforge-packaged-client.log` records a packaged JAR loaded from an isolated mods directory, a local world join, Substance's EMI plugin reload, and saving on exit. The logs show the seven active shader chains loading. They also include development refmap and third-party warnings and EMI warnings for untranslated third-party tags. They do not prove all visual effects or UI interactions rendered correctly.

The dedicated GameTest server is evidence for server-side startup and tests. The following remain unverified in the recorded runs:

- A conventional dedicated server with a separate remote client, including config synchronization, disconnect/reconnect and live config updates.
- Visual and audio parity for each effect, shader resize/reload across settings changes, item poses and Programmer Art.
- Full keyboard-to-server Surge flight, rocket and custom-flight-equipment interoperability.
- Snow! Real Magic! placement with the optional mod installed, broader mod combinations, and third-party loot modifier ordering.
- Real-world Fabric save upgrades, particularly attachments, nested modded item data, old datapacks and arbitrary custom item components.
- Full manual progression, all recipe-viewer screens, translations beyond the added English tag names, and every edge case in the source ledger.

The welcome attachment uses NeoForge storage. A player migrating Fabric data may receive the welcome again. Cross-loader world portability and preservation of every mod's data are not guaranteed by the legacy pipe test. Generated assets and loot-table IDs were reviewed during the port, but the ledger is not a formal parity proof.

The archived port's `1bd657c` and `2dfff36` are useful migration history. Their fixes and tests were checked against the final implementation, but archived-only behavior should not be assumed present without comparing source. See [the port notes](neoforge-port.md) for the original subsystem summary and [the README](../README.md) for run commands.
