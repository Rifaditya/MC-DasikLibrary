# Changelog

## [1.14.0] - 2026-12-02

### Added
- **Universal Command Framework v2 (`UniversalCommandRegistry`, `GameRuleCommandBridge`, `BL-DASIK-029`)**:
  - Added `.withAlias(String)`, `.withHelpBuilder(Function<String, Component>)`, `.withRootHintBuilder(Function<String, Component>)`, `.withCustomStatus(Function<ServerLevel, Component>)`, `.withSuppressBridgeStatusDump(boolean)`, `.withCustomSubcommand(LiteralArgumentBuilder, syntaxSuffix, descriptionFallback)`, and `.buildAll()` with per-literal `activeLiteral` capture across root hints, help sheets, and status query click suggestions.
  - Added `GameRuleCommandBridge` no-rule convenience overloads (`registerBoolean`, `registerInteger`, `registerDouble`, `registerString`), `.withStrictBounds(boolean)` (rejecting out-of-bounds ints/doubles with `ERROR_PARSE` without mutating state when enabled), `.withKeyNormalizer(UnaryOperator<String>)`, `.registerAlias(alias, canonicalKey)`, and case-insensitive `normalizedIndex` lookups while preserving canonical `getRegisteredKeys()`.

### Fixed
- **Sibling-Isolated Help Lines & Headless Level Resolution (`UniversalCommandRegistry`)**: Isolated clickable syntax tokens from plain translatable descriptions in `buildHelpLine(...)`, updated root hint hover text to suggest the active literal, and added `resolveLevel(CommandSourceStack)` fallback to `server.overworld()` when `source.getLevel()` is null.
- **Bounds & Non-Finite Number Guards (`GameRuleCommandBridge`)**: Rejected `min > max` and `NaN` bounds on registration with `IllegalArgumentException`, and rejected `Double.isNaN` / `Double.isInfinite` inputs in `setValue(...)` with `SetResult.errorParse(...)`.

## [1.13.4] - 2026-12-01

### Changed
- **Once-Ever First-World Greeting (`ClientPromptManager`, `DasikClientConfig`)**: Persisted `worldStartGreetingShown` in `config/dasik_library_client.json` so the 8-second creator welcome greeting fires only once ever per Minecraft install instead of repeating on every world join or reconnect.

### Fixed
- **Persistent Milestone Prompt Deduplication (`ClientPromptManager`, `DasikClientConfig`)**: Added persistent `shownMilestones` tracking in `config/dasik_library_client.json` with null-safe legacy deserialization, preventing already-earned milestone prompts from re-triggering on save reload or server reconnect.

## [1.13.3] - 2026-11-30

### Fixed
- **MC 26.3+ Flying Flock Collision Compatibility (`AerialFlockingStrategy`)**: Replaced removed `BlockState.blocksMotion()` calls with cross-version collision-shape checks (`!getCollisionShape(...).isEmpty()`), preventing `NoSuchMethodError` crashes for flying flock mobs on Minecraft 26.3+ while preserving accurate floor and ceiling avoidance across air, grass, and solid blocks *(Reported by @D3M0NQTR on GitHub Issue #2)*.

## [1.13.2] - 2026-11-23

### Added
- **Unified Creator Support Prompt Engine (`DasikPromptRegistry`, `ClientPromptManager`, `DasikLibraryClientMod`)**: Added centralized world-start welcome greeting (delivered 8 seconds / 160 ticks post-join, suppressed across dimension portal transitions) and milestone advancement prompt queue (3-second post-advancement delay with a 5-minute / 6000-tick global FIFO cooldown).
- **Client Configuration Persistence (`DasikClientConfig`)**: Added atomic client-side JSON persistence (`config/dasik_library_client.json`) with `showSupportPrompts` and `showWorldStartGreeting` toggles, decoupled from `FabricLoader` for headless unit testing.
- **YACL Opt-Out Toggle (`ClientSupportScreenHelper`, `UniversalConfigScreen`, `DasikSupportHelper`)**: Added `Show Support Prompts in Chat` (`createSupportPromptsOption()`) to YACL configuration categories and updated `DasikSupportHelper` labels to `Component.translatableWithFallback(...)`.

## [1.13.1] - 2026-11-21

### Fixed
- **ConfirmLinkScreen URI Migration for MC 26.3+ (`ClientSupportScreenHelper`)**: Migrated `ClientSupportScreenHelper.openUrl` from the deleted `ConfirmLinkScreen.confirmLinkNow(Screen, String)` overload to `ConfirmLinkScreen.confirmLinkNow(Screen, URI)` to eliminate runtime `NoSuchMethodError` when clicking Ko-fi or Discord support buttons in YACL configuration screens on Minecraft 26.3+ and future releases.
- **URI Syntax & Malformed URL Safety**: Added safe `URI.create(url.trim())` parsing guarded against `IllegalArgumentException` and `NullPointerException`, preventing client crashes on invalid or malformed URL strings.
- **Pillar 5 Bytecode Descriptor Contract**: Enforced automated bytecode verification in `ClientSupportScreenHelperTest` asserting `(Lnet/minecraft/client/gui/screens/Screen;Ljava/net/URI;)V` presence and total elimination of `(Lnet/minecraft/client/gui/screens/Screen;Ljava/lang/String;)V`.

## [1.13.0]

### Added
- **5-Pillar Autonomous Verification Harness (`net.dasik.social.test`)**: Added comprehensive test suites: `DasikLibraryStressFuzzTest` (60k chaos iterations), `DasikLibraryConcurrencyLoadTest` (50 concurrent worker threads), `DasikLibraryCommandTest` (Brigadier AST & permission validation), `DasikLibraryGameTest` (headless server simulation), and `DasikLibrarySidednessContractTest` (raw bytecode constant-pool scanner and 100% single-line GPLv3 license hygiene).
- **Multi-Era Lockstep Parity**: Full parity across 1.20.1, 1.21.1, 1.21.11, and 26.2+.

## [1.12.0]

### Added
- **Public Headless Testing & Verification Framework (`net.dasik.social.api.test`)**: Added high-performance, studio-wide verification APIs for downstream mods, enabling headless integration tests without spawning heavy client windows.
- **Universal Bytecode & Manifest Contract Verifier (`DasikContractVerifier`)**: Headless-safe JVM bytecode analyzer inspecting compiled class files and `fabric.mod.json` manifests. Detects illegal client-side imports in common classes, verifies entrypoint class resolution, checks GameRule namespace conventions, and ensures total purging of deprecated legacy guards.
- **Headless Virtual Player Bot (`VirtualPlayerBot`)**: Lightweight server-side player bot wrapper connected via embedded Netty channels. Allows simulating player interactions, item usage (`useItem`, `useItemOnBlock`), entity interactions (`interactWithEntity`, `attack`), and lifecycle hooks safely during headless integration and GameTest execution.
- **Pillar 5 Mixin Linkage Auditor (`VirtualPlayerBot.auditAllMixins()`)**: Autonomous audit hook validating SpongePowered Mixin method descriptors and bytecode injection targets across active ClassLoaders.
- **Architectural Violation Reporting (`ContractViolationException`)**: Standardized exception providing clear, actionable error summaries detailing rule breaches and offending class files.

## [1.11.2]

### Fixed
- **Client Sidedness Isolation (`ClientSupportScreenHelper`)**: Extracted all `ConfirmLinkScreen` browser opening logic to client-only helper class, purifying `DasikSupportHelper` and `SocialLinks` common bytecode of any `net.minecraft.client.*` imports.
- **SignalBus Spatial Indexing & Cast Safety (`SignalBus`)**: Added fast bypass for large signal ranges (`maxRange >= 256.0`), dimension check, and defensive `source instanceof SocialEntity` casting.
- **Vanilla Classloader Integrity**: Purged obsolete `PathfinderMobMixin` from mixin configurations and source tree; added defensive `instanceof GroupMember` guards across `FollowLeaderGoal`, `GroupManager`, and `AerialFlockingStrategy`.
- **Saturated Genetics Bounds & Scale Alignment (`DasikAnimalGeneticsAPI`)**: Replaced restrictive 0.5x–2.0x clamping with saturated bounds (`Math.max(0.0001f, scale)`), and standardized trait ID resolution to prioritize `"size"` with fallback to `"scale"`.
- **Memory-Safe Registry Cleanup (`SocialRegistry`)**: Purged redundant `SPECIES_INDEX` concurrent map; guarded `unregister()` to prevent counter underflows; added synchronized `clear()` method for world teardowns.

## [1.11.1]

### Fixed
- **Headless Test Classpath Resolution (`build.gradle`)**: Declared `testImplementation "com.terraformersmc:modmenu:${project.modmenu_version}"` to ensure reflection tests for `UniversalConfigScreen` and `ModMenuIntegration` pass cleanly in headless environments.
- **Command Sidedness & Test Suite Expansion (`CommandSidednessAndHygieneTest`)**: Added test assertions verifying command tree safety, zero client leaks in command dispatchers, and side-agnostic execution.

## [1.11.0]

### Added
- **Zero-Boilerplate Universal YACL Config Screen Generator (`UniversalConfigScreen`)**: Introduced a 1-line client configuration GUI generator for YetAnotherConfigLib (YACL) v3 with full ModMenu integration (`createUniversalFactory`), eliminating 80–120 lines of repetitive category and group boilerplate per mod.
- **Side-Safe Configuration Field Annotation (`@ConfigOption`)**: Added `@ConfigOption` annotation in `net.dasik.social.api.config` for declaring config option fields (category, group, name, description, slider, min, max) in common code with 0 client imports, guaranteeing complete dedicated server classloader safety.
- **Knot ClassLoader Reflection Safety Bridge (`YaclSafetyBridge`)**: Dynamic reflection wrapper for YACL v3 allowing mods to offer rich client configuration screens when YACL is present while gracefully falling back without errors when YACL is absent.
- **Dynamic 2-Way GameRule Configuration Synchronization (`DynamicGameRuleConfigSync`)**: Bidirectional real-time synchronization between in-game GameRules, client GUI option changes, and custom JSON configuration files.
- **Automated Creator Support Integration**: Automatically injects centralized Discord community and Ko-fi creator support buttons into every generated configuration category.
- **5-Pillar Autonomous Test Verification**: Added extensive chaos fuzzing (10k property iterations), multi-threaded concurrency stress testing (50 threads), and Knot ClassLoader isolation tests.

## [1.10.0]

### Added
- **Universal Brigadier Command Framework (`net.dasik.social.api.command`)**: Introduced a standardized, fluent command framework for Minecraft Fabric mods, simplifying the creation of in-game administration, debugging, and configuration commands.
- **Fluent Command Tree Builder (`DasikCommandTreeBuilder`)**: Added an expressive builder facilitating root command creation, permission handling, subcommands (`help`, `status`, `get`, `set`, `reset`, `reload`), tab completion, and automated error feedback.
- **Dynamic 2-Way GameRule Synchronization (`GameRuleCommandSync`)**: Integrated bidirectional synchronization between Brigadier command nodes and vanilla/dynamic GameRules with instant feedback and runtime notification callbacks.
- **Centralized Feedback Formatter (`CommandFeedbackFormatter`)**: Unified formatting for success notices, warning alerts, value displays, and clickable community footers across commands.
- **Headless Unit Verification**: Added comprehensive unit test coverage verifying command tree construction, argument dispatching, and feedback formatting.

## [1.9.2]

### Fixed
- **Official Permanent Discord Invite Link**: Corrected `SocialLinks.DISCORD_INVITE_URL` from the provisional invite to the permanent official invite (`https://discord.gg/EV99bgAFqb`). Updated `fabric.mod.json` contact and ModMenu `modmenu.discord` entries accordingly. All in-game Discord touchpoints (YACL button, command footer, browser opener) now resolve to the correct permanent community link.

## [1.9.1]

### Added
- **Discord YACL Configuration Button (`DasikSupportHelper.createDiscordYaclButton`)**: Added dynamic reflection-based builder for YetAnotherConfigLib (YACL) `ButtonOption` integrating direct access to the official Discord community server with localized labels, descriptions, and client-safe click actions.
- **Combined Community & Support Command Footer (`DasikSupportHelper.getCommandFooter`)**: Upgraded Brigadier command footers to a unified single-line format rendering both Discord community (`[Join Discord]`) and creator support (`[Support on Ko-fi]`) clickable links with dedicated color schemes, hover tooltips, and `ClickEvent.OpenUrl` handlers.
- **Discord Command Footer Component (`DasikSupportHelper.getDiscordCommandFooter`)**: Introduced standalone Discord clickable chat component method.
- **Discord Localization Strings (`en_us.json`)**: Added standardized translation keys under `dasiklibrary.support.discord.*` for config button labels, button text, tooltips, and chat prompt links.
- **Support Engine Reality Tests Expansion (`DasikSupportHelperTest`)**: Expanded automated JUnit 5 test suite verifying Discord translatable components, combined command footer multi-sibling structure, link ClickEvent URIs, and headless button builder safety.

## [1.9.0]

### Added
- **Centralized SocialLinks Java API (`net.dasik.social.api.SocialLinks`)**: Introduced official public API (`@DasikApiStatus.Public`) centralizing community links across the Dasik ecosystem, including the Discord community invite (`https://discord.gg/EV99bgAFqb`), Ko-fi support (`https://ko-fi.com/dasikigaijin`), GitHub profile (`https://github.com/Rifaditya`), and Dasik MC Studio Mod Portal (`https://dasik-mc-studio.pages.dev`).
- **Cached URI Accessors**: Added pre-parsed, cached `URI` getters (`getDiscordUri()`, `getKofiUri()`, `getGithubUri()`, `getModPortalUri()`) to eliminate redundant parsing across add-ons and UI components.
- **Client-Safe Browser Launchers**: Added `@Environment(EnvType.CLIENT)` browser opener methods (`openDiscord(Screen)`, `openKofi(Screen)`, `openUrl(Screen, String)`) utilizing Minecraft's standard `ConfirmLinkScreen.confirmLinkNow` with null/blank validation, FabricLoader environment verification, and defensive try-catch safety.
- **SocialLinks Reality Test Suite (`SocialLinksTest`)**: Added automated JUnit 5 test suite verifying URL parsing, URI cache consistency, and headless browser opening safety.

## [1.8.40]

### Added
- **Official Discord Community & ModMenu Integration (`fabric.mod.json`)**: Added official Discord community invite link (`https://discord.gg/EV99bgAFqb`) to metadata contact information and ModMenu direct links (`modmenu.discord`), enabling direct community access, discussions, and support directly from the in-game mods menu.

## [1.8.39]

### Added
- **Branded API Governance Subsystem (`@DasikApiStatus` & `@APIDasikStatus`)**: Introduced formal lifecycle and visibility annotations (`.Public`, `.Internal`, `.Experimental`) under `net.dasik.social.api.annotation`. Meta-annotated with `org.jetbrains.annotations.ApiStatus` for instant IDE warning highlights across developer toolchains.
- **Client Side-Safety Enforcements (`@Environment(EnvType.CLIENT)`)**: Formally annotated client-only UI, screen, and config builders in `DasikSupportHelper`, `GuiHelper`, and `ClientGameRuleHelper` to strictly guard client-server classloading boundaries.
- **Internal Engine Encapsulation**: Formally encapsulated internal schedulers, ticking engines, and registries (`GlobalSocialSystem`, `EntitySocialScheduler`, `SocialRegistry`, `GroupManager`, `DefaultProfileManager`, `ModVersionGuard`) under `@DasikApiStatus.Internal`.
- **API Status Test Suite (`DasikApiStatusTest`)**: Added automated JUnit 5 reflection tests verifying annotation metadata, class-level retention, and target element applicability.

## [1.8.38]

### Added
- **Centralized YACL Creator Support Button Helper (`DasikSupportHelper.createYaclButton`)**: Added dynamic reflection-based builder that instantiates `dev.isxander.yacl3.api.ButtonOption` with Ko-fi title, description, and click action safely without hard compile-time or runtime classpath dependencies.
- **Headless Safety Test Expansion (`DasikSupportHelperTest`)**: Added automated JUnit 5 test verifying `createYaclButton()` executes safely and returns cleanly in headless test environments.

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

### Changed
- **Pure SemVer Standardization**: Standardized `mod_version` to pure SemVer `1.8.26` (`dasik-library-1.8.26.jar`) without Minecraft version suffixes, reflecting its universal forward compatibility (`"minecraft": ">=26.1.2-"`) across all Modern releases (`26.1.2`, `26.2`, `26.3`, and future drops).
- **Multi-Version Publishing & Profile Sync**: Configured Modrinth and CurseForge publishing to explicitly declare compatibility across `26.1.2`, `26.2`, and `26.3`. Updated automated release deployment to sync directly into `Fabric 26.1.2`, `Fabric 26.2 (1)`, `Fabric 26.x test the latest`, and `Fabric 26.3ish` profile mod directories.

## [1.8.25] - 2026-08-20

### Fixed
- **Modrinth Metadata Auto-Detection**: Added `custom.modrinth` metadata block (`projectId: "OQpYq8uX"`, `slug: "dasik-library"`), updated live contact and issue tracker URLs (`https://modrinth.com/mod/dasik-library`), corrected license identifier to `GPL-3.0-or-later`, normalized Fabric Loader version bounds (`>=0.16.10`), and declared `"fabric-api": "*"` in `depends`. Enables instant automatic metadata, loader, dependency, and game version recognition on Modrinth.

## [1.8.24] - 2026-08-19

### Fixed
- **Gamerule Codec Range Serialization**: Updated `DynamicGameRuleManager.IntegerBuilder` to support full 32-bit integer ranges (`[Integer.MIN_VALUE : Integer.MAX_VALUE]`) and use unbounded `Codec.INT` by default. Automatically expands codec and argument bounds to encompass negative default values (e.g. negative health or damage percentages), preventing Mojang Codec `IllegalStateException` crashes during world saving and loading.

## [1.8.23] - 2026-08-19

### Optimized & Refactored
- **Pure On-Demand Fast-Math Vision Engine**: Refactored `PlayerVisionTracker` from a heavy background polling tick loop into a 100% on-demand, static utility engine, reducing idle background server CPU load to zero.
- **3-Stage Fast-Fail Sightline Pipeline**:
  - Stage 1: Fast-fail distance check (`distSq > maxRadiusSq`).
  - Stage 2: Vector dot-product FOV cone filtering ($\hat{v}_{\text{look}} \cdot \hat{v}_{\text{target}} < \cos(\text{fovAngle})$) instantly rejecting entities behind or outside the player's viewcone in 0.0001μs without checking voxel geometry.
  - Stage 3: Direct single eye-to-eye line-of-sight raycast (`target.getEyePosition()`) with a configurable `0.30m` contact buffer.

## [1.8.9] - 2026-08-01

### Fixed
- **Minecraft 26.1.2 Compatibility**: Adjusted `fabric.mod.json` dependency bounds to `"minecraft": ">=26.1.2-"` to ensure `dasik-library` loads seamlessly on both MC 26.1.2 and MC 26.2+.
- **ModVersionGuard Class Check**: Updated `ModVersionGuard.checkClass` in `DasikLibraryMod` to check `"net.minecraft.world.entity.EntityType"` (present on 26.1.2 and 26.2+) instead of `EntityTypes` (introduced in 26.2). Resolves GitHub issue #1.

## [1.8.4] - 2026-07-22

### ⚠️ Version Guard Notice
- Includes zero-dependency `ModVersionGuard` pre-release protection. Halts startup with an explicit warning banner if run on incompatible Minecraft drops or missing core dependencies (`fabric-api`) to prevent world save corruption.

### Fixed
- **ModVersionGuard ClassLoader Patch**: Updated `ModVersionGuard.java` to resolve target classes via `Thread.currentThread().getContextClassLoader()` for Knot ClassLoader integration during startup.

## [1.8.3] - 2026-07-20

### Changed
- **Minecraft 26.2 Support**: Updated library build configuration and compatibility bounds for Minecraft 26.2.

## [1.8.1] - 2026-06-05

### Added
- **Genetics-Based Loot Modification API**: Introduced `GeneticsLootModifier` functional interface and `GeneticsLootRegistry` mapping `EntityType<?>` to modifiers.
- **LivingEntityLootMixin**: Intercepts `LivingEntity.dropFromLootTable` using a `@ModifyVariable` hook to wrap the item stack consumer, allowing registered modifiers to replace, scale, or remove drops dynamically based on entity genetics.

## [1.8.0] - 2026-06-04

### Added
- **Genetics & Breeding API**: Introduced a generic, entity-agnostic, and attribute-agnostic genetics registry and calculation engine (`net.dasik.social.api.genetics`).
- **EntityGenetics Attachment**: Registered standard persistent Fabric Attachment `dasik-library:genetics` to track parent UUIDs, inbreeding state, and dynamic trait modifiers across world save cycles.
- **Inbreeding Verification & Outcross Recovery**: Added standard calculation formulas for triangular mutations, average inheritance, inbreeding penalties, and genetic outcross recovery.

## [1.7.4] - 2026-05-26

### Added
- **Config Helper**: Introduced a generic `ConfigHelper` providing safe configuration loading, saving, atomic temporary file swaps, size-limit checks, version checking, and backup generation to be shared across consumer mods.

## [1.7.3] - 2026-05-26

### Added
- **GameRule Helpers**: Added `getPct`, `getChance`, `getProb`, and `getDecileFloat` to `DynamicGameRuleManager` to centralize math conversions (percentages, permilles, deciles) for GameRule values.

## [1.7.2] - 2026-05-26

### Added
- **Client-Side Integrated Server Helper**: Introduced `ClientGameRuleHelper` to fetch game rules from the integrated server thread in singleplayer/local play on the client side.
- **Dedicated Server Classloading Protection**: Added client environment checks (`FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT`) to lazily load the client-side helper, preventing classloading crashes (such as missing `Minecraft` class) on dedicated servers.

### Changed
- **Dual-Side Game Rule Lookups**: Refactored `DynamicGameRuleManager.getInt` and `DynamicGameRuleManager.getBoolean` to automatically detect environment type, cast `Level` to `ServerLevel` on logical servers, and fallback to `ClientGameRuleHelper` on client environments.

## [1.7.1] - 2026-05-16

### Added
- **Legacy Compatibility Shim**: Added a secondary constructor to `GroupParameters` to restore binary compatibility for mods compiled against older library versions (3-float signature).

### Changed
- **API Hardening**: Finalized the 10-parameter record structure for advanced terrestrial steering including weights for Cohesion, Separation, and Alignment.

## [1.7.0] - 2026-05-11

### Added
- **Parameterized Boids Weights**: Added `alignmentWeight`, `cohesionWeight`, and `separationWeight` to `GroupParameters` for advanced aerial murmuration control.
- **Movement Stability Triggers**: Integrated `startDistance` and `stopDistance` logic into `FollowLeaderGoal`. Entities now only engage movement logic when a significant threshold is reached, reducing pathfinding overhead and jitter.

### Changed
- **API (Breaking)**: Updated `GroupParameters` record to include Boids weights and distance triggers. Consumer mods must update constructor calls to `1.7.0` specification.
- **Aerial Refinement**: `AerialFlockingStrategy` now utilizes the new weighted Boids parameters, enabling realistic "Starlings" style murmuration behavior for flying entities.
- **Terrestrial Optimization**: Land-bound flocking now respects the `stopDistance` parameter to prevent pushing/jittering when at the destination.

## [1.6.9+build.24] - 2026-05-08

### Added
- **Enchantment API**: Added `DynamicEnchantmentManager` to handle GameRule-based enchantment capping in Mixins.
- **Projectile API**: Added `ProjectileEffectHelper` to encapsulate threshold-based high-velocity effects (Sonic Juice).

## [1.6.9+build.23] - 2026-04-22

### Added
- **Leader Teleportation**: `FollowLeaderGoal` and Flocking Strategies now support teleportation when followers fall too far behind (default: 144 blocks sq), matching vanilla wolf parity.
- **Water Navigation**: Terrestrial group members now temporarily ignore water pathfinding penalties when following a leader across bodies of water.

## [1.6.9+build.22] - 2026-04-16

### Changed
- **Dynamic AI Parameters**: Removed `final` modifier from `FollowLeaderGoal.parameters`, enabling runtime AI behavior shifts without goal reconstruction.
- **New API**: Added `FollowLeaderGoal.setParameters(GroupParameters)` — allows subclasses and consumer mods to update flocking parameters live (e.g., from a GameRule change).

## [1.6.9+build.21] - 2026-04-16

### Added
- **FlockState API Expansion**: Added `memberCount` field and accessors to `FlockState`.
- **Infrastructure**: `GroupManager.computeFlockState()` now automatically calculates and caches the total member count of a pack, allowing mods to read the size without performing $O(N)$ entity searches.

## [1.6.9+build.20] - 2026-04-15

### Changed
- **Infrastructure**: Upgraded Fabric Loader to `0.19.1` to provide native support for **Java 25** Mixins.
- **Sovereign Compliance**: Restored `compatibilityLevel: "JAVA_25"` in `dasik-library.mixins.json`, removing all Knot/Fabric subsystem warnings.
- **Dependencies**: Synchronized with Fabric API `0.145.4+26.1.2`.

## [1.6.9+build.16] - 2026-04-15

### Added
- **Cached Boids Pattern**: Implemented `FlockState` and `computeFlockState` to shift from $O(N^2)$ calculations to efficient $O(N)$ aggregated state computation.
- **Biomechanical Steering**: Full Alignment, Cohesion, and Separation logic for `AerialFlockingStrategy`.
- **Snapshot 26.1 Attributes**: Native integration with `Attributes.WAYPOINT_TRANSMIT_RANGE` and `Attributes.WAYPOINT_RECEIVE_RANGE`.

### Changed
- **Performance**: Implemented Tick Staggering in `FollowLeaderGoal` to spread AI load over 10 ticks.
- **Movement Smoothing**: Switched `TerrestrialFlockingStrategy` to Distance-Based Linear Interpolation (Lerp) for smoother ground movement.

## [1.6.9+build.15] - 2026-04-13

### Changed
- **Migration**: Updated workspace to target Minecraft version `26.1.2` ("Tiny Takeover" Release).
- **API Break Fix**: Remapped `DynamicGameRuleManager` gamerule retrievals. `Level` and `ClientLevel` no longer natively carry `getGameRules()`. Wrapped getters downstream to correctly filter and cast into `ServerLevel` bound logic.

## [1.6.9+build.14] - 2026-03-04

### Added
- **DynamicGameRuleManager UI Tooltips**: Refactored `DynamicGameRuleManager` to use a Builder pattern, allowing mods to supply custom localized names and descriptions (tooltips) for their gamerules.

### Changed
- **API**: Deprecated old static functional methods `registerInteger` and `registerBoolean` in favor of the new parameterized Builder pattern, keeping them entirely functional for backward compatibility.

## [1.6.9+build.13] - 2026-03-04

### Added
- **Source Recovery**: Successfully restored the full feature set of `build.10` via high-fidelity decompilation (CFR). This process was necessary because local `build.10` source changes had not been synchronized with the Git repository during a transition, necessitating a recovery from the compiled JAR.
- **Snapshot Stability**: Final architectural validation for Minecraft Snapshot 10 (26.1 Snapshot 10).

### Fixed
- **Mojang API Adaptation**: Corrected `DynamicGameRuleManager` type-safety and registry access issues following Snapshot 10's API modifications.

## [1.6.9+build.12] - 2026-03-04

### Added
- **Systemic Refactor**: Overhauled `SocialRegistry` for O(1) shard-based performance and fixed critical unregistration memory leaks.
- **Signal Evolution**: Converted `Signal` and `TickContext` into Java 25 `record`s for enhanced performance and immutability.
- **Interface Injection**: Implemented `PathfinderMobMixin` providing robust `SocialEntity`, `GroupMember`, and `ProfileAware` support for vanilla entities.
- **Protocol Compliance**: Injected mandatory Zenith Sovereign citations (`// Verified against: ...`) across all core API and implementation files.

### Changed
- **Version Bump**: Incrementing to build.12 following systemic core overhaul.

## [1.6.9+build.11] - 2026-03-03

### Added
- **Project Rebuild**: Successfully rebuilt the entire project from decompiled sources with 1:1 logic parity.
- **Zenith Protocol**: Integrated full Zenith compliance, including `withSourcesJar()` and proper artifact archiving.
- **Documentation**: Synchronized all conceptual and technical documentation with the official repository.

### Fixed
- **Decompilation Artifacts**: Resolved all type inference issues, generic mismatches, and lambda errors in the rebuilt source code.
- **Stability**: Fixed a critical `ClassCastException` risk in `GroupManager` and refined `EntitySocialScheduler` inner class logic.


## [1.6.9+build.9] - 2026-02-21

### Fixed

- **DynamicGameRuleManager**: Fixed translation key mismatch — generated keys now use `Util.makeDescriptionId()` to produce `gamerule.minecraft.<path>` format matching what Minecraft looks up. Previously generated `gamerule.<ruleName>` which never matched.
- **DynamicGameRuleManager**: Cache-hit path (rule already in registry) now also generates translations via `putIfAbsent`.

## [1.6.9+build.8] - 2026-02-21

### Fixed

- **Stability**: Made `DynamicGameRuleManager` freeze-safe. It now checks if the GameRule registry is frozen before attempting registration, returning the existing rule or a fallback if registration is no longer possible. This prevents crashes during late-discovery JIT registration (e.g., during world generation).

## [1.6.9+build.7] - 2026-02-21

### Fixed

- **Compatibility**: Reverted Mixin compatibility level from `JAVA_25` to `JAVA_22` to resolve warning.

## [1.6.9+build.6] - 2026-02-21

### Added

- **Documentation**: Updated all READMEs and platform pages to highlight the new "Dynamic Translations" feature making GameRules human-readable.

### Changed

- **Documentation**: Replaced "Architect" with "Creator" in Platform Page Author roles.

## [1.6.9+build.5] - 2026-02-21

### Added

- **DynamicGameRuleManager**: Introduced DynamicGameRuleManager capable of dynamic GameRule generation with cached human-readable string values for localization.
- **LanguageMixin**: Injects auto-generated readable GameRule names from `DynamicGameRuleManager` into Minecraft's native language map so they are properly rendered in the Game Rules configuration screen.

## [1.6.9+build.4] - 2026-02-19

### Added

- **Leader-Follower API**: Introduced modular `GroupMember`, `FlockingStrategy`, and `GroupManager` for generic swarming and flocking (Aerial and Terrestrial).
- **FollowLeaderGoal**: Added vanilla-compatible AI Goal for flocking coordination.
