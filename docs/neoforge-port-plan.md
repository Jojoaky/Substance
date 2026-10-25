# NeoForge 1.21.1 port plan

Compares `master` (Fabric 1.20.1, `fea1e1d`) with `mc/1.21.1-neoforge` plus the uncommitted port work in this folder (state on 2026-10-25).

Status: ✅ ported, ⚠️ ported but broken or not wired up, ❌ missing.

## Build and tooling

| Feature | Status | Work |
|---|---|---|
| Gradle build (ModDevGradle 2.0.147, NeoForge 21.1.251) | ⚠️ | `jar` step breaks the configuration cache (`build.gradle` rename closure reads `project`). Capture the name in a variable. |
| JUnit tests | ❌ | No `src/test` on this branch. Port the 5 master tests, enable `neoForge.unitTest` so tests can touch Minecraft classes, and extend them. |
| Mod metadata (`neoforge.mods.toml`) | ✅ | |
| Conditional mixin plugin (Create harvester mixin only with Create) | ✅ | `SubstanceMixinPlugin` replaces `ConditionalMixinPlugin`. |

## Content and registration

| Feature | Status | Work |
|---|---|---|
| Items, blocks, crops, trays, flasks, chemical fluids, creative tab | ✅ | DeferredRegister based. |
| Effects (Haze, Warp, Keen, Relaxation, Surge, Hallucination, Dread) | ✅ | |
| Potions (normal, long, strong per effect) and brewing recipes | ❌ | Register potions, add mixes via `RegisterBrewingRecipesEvent`, add potions to the creative tab. |
| Surge elytra boost/fall flying and Keen mining speed (`PlayerMixin`) | ⚠️ | Class exists but is not listed in `substance.mixins.json`. |
| Dispenser shears harvest crops (`ShearsDispenseItemBehaviorMixin`) | ⚠️ | Class exists but is not listed in `substance.mixins.json`. |
| Other dispenser behaviours (gas bottles, flasks, trays) | ✅ | `ModDispenserBehavior`. |
| Villagers pick up and plant Ephedra seeds | ✅ | `VillagerMixin`. |
| Firework/ItemStack/LivingEntity/Mob mixins | ✅ | |
| Pipes (menu, screen, ingredients) | ✅ | |
| Flask fluid storage (Fabric Transfer API) | ✅ | `FlaskFluidHandler` capability; verify registration. |
| Sounds (`ModSounds`, ambient trip sounds) | ❌ | Register sound events; `.ogg` files sit in `assets/substance/effects/` instead of `sounds/effects/`. |
| Welcome chat message on first join | ❌ | Port `WelcomeHandler` with a NeoForge attachment type and server tick event. |
| Mob equipment data format (`mob_equipment/*.json`) | ✅ | Reload listener ported; uses vanilla `EQUIPMENT` loot params. |

## Data (resource layout changed in 1.21)

| Feature | Status | Work |
|---|---|---|
| Recipes (crafting, cooking, Create processing) | ❌ | Master generates them with Fabric datagen; this branch has none. Port the recipe datagen to NeoForge and emit 1.21 JSON (`recipe/`). |
| Loot patches (pipes in outposts/mansions/villages, chili in pyramids, mob drops, piglin bartering) | ❌ | Port the datapatch system (definitions + runtime loader) to NeoForge `LootTableLoadEvent`. |
| Villager and wandering trader trades (incl. secret trades) | ❌ | Port to `VillagerTradesEvent` / `WandererTradesEvent`. |
| Advancements | ⚠️ | Still in `advancements/` with 1.20 format (`item`, `nbt`). Move to `advancement/` and convert predicates to 1.21 components. |
| Block and gameplay loot tables | ⚠️ | Still in `loot_tables/`; move to `loot_table/` and check format. |
| Tags | ⚠️ | Plural folders (`items`, `blocks`, `entity_types`, `fluids`) are ignored in 1.21; rename to singular. |
| Fluid blockstates | ❌ | 8 chemical fluid blockstate files missing. |
| Furnace fuels | ✅ | NeoForge data map. |
| Create potato cannon ammo | ✅ | Check format for Create 6. |
| Programmer Art resource pack | ❌ | Register a built-in pack via `AddPackFindersEvent`. |
| German translations of config screen | ✅ | Covered by `ConfigTest`. |

## Configuration

| Feature | Status | Work |
|---|---|---|
| Gameplay (server) and client settings | ✅ | `ModConfigSpec`; NeoForge syncs server config to clients, replacing `ConfigSync`/`ClientConfigSync`. |
| In-game config screen (Mod Menu + YACL) | ✅ | NeoForge `ConfigurationScreen`. |

## Client

| Feature | Status | Work |
|---|---|---|
| Render layers, item/block colours, fluid textures | ✅ | |
| Pipe and smokable 3D item models | ✅ | `ConsumableItemRenderer`. |
| Smoking/sniffing animations, mob smoking poses | ✅ | |
| Post-processing shaders (Dread, Hallucination, Haze, Keen, Relaxation, Surge, Warp) | ✅ | 1.21 supports namespaced shader programs, so the master shader mixins are not needed. Stagger was disabled on master. |
| Trip visuals (fake blocks, villagers, creepers, distant entities) | ✅ | |
| Audio processing (muffling, distortion via OpenAL) and ambient sounds | ❌ | Port `AudioProcessingManager`, `AmbientSoundManager`, `SoundEngineMixin`, `ChannelMixin`. |
| Recipe viewer world interactions (JEI, REI, EMI) | ❌ | Port the three plugins; dependencies are already in `build.gradle`. |

## Tests

Master tests to port: `GameplayConfigTest`, `MobEquipmentRegistryTest`, `MobEquipmentReloadListenerTest`, `RawMobEquipmentTest`, `LootEntryDefTest`.
`GameplayConfigTest` targets the YACL config, so it becomes a test of the NeoForge `Config` defaults and ranges.
New tests where logic is testable without a running world: loot/trade definitions, potion set wiring, durability strategy, pipe ingredient registry, data layout (no plural data folders left).

## Order

1. Build fix and test setup.
2. Data layout fixes (folders, advancements, tags, blockstates, sounds path).
3. Missing mixins, potions, sounds, welcome message, programmer art pack.
4. Recipes datagen.
5. Loot and trade patches.
6. Audio processing.
7. Recipe viewer plugins.
8. Tests alongside each step, then a full `gradlew build` and a data/game test run.
