# Fabric 1.20.1 backport report

Reviewed Fabric `fea1e1d` against NeoForge `0d4ca0e` and the archived pipe fixes `1bd657c` and `2dfff36`. All work is on `mc/1.20.1-fabric`.

## Backports

| Change | Fabric evidence and implementation |
| --- | --- |
| Water flask exchange | The old item-use call returned the depleted stack and `PASS` after filling the last flask. A full survival inventory consumed an empty flask without producing an output. Three GameTests failed on the old code for the returned item, offhand interaction result and overflow. Fabric now uses Minecraft 1.20.1's `ItemUtils.createFilledResult` and returns sided success. Creative use still checks for an existing water flask by item type. The tests also confirm that the water source remains and that repeated creative use avoids duplicate output. Vanilla's 1.20.1 server compares stack identity before replacing the held item, so a server-side overwrite of the direct hand assignment was not established. |
| Recipe-book unlocks | Fabric's exporter normalizes the recipe file namespace after the vanilla builder has already embedded its ID in the advancement. All 35 generated recipe advancements had mismatched IDs. The shaped, shapeless, cooking and vanilla washing generators now pass the explicit Substance ID to the builder. Both embedded references were regenerated, and all recipe filenames and unrelated data were preserved. |
| Optional Create mechanical crafting | With Create absent, the old Fabric server logged an unsupported serializer for the thick herbal roll mechanical recipe. The rest of the generated Create recipes were guarded. Create's Fabric mechanical builder emits a plain `conditions` field, so its convenience method alone left the error in place. The generator now uses Fabric's recipe exporter to write `fabric:load_conditions` and preserve per-recipe conditions. Tests validate every generated Create recipe and confirm the fallback loads in the expected environment. |
| Welcome lifecycle | The delayed queue was static and only drained on server ticks. Stopping an integrated world within the delay could leave entries for the next world. Fabric now clears the queue on `SERVER_STOPPED`, using its existing persistent attachment for the seen flag. |
| Shader lifecycle | Fabric skipped the resize hook while effects were disabled even when chains already existed. Loaded chains now always receive the renderer's resize event. Reload disposes the old chain and clears its error state, with eager loading when effects are enabled. Fabric's render hooks and existing shader resources remain in use. |
| Recipe provider ownership | A second call to the Fabric factory appended another set of generators to the same static list, including generators tied to the first output. Each provider now owns its generator list. Datagen output was checked after the change. The recipe definitions themselves still follow Fabric's existing initialization lifecycle. |
| English tag names | The EMI version in Fabric's Gradle configuration, 1.1.24 for 1.20.1, looks up the `tag.item.<namespace>.<path>` key. Four untranslated Substance item tags now have English names. |
| Test and CI support | Loom builds a separate Fabric test mod. The default `build` runs the no-Create suite, and CI runs a second suite with the pinned Create distribution. Fabric Loader remaps the distribution with its bundled dependencies. Using the remapped compile artifact directly on the development runtime had prevented loading Create because those dependencies were missing. The Create configuration asserts that Create loaded and scopes GameTest registration to Substance's suite. |

## Findings with no production backport

| Handover area | Fabric disposition |
| --- | --- |
| Pipes and old saves | Fabric already injects at the vanilla break callback and damages the active stack. Its three baseline tests passed before gameplay changes. The save round trip uses 1.20.1 item NBT and verifies sparse inventory, nested tags and unrelated data. NeoForge's component migration and wear component are specific to its save format. |
| Fluids | Fabric already has transactional Transfer API storage and uses 810 droplets per flask. Whole transfers, rollback, wrong fluid, partial transfers, fluid registrations and toxicity have GameTest coverage. The Create test verifies that the spout fills one flask from a stack and the drain recognizes the result. NeoForge's capability and FluidType implementations target different APIs. |
| Config, Surge and entity hooks | Fabric already handles integrated-server config snapshots and refreshes config-dependent effects during broadcast. Its Elytra hook, mixins and mob spawn timing remain appropriate for 1.20.1. GameTests cover takeoff, flight maintenance, the rocket gate, effect attributes, Relaxation targeting and farmer seed acceptance. The NeoForge mob goal introspection was omitted from the Fabric scenario because it would require extra access to the vanilla goal selector. |
| Loot, trades and equipment | Fabric's API callbacks and equipment loot context are already wired. Seeded GameTests check one weighted barter result, the optional outpost drop and merchant offers. Equipment tags and the native full-pipe advancement predicate are covered. |
| Loader, rendering and data formats | NeoForge's build plugin, Java 21 mod target, metadata, renderer and viewer registrations, resource condition codecs and singular data paths target NeoForge 1.21.1. The source inventory remains port documentation. The Fabric package still targets Java 17 and retains its loader metadata and resource paths. |
| Performance and security | The handover supplies no benchmark or security result that justifies an additional backport. |

## Automated verification

- The baseline JUnit suite passed. Both new recipe data tests reproduced failures on the old branch. The flask GameTests reproduced three failures after correcting the full-inventory fixture to use a real survival ServerPlayer without joining it to the world.
- `gradlew build` passed on Microsoft OpenJDK 21.0.11. All 16 JUnit tests passed, including the two recipe data checks and two recipe-viewer model tests. The build produced the remapped mod and sources jars.
- The default no-Create run and `gradlew runGameTest -PgameTestWithCreate=true` each passed all 27 Substance cases on Java 21. Three Create-only bodies ran in the Create environment. The other cases cover flasks, pipes, effects, crops, trays, dispenser exchanges, fluid transfers, brewing, loot, trades, tags and recipe availability.
- `gradlew runDatagen` passed. The repeat run reported 143 generated files and zero writes. GameTest XML reports and packaged jars are under `build/`. Inspection of both jars confirmed that test classes and the test mixin are excluded.
- Create's distribution also registers 61 upstream tests. The unfiltered run passed all 27 Substance cases and failed Create's `TestFluids.thresholdSwitch` and `TestItems.attributeFilters`. Both failures reproduced with the Substance mod and the Substance test mod disabled. The test-only mixin limits registration to Substance's tests, covering the other bundled dependency tests as well. It is excluded from packaged jars.

## Required manual verification

- In a running client, reload valid and invalid shader resources, resize with effects disabled, re-enable effects after resizing, and verify rendering with an active effect. Repeat with a shader pack and check the menu-render path. Client compilation is covered by the build. GPU behavior is unverified.
- Join an integrated world with a first-time player, stop the world inside the welcome delay, and open another world in the same process. Verify there is no stale welcome and that first-time players who remain connected see the message once.
- Use the actual recipe book and a separate multiplayer client to verify recipe unlocks, last-flask hand synchronization, stacked and full-inventory behavior, config resync after a reconnect, and keyboard Surge takeoff. GameTests exercise the relevant server-side pieces.
- Use a complete Create spout and drain contraption to confirm belt, tank and drain behavior. Open EMI with the four item tags to verify display in the viewer. Check shader resources, optional-mod combinations and representative older Fabric saves where broader compatibility matters.
