## [1.13.4] - 2026-12-01

### Changed & Fixed
- **[BL-DASIK-028] Once-Ever First-World Greeting & Persistent Milestone Deduplication (All 5 Anchors)**:
  - Updated `DasikClientConfig` across `MC-DasikLibrary` (`1.13.4`), `26.1.2` (`1.13.4+26.1.2`), `1.21.11` (`1.4.5+1.21.11`), `1.21.1` (`1.4.6+1.21.1`), and `1.20.1` (`1.4.8+1.20.1`) with persistent `worldStartGreetingShown` (`false` default) and null-safe `shownMilestones` (`LinkedHashSet`) in `config/dasik_library_client.json`.
  - Updated `ClientPromptManager` so the 8-second welcome greeting fires once ever per Minecraft install (`markWorldStartGreetingShown()`) and milestone prompts persist upon delivery (`markMilestoneShown(...)`) so already-earned advancements never re-trigger on save reload or reconnect.
  - Updated `Monetization & Creator Support Policy.md` §7 and expanded headless JUnit tests (`DasikClientConfigTest`, `ClientPromptManagerTest`) covering legacy JSON deserialization, reload suppression, and reconnect parity.

## [1.13.3] - 2026-11-30

### Fixed
- **[BL-DASIK-027] MC 26.3+ `AerialFlockingStrategy` Collision Fix (`GitHub Issue #2`)** *(Reported by `@D3M0NQTR` on GitHub Issue #2)*:
  - Replaced both removed `BlockState.blocksMotion()` calls in `AerialFlockingStrategy.execute(...)` with `!bat.level().getBlockState(checkPos).getCollisionShape(bat.level(), checkPos).isEmpty()` for floor (`pos.below()`) and ceiling (`pos.above()`) obstacle avoidance across MC `26.2` and `26.3+`.
  - Authored `AerialFlockingStrategyTest.java` covering Pillar 5 ASM bytecode verification (zero `blocksMotion` references, verified `getCollisionShape(BlockGetter, BlockPos)VoxelShape` descriptor), Pillar 4 behavioral `Unsafe` `ServerLevel` simulation (`Blocks.STONE`, `Blocks.AIR`, `Blocks.SHORT_GRASS`), and Pillar 1/2 fuzz & concurrency safety.
  - Verified live MC `26.3` Fabric server boot + vanilla client join (`verify_vanilla_join.py`, `dasik-library-1.13.3.jar` staged, `stage_reached: PLAY`, zero errors).

## [1.13.3+26.1.2] - 2026-11-26

### Fixed
- **[BL-DASIK-026] `26.1.2` Dual-ABI Parity Restoration (`Dasik Library v26.1.2`)**:
  - Restored `ConfigHelper.save(Path, T, Logger)` (`)V`) via `saveInternal(...)` extraction alongside an idempotent `compileJava.doLast` ASM `ACC_BRIDGE | ACC_SYNTHETIC` bridge `save(Path, Object, Logger)Z` (`[PAT-20261120-004]` / `[ERR-20261120-004]`), satisfying both the 10 `)V` `26.1.2` consumer mods and `Better Dogs 5.7.24+26.1.2` (`)Z`).
  - Restored `PlayerVisionTracker.canSee(ServerPlayer, Entity)` overload and `StochasticUtil.getAmplifiedCount(int, int, RandomSource)` / `getAmplifiedProbability(float, int, RandomSource)` while preserving legacy `nextPoisson`, `nextGaussian`, and `rollChance`.
  - Added `DasikLibrary2612AbiParityTest` (117 total `:common:test` assertions passing) and verified zero duplicate descriptors in both `fabric` and `neoforge` JARs.

## [1.12.0]

### Added
- **[BL-DASIK-015] Public Headless Testing & VirtualPlayerBot API (`net.dasik.social.api.test`)**:
  - Authored `net.dasik.social.api.test.DasikContractVerifier`: Headless-safe JVM bytecode analyzer inspecting compiled class files and `fabric.mod.json` manifests. Detects illegal client-side imports in common classes, verifies entrypoint class resolution, checks GameRule namespace conventions, and ensures total purging of deprecated legacy guards without external ASM dependencies.
  - Authored `net.dasik.social.api.test.VirtualPlayerBot`: Lightweight server-side player bot wrapper connected via embedded Netty channels. Allows simulating player interactions, item usage (`useItem`, `useItemOnBlock`), entity interactions (`interactWithEntity`, `attack`), and lifecycle hooks safely during headless integration tests.
  - Implemented `VirtualPlayerBot.auditAllMixins()` hook validating SpongePowered Mixin method descriptors and bytecode injection targets across active ClassLoaders.
  - Authored `ContractViolationException` providing clear, actionable error summaries detailing rule breaches and offending class files.
  - Delivered 100% feature and mechanical parity across all active version anchors (`1.21.11`, `1.21.1`, and `1.20.1` as `1.4.0+<MC>`).
  - Added Maven publishing blocks (`artifactId = 'dasik-library'`) across all subprojects and published all variants to `mavenLocal()`.
  - Authored comprehensive test suites: `DasikContractVerifierTest` (Pillar 1 Chaos Fuzzing with 10k random byte streams, Pillar 5 Sidedness, manifest validation) and `VirtualPlayerBotTest` (Pillar 2 Concurrency Load with 50 threads, mixin audit, sidedness verification).

## [1.11.2]

### Fixed
- **[BL-DASIK-008] Client Sidedness Isolation (`ClientSupportScreenHelper`)**:
  - Extracted client-only `ConfirmLinkScreen.confirmLinkNow` browser opening to `net.dasik.social.api.client.gui.ClientSupportScreenHelper`.
  - Sanitized `DasikSupportHelper` and `SocialLinks` common bytecode; verified zero client class imports via `javap -c -v`.
  - Authored `ClientSupportScreenHelperTest` validating client environment gating and safety.
- **[BL-DASIK-009] SignalBus Spatial Indexing & Cast Safety (`SignalBus`)**:
  - Implemented large range spatial index bypass (`maxRange >= 256.0`), dimension check, and safe `source instanceof SocialEntity` casting.
  - Added synchronized `clear()` method for spatial index cleanup on world unloading.
  - Authored `SignalBusTest` validating high-range bypass, world isolation, and concurrency safety.
- **[BL-DASIK-010] & [BL-DASIK-011] Classloader Integrity & Genetics Bounds**:
  - Purged obsolete `PathfinderMobMixin` from mixin configurations and source tree.
  - Added defensive `instanceof GroupMember` guards across `FollowLeaderGoal`, `GroupManager`, and `AerialFlockingStrategy`.
  - Promoted `SizeStatsBuilder.SIZE_TRAIT_ID = "size"` to public static final constant.
  - Aligned `DasikAnimalGeneticsAPI` scale resolution to prioritize `"size"` with fallback to `"scale"` and saturated bounds `Math.max(0.0001f, scale)`.
- **[BL-DASIK-012] Memory-Safe Registry Cleanup & Engine Hardening**:
  - Purged redundant `SPECIES_INDEX` concurrent map from `SocialRegistry`; guarded `unregister()` against negative count underflows; added `clear()`.
  - Optimized `GroupManager.computeFlockState()` and `findAndSetLeader()` to eliminate heap allocations on hot paths.
  - Added zero-division guards to `GeneticsEngine` inbreeding math and dual health bounds checks.
  - Fixed concurrent key set iteration in `DynamicEnchantmentManager`.
  - Fixed inverted tick continuation boolean in `EntitySocialScheduler`.
- **[BL-DASIK-013] Multi-Era Anchor Parity (`1.21.11`, `1.21.1`, `1.20.1`)**:
  - Purged obsolete `ModVersionGuard.java` across all 3 legacy anchors.
  - Deleted duplicate stray folder `Dasik Library v1.21.11\Dasik Library 1.21.1`.
  - Aligned `SocialRegistry`, `DasikAnimalGeneticsAPI`, and `GeneticsEngine` across all anchors to match sovereign lead.
- **[BL-DASIK-014] Architecture Map & Release Toolchain Calibration**:
  - Authored standardized `ARCHITECTURE.md` map.
  - Added 4th deployment point (External Vault `D:\Minecraft Project Vault`) in `build.gradle` `archiveReleaseJar`.
  - Aligned `fabric.mod.json` sources and issues repository URLs.
  - Added `@DasikApiStatus.Public` annotations to `GroupMember` and `FlockState`.

## [1.11.1]

### Fixed
- **Headless Test Classpath Resolution (`build.gradle`)**: Declared `testImplementation "com.terraformersmc:modmenu:${project.modmenu_version}"` to resolve `NoClassDefFoundError: ConfigScreenFactory` in headless reflection tests.
- **Command Sidedness & Test Suite (`CommandSidednessAndHygieneTest`)**: Added test assertions verifying side-agnostic Brigadier command execution and zero client leaks.

## [1.11.0]

### Added
- **[BL-DASIK-007] Zero-Boilerplate Universal YACL Config Screen Generator (`UniversalConfigScreen`)**:
  - Implemented `net.dasik.social.api.config.ConfigOption`: Side-safe runtime annotation for config fields with zero client imports in common code.
  - Implemented `net.dasik.social.api.client.gui.YaclSafetyBridge`: Knot ClassLoader safe reflection engine for YetAnotherConfigLib v3.
  - Implemented `net.dasik.social.api.client.gui.DynamicGameRuleConfigSync`: Dynamic bi-directional synchronization between client GUI values, JSON configs, and in-game GameRules.
  - Implemented `net.dasik.social.api.client.gui.UniversalConfigScreen`: 1-line client screen generator with automated Ko-fi and Discord creator support action buttons.
  - Enhanced `net.dasik.social.api.config.GuiHelper`: Added `createUniversalFactory(...)` convenience methods with 100% backward compatibility.
  - 5-Pillar Verification: Authored `UniversalConfigScreenTest` (10k chaos fuzzing, 50-thread concurrency, AST, sidedness checks) and `YaclSafetyBridgeTest`.

## [1.8.37]

### Added
- **In-Game Creator Support Engine (`DasikSupportHelper`)**: Introduced centralized `DasikSupportHelper` providing client-safe `ConfirmLinkScreen.confirmLinkNow` browser opening for `https://ko-fi.com/dasikigaijin`, translatable UI button and tooltip components, and clickable Brigadier chat footers with `ClickEvent.OpenUrl` and hover tooltips.
- **Support Localization Keys (`en_us.json`)**: Added standardized translation keys under `dasiklibrary.support.kofi.*` for buttons, tooltips, and chat prompts.
- **Support Engine Reality Tests (`DasikSupportHelperTest`)**: Added automated JUnit 5 test suite verifying URL parsing, component composition, non-null safety, and ClickEvent URI targets.

## [1.8.36]

### Added
- **DynamicGameRuleManager Unregistration Logging & Test Suite Expansion (`DynamicGameRuleManagerTest`)**: Added class-level SLF4J logger with debug tracing for unregistration events, and expanded headless JUnit 5 assertions verifying single-rule and bulk mod rule unregistration and translation dictionary cleanup.

## [1.8.35]

### Fixed
- **Genetics Scale Attribute Modifier Delta Math (`GeneticsEngine`)**: Fixed an issue where `applyGeneticsModifiers` applied the raw scale factor `val` (e.g. `1.0f`) directly to `minecraft:scale` instead of the modifier delta `(val - 1.0f)`. This prevents vanilla animals from unintentionally spawning or rolling at 2.0x (gigantic) size.
- **Genetics Scale Reality Tests (`GeneticsScaleTest`)**: Added automated JUnit 5 test suite verifying scale factor delta math and linked attribute calculations.

## [1.8.34]

### Added
- **DynamicGameRuleManager Reality Test Suite (`DynamicGameRuleManagerTest`)**: Added comprehensive headless JUnit 5 assertions verifying standard and prefixed mod ID extraction (`ig:ore_<modid>_*`), human-readable name generation, and boundary/null-safe unregistration.

## [1.8.33]

### Added
- **Server Startup Pruning Lifecycle Hook (`ServerLifecycleEvents.SERVER_STARTING`)**: Connected `DynamicGameRuleManager.pruneOrphanedRules()` to server startup in `DasikLibraryMod`, automatically purging orphaned GameRules before player connections with diagnostic logging.

## [1.8.32]

### Added
- **Automated Orphaned Mod Registry Pruning Engine (`DynamicGameRuleManager.pruneOrphanedRules`)**: Added `pruneOrphanedRules()` and `extractModId(String ruleKey)` to automatically detect and prune orphaned dynamic GameRules and generated translations when a parent mod is uninstalled, preserving core Vanilla namespaces (`minecraft:`, `c:`, `fabric:`, `dasik-library:`).

## [1.8.31]

### Added
- **Mod Namespace Bulk Dynamic GameRule Unregistration (`DynamicGameRuleManager.unregisterModRules`)**: Added `unregisterModRules(String modId)` to allow programmatic purging of all dynamic GameRules and associated translations registered by a specific mod ID or prefixed pattern (`ig:ore_<modid>_*`).

## [1.8.30]

### Added
- **Single-Rule Dynamic GameRule Unregistration (`DynamicGameRuleManager.unregister`)**: Introduced `unregister(Identifier id)` and `unregister(String ruleName)` to allow consumer mods to explicitly unregister dynamic GameRules on demand, automatically purging internal registry references and generated translation mappings.

## [1.8.29] - 2026-08-27

### Fixed
- **Mixin Member Naming Standard (`LanguageMixin`)**: Prefixed injected method with `dasik$` (`dasik$injectDynamicGameRuleTranslations`) to ensure 100% compliance with Mixin naming standards.
- **Orphaned Mixin Removal (`PathfinderMobMixin`)**: Safely removed deprecated, unregistered experimental entity mixin file from source tree to guarantee 1:1 parity with `dasik-library.mixins.json`.
- **License Header Standardization**: Injected standard simplified GPLv3 headers across 15 internal and API source files.
- **Build Script Hygiene**: Cleaned obsolete `loom.mixin` configuration block in `build.gradle` for Loom 1.15+ compatibility.

## [1.8.28] - 2026-08-23

### Fixed
- **Dynamic GameRule World Save Persistence (`GameRuleMapMixin`)**: Added mixin to vanilla `GameRuleMap` (`SavedData`) to dynamically accept registered dynamic GameRules on `has()`, `get()`, and `set()`. Ensures dynamic GameRule values modified via `/gamerule` commands are properly saved to disk (`level.dat` / `game_rules.dat`) and persist across game and server restarts.
- **Pre-Command Tree Registry Hook (`CommandRegistrationCallback`)**: Integrated `CommandRegistrationCallback.EVENT` into `DynamicRegistryScanner.subscribe(...)` to execute discovery sweeps immediately before Brigadier compiles the `/gamerule` command tree, ensuring modded item GameRules are recognized from the very first frame without requiring `/reload`.

## [1.8.27] - 2026-08-23

### Added
- **Universal Dynamic Registry Scanner (`DynamicRegistryScanner`)**: Introduced `DynamicRegistryScanner.subscribe(...)` to allow mods to subscribe to any registry (Items, EntityTypes, Blocks, etc.) with a 3-tier discovery pipeline: startup scanning of existing entries, real-time `RegistryEntryAddedCallback` listener, and a `ServerLifecycleEvents.SERVER_STARTING` safety sweep.
- **On-Demand Dynamic GameRule Unfreeze**: Updated `DynamicGameRuleManager.register()` with `MappedRegistryAccessor` to unlock `BuiltInRegistries.GAME_RULE` on demand while registering rules and restore state in `finally`, completely eliminating registry lockouts across all consumer mods.

## [1.8.26] - 2026-08-20
### Summary
The **"Pure SemVer & Universal Compatibility"** update. Standardized `mod_version` to pure SemVer `1.8.26` without Minecraft version suffixes, confirming open-ended forward compatibility (`"minecraft": ">=26.1.2-"`) across `26.1.2`, `26.2`, `26.3`, and future Minecraft releases.
- **Pure SemVer Standardization**: Configured build to produce `dasik-library-1.8.26.jar`.
- **Multi-Version Publishing & Profile Sync**: Added publishing targets for `26.1.2`, `26.2`, `26.3` and automatic profile synchronization to `Fabric 26.1.2`, `Fabric 26.2 (1)`, `Fabric 26.x test the latest`, and `Fabric 26.3ish`.

## [1.8.25] - 2026-08-20
### Summary
The **"Modrinth Auto-Detection & Manifest Standardization"** update. Integrates comprehensive metadata, project IDs, links, and license alignment for seamless Modrinth parsing.
- **Modrinth Metadata Auto-Detection**: Added `custom.modrinth` metadata block (`projectId: "OQpYq8uX"`, `slug: "dasik-library"`), updated live contact and issue tracker URLs (`https://modrinth.com/mod/dasik-library`), corrected license identifier to `GPL-3.0-or-later`, normalized Fabric Loader version bounds (`>=0.16.10`), and declared `"fabric-api": "*"` in `depends`.

## [1.8.3] - 2026-07-11
### Summary
The **"Size-Stats Genetics API"** update. Implements a high-level builder API and helper classes to map genetic size/scale traits to other entity attributes.
- **Size-Stats Genetics API**: Introduced a high-level builder `SizeStatsBuilder` to easily configure genetics-based physical size scaling mapped to vanilla `minecraft:scale`.
- **Linked Attribute Modifiers**: Added `LinkedAttributeRegistry`, `LinkedAttribute`, and `LinkMode` to map genetics traits (like size) to other attributes (e.g., max health, movement speed, attack damage) with automatic proportional, inverse, or squared scaling.
- **GeneticsEngine Integration**: Refactored `GeneticsEngine.applyGeneticsModifiers` to apply linked modifiers automatically, preserving full backward compatibility with existing TraitConfigs.

## [1.8.2] - 2026-06-06
### Summary
The **"GuiHelper Isolation"** update. Implemented dedicated classloader reflection resolver for ModMenu / YACL screens.
- **GuiHelper API**: Introduced `net.dasik.social.api.config.GuiHelper` dynamic configuration screen resolver utilizing classloader isolation and reflection to prevent dedicated server crashes.

## [1.8.1] - 2026-06-05
### Summary
The **"Genetics-Based Loot Modification API"** update. Implements a generic API to dynamically customize entity drops based on genetics traits.
- **Genetics-Based Loot Modification API**: Introduced `GeneticsLootModifier` functional interface and `GeneticsLootRegistry` mapping `EntityType<?>` to modifiers.
- **LivingEntityLootMixin**: Intercepts `LivingEntity.dropFromLootTable` using a `@ModifyVariable` hook to wrap the item stack consumer, allowing registered modifiers to replace, scale, or remove drops dynamically based on entity genetics.

## [1.8.0] - 2026-06-04
### Summary
The **"Universal Genetics & Breeding API"** update. Abstracts and centralizes genetics, selective breeding, inbreeding penalties, and outcross recovery from Better Dogs into a reusable library package.
- **Genetics & Breeding API**: Introduced a generic, entity-agnostic, and attribute-agnostic genetics registry and calculation engine (`net.dasik.social.api.genetics`).
- **EntityGenetics Attachment**: Registered standard persistent Fabric Attachment `dasik-library:genetics` to track parent UUIDs, inbreeding state, and dynamic trait modifiers across world save cycles.
- **Inbreeding Verification & Outcross Recovery**: Added standard calculation formulas for triangular mutations, average inheritance, inbreeding penalties, and genetic outcross recovery.

## [1.7.4] - 2026-05-26
### Summary
The **"Config Infrastructure Standardization"** update. Centralized configuration reading/writing code for all consumer mods.
- **Config Helper**: Introduced a generic `ConfigHelper` providing safe configuration loading, saving, atomic temporary file swaps, size-limit checks, version checking, and backup generation to be shared across consumer mods.

## [1.7.3] - 2026-05-26
### Summary
The **"Game Rule Helper Integration"** update. Implemented standard utility conversion methods for GameRule value queries.
- **GameRule Helpers**: Added `getPct`, `getChance`, `getProb`, and `getDecileFloat` to `DynamicGameRuleManager` to centralize math conversions (percentages, permilles, deciles) for GameRule values.

## [1.7.2] - 2026-05-26
### Summary
The **"Centralized Dual-Side Game Rule Lookup"** update. Implements support for querying game rules correctly on both client levels (singleplayer integrated server) and server levels (dedicated servers).
- **Client-Side Integrated Server Helper**: Introduced `ClientGameRuleHelper` to fetch game rules from the integrated server thread in singleplayer/local play on the client side.
- **Dedicated Server Classloading Protection**: Added client environment checks (`FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT`) to lazily load the client-side helper, preventing classloading crashes (such as missing `Minecraft` class) on dedicated servers.
- **Dual-Side Game Rule Lookups**: Refactored `DynamicGameRuleManager.getInt` and `DynamicGameRuleManager.getBoolean` to automatically detect environment type, cast `Level` to `ServerLevel` on logical servers, and fallback to `ClientGameRuleHelper` on client environments.

## [1.7.1] - 2026-05-16
### Summary
The **"Stability & Parity"** update. Implemented legacy compatibility measures and finalized the 26.1.2 terrestrial steering suite.
- **Legacy Compatibility Shim**: Added a secondary constructor to `GroupParameters` to restore binary compatibility for mods compiled against older library versions (3-float signature).
- **API Hardening**: Finalized the 10-parameter record structure for advanced terrestrial steering including weights for Cohesion, Separation, and Alignment.

## [1.6.9+build.23] - 2026-04-22
- **Leader Teleportation**: `FollowLeaderGoal` and Flocking Strategies now support teleportation when followers fall too far behind (default: 144 blocks sq), matching vanilla wolf parity.
- **Water Navigation**: Terrestrial group members now temporarily ignore water pathfinding penalties when following a leader across bodies of water.

## [1.6.9+build.16] - 2026-04-15
- **Cached Boids Pattern**: Implemented `FlockState` to shift from $O(N^2)$ sibling polling to $O(N)$ aggregated state computation, drastically reducing server overhead for large swarms.
- **Biomechanical Refactor**: Rewrote `AerialFlockingStrategy` with proper Alignment, Cohesion, and Separation steering.
- **Movement Smoothing**: Replaced terrestrial `navigation.stop()` with Distance-Based Linear Interpolation (Lerp) for jitter-free ground following.
- **Snapshot 26.1 Alignment**: Integrated native support for `Attributes.WAYPOINT_TRANSMIT_RANGE` and `Attributes.WAYPOINT_RECEIVE_RANGE`.
- **Optimization**: Implemented Tick Staggering in `FollowLeaderGoal` to distribute AI load evenly across the tick loop.

## [1.6.9+build.15] - 2026-04-13

### Changed
- **Migration**: Updated workspace to target Minecraft version `26.1.2` ("Tiny Takeover" Release).


# Release History

## v1.6.9+build.13 - 2026-03-04

- **Source Recovery**: Successfully restored the full feature set of `build.10` via high-fidelity decompilation. This process was necessary because local `build.10` source changes had not been synchronized with the Git repository during a transition, necessitating a recovery from the compiled JAR.
- **API Adaptation**: Resolved critical type-safety issues in `DynamicGameRuleManager` caused by Mojang API changes in Snapshot 10.

## v1.6.9+build.12 - 2026-03-04

- **Systemic Refactor**: Overhauled `SocialRegistry` for O(1) shard-based performance and fixed critical unregistration memory leaks.
- **Signal Evolution**: Converted `Signal` and `TickContext` into Java 25 `record`s for enhanced performance and immutability.
- **Interface Injection**: Implemented `PathfinderMobMixin` providing robust `SocialEntity`, `GroupMember`, and `ProfileAware` support for vanilla entities.
- **Protocol Compliance**: Injected mandatory Zenith Sovereign citations (`// Verified against: ...`) across all core API and implementation files.

## v1.6.9+build.11 - 2026-03-03

- **Project Rebuild**: Successfully rebuilt the entire project from decompiled sources with 1:1 logic parity.
- **Zenith Protocol**: Integrated full Zenith compliance, including `withSourcesJar()` and proper artifact archiving.
- **Documentation**: Synchronized all conceptual and technical documentation.

## v1.6.9+build.9 - 2026-02-21

- **Fix**: Translation key mismatch — generated keys now use `Util.makeDescriptionId()` for correct `gamerule.minecraft.<path>` format. Cache-hit path also generates translations.

## v1.6.9+build.8 - 2026-02-21

- **Stability**: Made `DynamicGameRuleManager` freeze-safe. It now checks if the GameRule registry is frozen before attempting registration, returning the existing rule or a fallback if registration is no longer possible. This prevents crashes during late-discovery JIT registration (e.g., during world generation).

## v1.6.9+build.7 - 2026-02-21

- **Compatibility**: Reverted Mixin compatibility level from `JAVA_25` to `JAVA_22` to resolve warning.

## v1.6.9+build.6 - 2026-02-21

- **Documentation**: Updated all READMEs and platform pages to highlight the new "Dynamic Translations" feature making GameRules human-readable.
- **Documentation**: Replaced "Architect" with "Creator" in Platform Page Author roles.

## v1.6.9+build.5 - 2026-02-21

- **DynamicGameRuleManager**: Introduced DynamicGameRuleManager capable of dynamic GameRule generation with cached human-readable string values for localization.
- **LanguageMixin**: Injects auto-generated readable GameRule names from `DynamicGameRuleManager` into Minecraft's native language map so they are properly rendered in the Game Rules configuration screen.

## v1.6.9+build.4 - 2026-02-20

- **API**: Implemented missing Leader-Follower System components (`GroupMember`, `FlockType`, `FlockingStrategy`, `GroupParameters`, `AerialFlockingStrategy`, `TerrestrialFlockingStrategy`, `GroupManager`, `FollowLeaderGoal`) to restore Concept Parity.
- **Fixed/Audit**: Addressed technical debt across Leader System. Removed unused `LivingEntity` import from `FollowLeaderGoal`, replaced deprecated `isSolid()` in `AerialFlockingStrategy`, and resolved `@NonNull` warnings in `TerrestrialFlockingStrategy` and `GroupManager` by adding explicit null assertions.

## v1.6.9 - 2026-02-15

- **Reason**: "i don't feel like it imma remove it and maybe work on it later who know when"
- **Purge**: Completely removed Bat Ecology systems from core (breeding, aerial navigation, flocking, size/scaling, aging mixins). Library now focuses on core social scheduler system only. Full architecture archived in `Doc/Archive/bat_ecology_history.md`.

---

## 📜 Resolved Backlog Archive

### `[BL-DASIK-026]` Restore `26.1.2` DasikLibrary ABI Parity (`ConfigHelper.save` void, `PlayerVisionTracker.canSee(ServerPlayer)`, `StochasticUtil`)
- **Resolved**: 2026-11-26
- **Category**: `[BUGFIX]` | **Priority**: `[CRITICAL]`
- **Target Scope**: `Dasik Library v26.1.2` (`1.13.3+26.1.2`) — `ConfigHelper.java`, `:common/build.gradle`, `PlayerVisionTracker.java`, `StochasticUtil.java`, `DasikLibrary2612AbiParityTest.java`, Modrinth `Fabric 26.1.2` & `NeoForge 26.1.2` profiles

### `[BL-DASIK-025]` Fix DynamicGameRuleManager Duplicate Method ClassFormatError via Idempotent Fabric Bridge Injection
- **Resolved**: 2026-11-25
- **Category**: `[BUGFIX]` | **Priority**: `[CRITICAL]`
- **Target Scope**: `Anchor 1.20.1` (`Dasik Library v1.20.1` / `FabricBridgeInjector`)

### `[BL-DASIK-024]` Fix PlayerVisionTracker ClipContext Null Entity NPE in Anchor 1.20.1
- **Resolved**: 2026-11-25
- **Category**: `[BUGFIX]` | **Priority**: `[HIGH]`
- **Target Scope**: `Anchor 1.20.1` (`Dasik Library v1.20.1`)

### `[BL-DASIK-023]` Fix Ko-fi & Discord YACL Button No-Op on MC 26.3+ (Migrate ConfirmLinkScreen to URI Overload Across All & Future Anchors)
- **Resolved**: 2026-11-19
- **Category**: `[BUGFIX]` | **Priority**: `[CRITICAL]`
- **Target Scope**: `ClientSupportScreenHelper.java` & `ClientSupportScreenHelperTest.java` across `MC-DasikLibrary`, `Dasik Library v26.1.2`, `Dasik Library v1.21.11`, `Dasik Library v1.21.1`, and `Dasik Library v1.20.1` (+ `mavenLocal` / 4-point archive sync on execution)
- **Summary**: Migrate `ClientSupportScreenHelper.openUrl(...)` from the deleted `ConfirmLinkScreen.confirmLinkNow(Screen, String)` overload to `ConfirmLinkScreen.confirmLinkNow(Screen, URI)` across all URI-capable active anchors (`1.21.1`, `1.21.11`, `26.1.2`, `26.2`, `26.3`) and future anchors (`26.x`, `26.4+`, `2x.x+`), harden `1.20.1`'s legacy `(String, Screen, boolean)` path with `URI.create(...)` syntax validation and safe `instanceof Screen` narrowing, and enforce a Pillar 5 bytecode contract test so clicking Ko-fi or Discord buttons in any YACL config screen reliably opens Minecraft's `ConfirmLinkScreen`.

### `[BL-DASIK-021]` Transitive Vanilla-Client Server Compatibility: Forge 1.20.1 DisplayTest & DasikSupportHelper Fallback Text
- **Resolved**: 2026-11-25
- **Category**: `[BUGFIX]` | **Priority**: `[CRITICAL]`
- **Target Scope**: `DasikLibraryNeoForge.java`, `META-INF/mods.toml`, `META-INF/neoforge.mods.toml` (`Dasik Library 1.20.1`), `DasikSupportHelper.java` (all anchors), `Maven Local` republish + `Sidedness/Handshake ContractTest`

### `[BL-DASIK-020]` Native Multi-Loader Port (Fabric + NeoForge) for Minecraft 26.1.2
- **Resolved**: 2026-11-25
- **Category**: `[FEATURE]` | **Priority**: `[HIGH]`
- **Target Scope**: `Native Multi-Loader 3-Module Conversion (:common, :fabric, :neoforge)`

### `[BL-DASIK-019]` Native Multi-Loader Port (Fabric + NeoForge) for Minecraft 1.21.11
- **Resolved**: 2026-11-25
- **Category**: `[FEATURE]` | **Priority**: `[HIGH]`
- **Target Scope**: `Native Multi-Loader 3-Module Conversion (:common, :fabric, :neoforge)`

### `[BL-DASIK-017]` Storefront Reconciliation: Align Mod Pages with Current Public Release
- **Resolved**: 2026-11-25
- **Category**: `[GOVERNANCE]` | **Priority**: `[HIGH]`
- **Target Scope**: `Platform Documentation & Metadata`
- **Summary**: Reconcile Modrinth and CurseForge storefront descriptions to reflect 100% ground-truth features of the current public release (Modrinth `1.4.0+1.21.11` / CurseForge `1.4.0+1.21.1`), strictly purging unreleased, in-development, or early-access mechanics.
