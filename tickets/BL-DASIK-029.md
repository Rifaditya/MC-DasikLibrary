# 🎫 [BL-DASIK-029] Universal Command Framework v2 (Loader-Safe Dispatcher, Custom Help/Status Hooks, Aliases, Key Normalization & Strict Bounds)

- **Ticket ID**: `[BL-DASIK-029]`
- **Category**: `[FEATURE]` (includes `[BUGFIX]` multi-loader `common/` Fabric leak remediation)
- **Priority**: `[HIGH]`
- **Target Version**: `All Anchors` (`26.x`: `1.14.0`, `26.1.2`: `1.14.0+26.1.2`, `1.21.11`: `1.5.0+1.21.11`, `1.21.1`: `1.5.0+1.21.1`, `1.20.1`: `1.5.0+1.20.1`)
- **Scope**: `net.dasik.social.api.command.*` & Multi-Loader Entrypoints
- **Status**: `✅ RESOLVED` (Step 1/2/3 Completed `2026-12-02`)
- **Grilling Status**: `✅ PASSED` (Stage 1 Mode 1 + Stage 3 Plan QA Verified)
- **Downstream Unblocks**: [`BL-BD-023`](file:///e:/Minecraft%20Project/Vanilla%20Outsider%20Collections/Better%20Dogs%20all%20version/tickets/BL-BD-023.md)

---

## 🎯 1. Problem Statement & Downstream Motivation

`UniversalCommandRegistry`, `ModCommandDispatcher`, and `GameRuleCommandBridge` (v1) currently impose four structural blockers that prevent complex multi-rule flagship mods (such as **Better Dogs**, tracked in [`BL-BD-023`](file:///e:/Minecraft%20Project/Vanilla%20Outsider%20Collections/Better%20Dogs%20all%20version/tickets/BL-BD-023.md)) from migrating cleanly without breaking existing UX or multi-loader parity:

1. **Multi-Loader Fabric API Leak in `common/` (`1.21.1` & `1.20.1`)**: `ModCommandDispatcher.java` in `1.21.1` and `1.20.1` directly imports `net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback` inside `common/`. Calling `ModCommandDispatcher.init()` from common code throws a fatal `NoClassDefFoundError` on NeoForge `1.21.1` and Forge `1.20.1`. Additionally, `DasikLibraryMod.init()` on `1.21.11`, `1.21.1`, and `1.20.1` omits `ModCommandDispatcher.init()`.
2. **Monolithic `help` & `status` Output**: `UniversalCommandRegistry.Builder` lacks custom help/root-hint hooks, custom categorized status builders, and syntax/description metadata for custom subcommands (dumping `"Custom subcommand"` instead). Without overrides, `/status` unconditionally dumps every registered key (100–120+ lines for flagship mods), and default `buildHelpLine(...)` attaches `ClickEvent`/`HoverEvent` onto the description leaf rather than isolating the clickable token (`[PAT-20261202-001]`).
3. **Single Root Literal & Null-Level Blindness**: Dual root commands (e.g., `/betterdogs` + `/bd`) require awkward duplicate suite registrations instead of `.withAlias(...)`, and `executeStatus/Get/Set/Reset` pass raw `source.getLevel()` without falling back to `source.getServer().overworld()` when executed from console/RCON/headless sources.
4. **Rigid Bridge Key Lookup & Bounds Handling**: `GameRuleCommandBridge` lacks key normalization / alias mapping (breaking short names and camelCase aliases), has no optional `.withStrictBounds(true)` rejection mode, does not reject `Double.isInfinite` or `min > max` / `NaN` bounds, and lacks the 4 no-rule convenience overloads on `26.x`/`26.1.2`/`1.21.11` that `1.21.1`/`1.20.1` already provide.

---

## 🛡️ 2. Three Strict Anti-Goals (Creep Shield)

1. **Zero Breaking ABI or Source Changes for Existing Consumers**: Keep `Keep Gear`, `True Sleep`, and `Ore Amplifier` 100% compatible — preserve all `GameRuleCommandBridge.Status` enum constants unchanged, preserve `withCustomSubcommand(LiteralArgumentBuilder)` 1-arg signature, preserve `getValue(null, key)` cached reads, and preserve canonical keys in `getRegisteredKeys()`.
2. **Zero Client or Fabric-Only Imports in Multi-Loader `common/` Command Code**: Zero `net.minecraft.client.*` or `net.fabricmc.*` references inside `common/.../api/command/*` on `26.1.2`, `1.21.11`, `1.21.1`, and `1.20.1`.
3. **Zero Bare `Component.translatable(String)` Leaks**: Maintain 100% vanilla-client compatibility (`Server-Side Primacy`) across all help, feedback, and footer components (`Component.translatableWithFallback` + `DasikSupportHelper` fallback footers).

---

## 💣 3. Blast Radius Table

| Surface | Target Anchors | Impact & Safety Invariant |
| :--- | :--- | :--- |
| `ModCommandDispatcher` + `DasikLibraryMod` + `DasikLibraryFabric` | `1.20.1`, `1.21.1`, `1.21.11`, `26.1.2` | Remove `CommandRegistrationCallback` from `1.20.1`/`1.21.1` `common/`; wire `CommandRegistrationCallback.EVENT.register(ModCommandDispatcher::dispatchAll)` in `DasikLibraryFabric`; call `ModCommandDispatcher.init()` in `DasikLibraryMod.init()`. Keep `26.x` Fabric hook intact; fix stale `26.1.2` javadoc. |
| `UniversalCommandRegistry.Builder` | All 5 Anchors | Additive fluent methods (`withAlias`, `withHelpBuilder`, `withRootHintBuilder`, `withCustomStatus`, `withSuppressBridgeStatusDump`, `withCustomSubcommand(subcmd, syntax, desc)`, `buildAll`). Per-literal `buildForLiteral(activeLiteral)` capture + sibling-isolated `buildHelpLine` + `resolveLevel(source)`. Nested private metadata class avoids `CommandSidednessAndHygieneTest` file-level violations. |
| `GameRuleCommandBridge` | All 5 Anchors | Additive `.withKeyNormalizer`, `.registerAlias`, case-insensitive secondary `normalizedIndex`, `.withStrictBounds(boolean)` returning `SetResult.errorParse(...)`, `Double.isInfinite` / `NaN` / `min > max` guards, overworld fallback when `level == null && server != null` (keeping `getValue(null, key)` intact when no server context), plus 4 no-rule overloads on `26.x`/`26.1.2`/`1.21.11`. |
| Existing Downstream Consumers (`Keep Gear`, `True Sleep`, `Ore Amplifier`) | All Anchors | Zero behavior regression; existing default clamping, camelCase keys, and 1-arg `withCustomSubcommand` continue working unchanged. |
| Future Consumer (`Better Dogs` `[BL-BD-023]`) | All 6 Better Dogs Anchors | Unblocked once `BL-DASIK-029` is released publicly on Modrinth & CurseForge (`[PAT-20261022-001]`). |

---

## 🔬 4. Exact Technical Blueprint

### A. `ModCommandDispatcher` & Loader Entrypoints
1. **`1.21.1` & `1.20.1`**:
   - Strip `import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;` and its event call from `common/.../ModCommandDispatcher.java` (`init()` becomes pure `INITIALIZED.compareAndSet(false, true)` + SLF4J log, matching `26.1.2` & `1.21.11`).
   - Wire `CommandRegistrationCallback.EVENT.register(ModCommandDispatcher::dispatchAll);` in `fabric/.../DasikLibraryFabric.java` (`onInitialize()`).
   - Add `ModCommandDispatcher.init();` to `common/.../DasikLibraryMod.java` (`init()`).
2. **`1.21.11`**: Add `ModCommandDispatcher.init();` to `common/.../DasikLibraryMod.java` (`init()`).
3. **`26.1.2`**: Update stale javadoc `"across Minecraft 1.21.11"` -> multi-loader wording in `ModCommandDispatcher.java`.
4. **`26.x` (`MC-DasikLibrary`)**: Keep `CommandRegistrationCallback.EVENT` inside `ModCommandDispatcher.init()` (Fabric-only single module).

### B. `UniversalCommandRegistry.Builder` (All 5 Anchors)
- Preserve exact era-specific APIs:
  - `26.x`, `26.1.2`, `1.21.11`: `Commands.hasPermission(...)`, `new ClickEvent.SuggestCommand(...)`, `new HoverEvent.ShowText(...)`.
  - `1.21.1`, `1.20.1`: `source -> source.hasPermission(0|2)`, `new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, ...)`, `new HoverEvent(HoverEvent.Action.SHOW_TEXT, ...)`.
- New additive fields & fluent setters:
  - `withAlias(String alias)`: Stores lowercased non-blank aliases distinct from `rootLiteral` in a `LinkedHashSet<String>`.
  - `withHelpBuilder(Function<String, Component> helpBuilder)`: Invoked with the active root/alias literal when supplied.
  - `withRootHintBuilder(Function<String, Component> rootHintBuilder)`: Invoked with the active root/alias literal when supplied.
  - `withCustomStatus(Function<ServerLevel, Component> customStatusBuilder)`: Renders custom rich `Component` status before optional bridge key listing.
  - `withSuppressBridgeStatusDump(boolean suppress)`: Suppresses the per-key bridge loop in `executeStatus` (useful for mods with 100+ keys).
  - `withCustomSubcommand(LiteralArgumentBuilder<CommandSourceStack> subcmd, String syntaxSuffix, String descriptionFallback)`: Stores custom metadata in a nested static helper class (`CustomSubcommandMeta`) inside `UniversalCommandRegistry`; 1-arg overload delegates cleanly with null/default fallback.
  - `buildAll()`: Returns `List<LiteralArgumentBuilder<CommandSourceStack>>` containing `rootLiteral` followed by each registered alias; `build()` delegates to `buildForLiteral(rootLiteral)`; `register()` / `register(dispatcher)` registers all trees from `buildAll()` and returns the primary `rootLiteral` `LiteralCommandNode<CommandSourceStack>`.
- `buildForLiteral(String activeLiteral)`: Captures `activeLiteral` across `executeRoot`, `executeHelp`, and `executeStatus` (status click suggestions use `"/" + activeLiteral + " get " + key`).
- Default `buildHelpLine(String syntax, String transKey, String fallback, String suggestCmd)`: Isolates clickable `syntax` into its own styled sibling component appended to a plain `Component.empty()` alongside the unstyled `" - "` + `Component.translatableWithFallback(transKey, fallback)` description (`[PAT-20261202-001]`).
- Default `executeRoot`: Updates hover text to `"Click to suggest /" + activeLiteral + " help"`.
- `resolveLevel(CommandSourceStack source)`: Returns `source.getLevel()` if non-null; otherwise safely returns `source.getServer().overworld()` if `source.getServer() != null` (wrapped in `try/catch`). Wired across `executeStatus`, `executeGet`, `executeSet`, and `executeReset`.

### C. `GameRuleCommandBridge` (All 5 Anchors)
- Preserve `GameRule<T>` (`26.x`, `26.1.2`, `1.21.11`) and `GameRules.Key<...>` (`1.21.1`, `1.20.1`).
- Add the 4 no-rule convenience overloads (`registerBoolean(key, def)`, `registerInteger(key, def, min, max)`, `registerDouble(key, def, min, max)`, `registerString(key, def)`) to `26.x`, `26.1.2`, and `1.21.11` for parity with `1.21.1`/`1.20.1`.
- Bounds validation on `registerInteger`/`registerDouble`: Reject `min > max` or `Double.isNaN(min) || Double.isNaN(max)` with `IllegalArgumentException`.
- Reject `Double.isInfinite(parsed)` in `setValue(...)` with `SetResult.errorParse(...)`.
- `.withStrictBounds(boolean strictBounds)`: Default `false` (saturate + `SATURATED_WARNING`). When `true`, reject out-of-bounds ints/doubles with `SetResult.errorParse(...)` (`Status.ERROR_PARSE`) without mutating state.
- `.withKeyNormalizer(UnaryOperator<String> normalizer)`, `.registerAlias(String alias, String canonicalKey)`, and `normalizedIndex` secondary lookup map (`ConcurrentHashMap<String, String>`): Resolve trimmed/lowercased/normalized/aliased keys in `getRuleEntry`, `getValue`, and `setValue`, while keeping `rules` keyed strictly by canonical `key` so `getRegisteredKeys()` remains clean and `Keep Gear` camelCase keys are unaffected.

---

## 📊 5. SemVer Calibration Provenance Table (All 5 Anchors)

| Anchor | Current `mod_version` | Target `mod_version` | Bump Reason |
| :--- | :--- | :--- | :--- |
| **`26.x`** (`MC-DasikLibrary`) | `1.13.4` | `1.14.0` | Additive public API (`net.dasik.social.api.command.*`) |
| **`26.1.2`** (`Dasik Library v26.1.2`) | `1.13.4+26.1.2` | `1.14.0+26.1.2` | Additive public API + `common/` javadoc sync |
| **`1.21.11`** (`Dasik Library v1.21.11`) | `1.4.5+1.21.11` | `1.5.0+1.21.11` | Additive public API + `DasikLibraryMod.init()` wiring |
| **`1.21.1`** (`Dasik Library v1.21.1`) | `1.4.6+1.21.1` | `1.5.0+1.21.1` | Additive public API + Fabric `common/` leak fix |
| **`1.20.1`** (`Dasik Library v1.20.1`) | `1.4.8+1.20.1` | `1.5.0+1.20.1` | Additive public API + Forge/Fabric `common/` leak fix |

---

## 🏁 6. 5-Pillar Verification Checklist

- [x] **Pillar 1 (Chaos Fuzzing)**: Rejects `Double.NaN` / `Double.POSITIVE_INFINITY` / `Double.NEGATIVE_INFINITY` and `min > max` / `NaN` bounds; fuzzes normalizer + strict/saturated toggle without throws.
- [x] **Pillar 2 (Concurrency Load)**: Multi-threaded `registerAlias`, `withKeyNormalizer`, `getRuleEntry`, `setValue`, and `ModCommandDispatcher.registerSuite` calls remain race-free (`CommandConcurrencyTest`).
- [x] **Pillar 3 (Brigadier AST & Sibling Isolation)**: Verifies `.withAlias(...)` builds independent root + subcommand nodes, `buildHelpLine()` isolates click syntax from plain description leaf, and `withHelpBuilder` / `withCustomStatus` / `withSuppressBridgeStatusDump` / `withCustomSubcommand(..., syntax, desc)` dispatch properly.
- [x] **Pillar 4 (Headless / In-Engine)**: Verifies `resolveLevel` falls back cleanly, strict bounds return `0` without mutation, `True Sleep` `getValue(null, key)` still reads cached state, and `DasikLibraryCommandTest` passes across all 5 anchors.
- [x] **Pillar 5 (Sidedness & Hygiene Contract)**: 0 Fabric/client imports in multi-loader `common/` command classes (`CommandRegistrationCallback` verified absent from `1.20.1` & `1.21.1` `common/` + `-neoforge.jar` bytecode), valid GPLv3 headers + `@DasikApiStatus.Public` on every command `.java` file, and `verify_vanilla_join.py --path "E:\Minecraft Project\MC-DasikLibrary" --include-dasik-lib` PASS (`0` Critical, `0` Warnings).

---

## ✅ 7. Verification Evidence & Release Artifacts (Steps 1–3)

### Automated Test Suites (Step 1/2)
- **`26.x` (`MC-DasikLibrary`)**: `29` suites, `150` tests (`0` failures, `0` errors, `0` skipped)
- **`26.1.2` (`:common:test`)**: `27` suites, `130` tests (`0` failures, `0` errors, `0` skipped)
- **`1.21.11` (`:common:test`)**: `25` suites, `119` tests (`0` failures, `0` errors, `0` skipped)
- **`1.21.1` (`:common:test`)**: `26` suites, `123` tests (`0` failures, `0` errors, `0` skipped)
- **`1.20.1` (`:common:test`)**: `26` suites, `123` tests (`0` failures, `0` errors, `0` skipped)

### Audits & Distribution (Step 3)
- **`verify_vanilla_join.py --path "E:\Minecraft Project\MC-DasikLibrary" --include-dasik-lib`**: PASS (`17` projects/JARs scanned, `0` Critical, `0` Warnings)
- **`deploy_profile_jars.py --verify` + `code_auditor.py --check-profiles`**: `8/8` `+mc` JARs deployed to Modrinth profiles; `0` Critical, `0` Warnings, `0` Tech Debt (`100% CLEAN PASS`)

### Archived Release JARs (Build == Hub Archive == External Vault)
| Artifact | Bytes | SHA-256 |
| :--- | :---: | :--- |
| `dasik-library-1.14.0.jar` | `288373` | `513946F5D3EEA930FF9DC83FE5BE04322B2B58B67A8B744882223C98A4F4A157` |
| `dasik-library-1.14.0+26.1.2-fabric.jar` | `281915` | `2DC540F0371B31A01E170C0017BF99790359E71BAD450D3F07B368CB37479543` |
| `dasik-library-1.14.0+26.1.2-neoforge.jar` | `282145` | `03480AD46DA1040E3738B12040104393F25FF9821983A7D92FDEC2AE8CCEE893` |
| `dasik-library-1.5.0+1.21.11-fabric.jar` | `277084` | `E47AA9B40B6498C82D0C4540B9BADACFDBE950B7105CCE8FE9067DD52A0E0B7B` |
| `dasik-library-1.5.0+1.21.11-neoforge.jar` | `278176` | `0DEE94FD9BA000E339D1EA57744C7ECFAFF734F66A9C5DC2D05849BAB5E16A36` |
| `dasik-library-1.5.0+1.21.1-fabric.jar` | `274442` | `DD3CD7E4A6F8D074654D33EF3D4937ECD6836FC39882E3361469635B43A676C7` |
| `dasik-library-1.5.0+1.21.1-neoforge.jar` | `276555` | `910B1BAC47B22F32F36BC5E342F972421B918B1BF6875B00E9C5EDBD7C0FF456` |
| `dasik-library-1.5.0+1.20.1-fabric.jar` | `271621` | `E915E5306D870B99B7332D3EA2F3430FE11480F90557792289B13ABE3DA4B281` |
| `dasik-library-1.5.0+1.20.1-neoforge.jar` | `275388` | `356DDD59C1CD17A3270E2585801BA3E4DC49175712DDFEF7BD6C3ED7C62F1D98` |
