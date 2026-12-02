# Technical History: DasikLibrary

## Universal Command Framework v2 [BL-DASIK-029] (2026-12-02)
- **Command Suite Extensibility (`UniversalCommandRegistry`)**: Refactored `build()` into `buildForLiteral(String activeLiteral)` and `buildAll()` supporting deduplicated command aliases (`.withAlias`), custom root-hint/help/status hooks (`.withRootHintBuilder`, `.withHelpBuilder`, `.withCustomStatus`, `.withSuppressBridgeStatusDump`), and custom subcommand help metadata (`CustomSubcommandMeta` nested class).
- **Component Sibling Isolation & Level Fallback**: Fixed click/hover style bleed in `buildHelpLine(...)` by placing clickable syntax in a dedicated sibling component alongside unstyled `Component.translatableWithFallback(...)`, and added `resolveLevel(CommandSourceStack)` falling back to `server.overworld()` for console/headless command sources.
- **Bridge Lookup, Strict Bounds & Parity (`GameRuleCommandBridge`)**: Added `normalizedIndex` secondary lookup (`.withKeyNormalizer`, `.registerAlias`), optional `.withStrictBounds(boolean)` non-mutating validation, `min > max` / `NaN` / `Infinity` guards, and the 4 no-rule convenience overloads while preserving `Status` enum ABI, 1-arg `withCustomSubcommand`, `getValue(null, key)`, and canonical `getRegisteredKeys()`.

## Unified Creator Support Prompt & Client Config Engine [BL-DASIK-022] (2026-11-23)
- **Server-Safe Prompt Registration API (`DasikPromptRegistry`)**: Added `net.dasik.social.api.prompt.DasikPromptRegistry` allowing downstream mods to register `(modId, displayName, advancementId, enabledSupplier)` milestone triggers in common initialization with zero client-side dependencies.
- **Client Session & Pacing Lifecycle (`ClientPromptManager`, `DasikLibraryClientMod`)**: Implemented `ClientPlayConnectionEvents` / `ClientTickEvents` lifecycle hooks managing single-session world-start greetings at $t = 160$ ticks (~8s), dimension portal suppression, periodic advancement progress polling, and a 5-minute (6000-tick) global FIFO pacing queue.
- **Client Config & YACL Integration (`DasikClientConfig`, `ClientSupportScreenHelper`, `UniversalConfigScreen`)**: Implemented atomic client JSON config (`config/dasik_library_client.json`), `createSupportPromptsOption()` YACL toggle (`Show Support Prompts in Chat`), and `Component.translatableWithFallback` defaults in `DasikSupportHelper`.
- **Headless Verification**: Added unit test coverage across `DasikClientConfigTest`, `DasikPromptRegistryTest`, `ClientPromptManagerTest`, and `DasikSupportHelperTest` verifying serialization, pacing cooldowns, portal suppression, and dedicated-server sidedness safety.

## 5-Pillar Autonomous Testing & Sidedness Verification Harness [BL-DASIK-004] (2026-10-29)
- **Studio 5-Pillar Testing Standard Adoption (`[BL-DASIK-004]`)**: Fully adopted the studio's mandatory 5-Pillar autonomous verification harness across `net.dasik.social.test` in lockstep across all 4 anchors (`26.2+`, `1.21.11`, `1.21.1`, `1.20.1`).
- **Pillar 1 (Chaos Property Fuzzing - `DasikLibraryStressFuzzTest`)**: Implemented 60,000 randomized chaos iterations stress-testing `PlayerVisionTracker` vector geometry/FOV bounds, `DynamicGameRuleManager` name generation/mod ID extraction, and `DasikAnimalGeneticsAPI` scale bounds with zero `NaN` leaks or unhandled exceptions.
- **Pillar 2 (Virtual Concurrency Load - `DasikLibraryConcurrencyLoadTest`)**: Implemented 50-thread virtual concurrency simulator testing concurrent dynamic GameRule registration/unregistration and `SignalBus` dispatch with zero deadlocks or `ConcurrentModificationException`.
- **Pillar 3 (Brigadier Command AST - `DasikLibraryCommandTest`)**: Implemented headless Brigadier AST verification for `DasikCommandTreeBuilder`, verifying command node hierarchy, tab completion suggestions, and non-OP mutation rejection across multi-era permission sets.
- **Pillar 4 (Headless Simulation / GameTest - `DasikLibraryGameTest`)**: Implemented headless in-engine simulation for entity flocking centroid calculations, deterministic leader election, and `FollowLeaderGoal` lifecycle without requiring display or OpenGL contexts.
- **Pillar 5 (Bytecode Sidedness Contract - `DasikLibrarySidednessContractTest`)**: Implemented raw constant-pool bytecode scanner (`CONSTANT_Utf8`) verifying 0 client imports in common classes using dynamic byte array tokens, asserted 100% single-line GPLv3 license headers, and validated live classpath Mixin target descriptors.
- **Multi-Era Parity Release**: Compiled release builds (`1.13.0` sovereign lead and `1.4.1` across legacy anchors), completed 5-point archive distribution, and synced with git lockstep (`Build = Push`).

## Universal Dual-Context Configuration Engine [BL-DASIK-016, BL-WS-033] (2026-10-26)
- **Dual-Context Client Engine (`[BL-DASIK-016]`)**: Implemented world-aware configuration screen generation in `UniversalConfigScreen` and `DynamicGameRuleConfigSync`.
- **Runtime Context Adaptation**: Dynamically alters GUI window title (`[Mod Name] — Active World: <Name>` vs `Global Defaults (New Worlds)`) and injects pinned context notice banners.
- **Live In-World GameRule Sync**: Mid-game Mod Menu edits dynamically read from and write to active `level.dat` GameRules via `worldAwareGetter()` and `worldAwareSetter()`, leaving global JSON templates unmutated.
- **Multiplayer Remote Safety**: Automatically detects remote dedicated servers (`isRemoteMultiplayerActive()`) and safely locks GUI controls into read-only informational display to eliminate client-server desync.
- **Multi-Era Lockstep Port**: Released `1.13.0` on modern sovereign anchors (`26.2+`) and ported `1.4.0` across legacy anchors (`1.21.11`, `1.21.1`, `1.20.1`).

## Universal Brigadier Command Framework [BL-DASIK-005, BL-WS-003] (2026-10-15)
- **Universal Brigadier Command Framework (`[BL-DASIK-005]`)**: Implemented `net.dasik.social.api.command` suite providing `DasikCommandTreeBuilder`, `GameRuleCommandSync`, and `CommandFeedbackFormatter`.
- **Bidirectional GameRule Sync**: Automated 2-way sync between Brigadier nodes and dynamic or vanilla GameRules with real-time feedback.
- **Fluent Tree Builder API**: Provided standard subcommands (`help`, `status`, `get`, `set`, `reset`, `reload`) with permission level verification, tab completion, and translatable hover tooltips.
- **5-Pillar Headless Verification**: Added comprehensive test coverage for command builders, argument dispatching, and feedback formatting.

## Multi-Era Parity Release [BL-DASIK-001, BL-DASIK-002, BL-DASIK-003] (2026-09-26)
- **Multi-Era API Parity Port (`[BL-DASIK-002]`)**: Ported `SocialScheduler`, `EntitySocialScheduler`, `SocialEvent`, `SocialEventRegistry`, `SignalBus`, `Signal`, `SignalType`, `BehaviorProfileManager`, `EntityBehaviorProfile`, and `BehaviorProfileRegistry` across legacy anchors (`1.20.1`, `1.21.1`, `1.21.11`).
- **Genetics & Dynamic Registry Parity (`[BL-DASIK-003]`)**: Ported `GeneticsLootModifier`, `GeneticsLootRegistry`, `ScaleLimitSupplier`, `DynamicRegistryScanner`, and `PerformanceConfig` across all legacy anchors with era-appropriate adaptations.
- **Dynamic GameRule Unregistration (`[BL-DASIK-001]`)**: Added explicit unregistration and automated lifecycle pruning sweep (`ServerLifecycleEvents.SERVER_STARTING`) for uninstalled mod rules.

## Version 1.8.29 (2026-08-27)
- **Mixin Member Naming Standard (`LanguageMixin`)**: Prefixed injected method with `dasik$` (`dasik$injectDynamicGameRuleTranslations`) to ensure 100% compliance with Mixin naming standards.
- **Orphaned Mixin Removal (`PathfinderMobMixin`)**: Safely removed deprecated, unregistered experimental entity mixin file from source tree to guarantee 1:1 parity with `dasik-library.mixins.json`.
- **License Header Standardization**: Injected standard simplified GPLv3 headers across 15 internal and API source files.
- **Build Script Hygiene**: Cleaned obsolete `loom.mixin` configuration block in `build.gradle` for Loom 1.15+ compatibility.

## Version 1.8.28 (2026-08-23)
- **Dynamic GameRule World Save Persistence (`GameRuleMapMixin`)**: Added mixin to vanilla `GameRuleMap` (`SavedData`) to dynamically accept registered dynamic GameRules on `has()`, `get()`, and `set()`.
- **Pre-Command Tree Registry Hook (`CommandRegistrationCallback`)**: Integrated `CommandRegistrationCallback.EVENT` into `DynamicRegistryScanner.subscribe(...)`.

## Version 1.8.27 (2026-08-23)
- **Universal Dynamic Registry Scanner (`DynamicRegistryScanner`)**: Introduced `DynamicRegistryScanner.subscribe(...)` with 3-tier discovery pipeline.
- **On-Demand Dynamic GameRule Unfreeze**: Updated `DynamicGameRuleManager.register()` with `MappedRegistryAccessor`.
- **Pure On-Demand Fast-Math Vision Engine**: Refactored `PlayerVisionTracker` to a 100% on-demand static utility with zero idle background CPU overhead and a 3-stage fast-fail pipeline (Distance -> Vector Dot-Product FOV -> Single Eye Raycast with contact buffer).

## Version 1.8.9 (2026-08-01)
- **Minecraft 26.1.2+ Compatibility Restoration**: Adjusted `fabric.mod.json` bounds (`">=26.1.2-"`) and updated `ModVersionGuard` check target (`EntityType`) to guarantee seamless operation on Minecraft 26.1.2 as well as 26.2+.

## Version 1.8.8 (2026-07-31)
- **Dynamic Trait Modifiers & Stat Reset API**: Added `setTrait`, `modifyTrait`, and `resetGenetics` to `DasikAnimalGeneticsAPI` for dynamic stat modification and attribute resets.

## Version 1.8.7 (2026-07-31)
- **Kinship & Pedigree API Expansion**: Added `isRelated`, `isParentOf`, `areSiblings`, and `predictInbreedingRiskPercent` to `DasikAnimalGeneticsAPI` for family tree tracking and inbreeding risk prediction.

## Version 1.8.6 (2026-07-31)
- **Universal DasikAnimalGeneticsAPI Facade**: Introduced high-level, entity-agnostic facade (`net.dasik.social.api.genetics.DasikAnimalGeneticsAPI`) providing standardized genetics getters/setters (`hasGenetics`, `getTrait`, `getHealthBonus`, `getDamageMod`, `getSpeedMod`, `isInbred`, `inherit`, `rollStats`).
- **Size-Stats & Scale API Expansion**: Added `getScale`, `setScale`, `isRunt` (`scale < 0.85f`), and `isGiant` (`scale > 1.15f`) to `DasikAnimalGeneticsAPI` with NaN/Infinity protection and `[0.5f, 2.0f]` clamping.

## Version 1.8.5 (2026-07-22)
- **ModVersionGuard Patch**: Fixed ClassLoader lookup using Knot's context/current ClassLoader.

## Version 1.8.3 (2026-07-20)
- **Minecraft 26.2 Target**: Aligned with Minecraft 26.2.
