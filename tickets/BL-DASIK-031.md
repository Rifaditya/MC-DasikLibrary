# 🎫 [BL-DASIK-031] Port & Verify Anchor 7: Dasik Library for MC 26.4.1 (Remove SharedSuggestionProvider)

- **Ticket ID**: `[BL-DASIK-031]`
- **Category**: `[TECH_DEBT]`
- **Priority**: `[HIGH]`
- **Target Version**: `Anchor 7 (26.4.1)` *(with `26.3` pinned `>=26.3- <26.4-`)*
- **Scope**: `Anchor 7 (MC 26.4.1 Modern Sovereign Lead)`
- **Status**: `✅ RESOLVED` *(Closed `2026-12-22`: `multiloader/v26.4.1` built & verified — 151/151 JUnit tests passing, Fabric `284,293 B` + NeoForge `284,466 B` JARs archived & published to `mavenLocal`)*
- **Target Repository / Root**: `MC-DasikLibrary`
- **26.4.1 Audit Status**: `RED (Breaking)`
- **Prerequisite**: [BL-WS-062](file:///E:/Minecraft%20Project/tickets/BL-WS-062.md) (7-Anchor `26.4.1` Governance)

---

## 🎯 1. Goal & Definition of Done (The 4-Pillar Objective Architecture)

1. **North Star Objective**: Establish Anchor 7 (`26.4.1`) for **Dasik Library** with pinned dependency bounds (`">=26.4- <26.5-"`), verified Java 25 / Loom `1.20.2` / Fabric API `0.170.0+26.4.1` compilation, and clean 5-Pillar + `code_auditor.py` verification.
2. **In-Game Experience (Before vs. After)**:
   - *Before*: No dedicated `26.4.1` anchor build exists (or legacy `26.x` rolling build fails/collides on `26.4.1` API shifts).
   - *After*: Players on Minecraft `26.4.1` receive a dedicated, verified `+26.4.1.jar` build with zero Mixin/classloader crashes and clean separation from `26.3`.
3. **🚫 Anti-Goals (Off-Limits / Do Not Touch)**:
   - ❌ Do not modify or break existing pinned anchors (`1.20.1`, `1.21.1`, `1.21.11`, `26.1.2`, `26.2`, `26.3`).
   - ❌ Do not publish untagged or multi-version composite JARs violating the `1 Jar 1 Version` law.
   - ❌ Do not leave predecessor `+26.3` or `+26.x` headers in the `26.4.1` subproject's `CHANGELOG.md` or `RELEASE_QUEUE.md`.
   - ❌ Do not bypass `code_auditor.py` or `api_leak_detector.py`.
4. **✅ Definition of Done (Binary Verification Checklist)**:
   - [x] `26.4.1` build target configured with `minecraft_version=26.4.1`, `fabric_loader_version=0.20.1`, `fabric_version=0.170.0+26.4.1`, `neoforge_version=26.4.1.5-beta`, `loom_version=1.17-SNAPSHOT` (Gradle `9.4.1`).
   - [x] `fabric.mod.json` pins `26.4.1` (`">=26.4- <26.5-"`) and `neoforge.mods.toml` pins `[26.4,26.5)`.
   - [x] All `26.4.1` breaking API shifts resolved against `26.4.1 decompile/` (`SharedSuggestionProvider` -> `SuggestionContext`/`SuggestionProviders.serverOnly`, `CommandPermissionLevels`, `StringArgument`, `BooleanArgument`/`IntegerArgument`, `Commands.performPrefixedCommand`).
   - [x] `./gradlew test build publishToMavenLocal --no-daemon --console=plain` passed (`151/151` tests, exit `0`); `api_leak_detector.py` clean (`0` leaks); `code_auditor.py` clean on all new `26.4.1` code (only pre-existing `LivingEntityRendererMixin` `"client"`-only mixin false-positive in `common`).
   - [x] Output JARs (`dasik-library-1.14.0+26.4.1-fabric.jar` `284,293 B`, `dasik-library-1.14.0+26.4.1-neoforge.jar` `284,466 B`) archived under `Archive Jar of all versions/MC 26.4.1/`, `minecraft-mod-release-hub/archives/Dasik Library/`, and `D:\Minecraft Mod Archive Jars\Dasik Library\`; queues & master boards synced.

---

## ❓ 2. Problem Statement & Empirical `26.4.1` Audit Findings

Official Minecraft `26.4.1` (`world_version: 5141`, `protocol_version: 779`) replaced `26.x` rolling as Studio **Anchor 7** (`>=26.4- <26.5-`). Empirical bytecode/AST diffing of `MC-DasikLibrary` against `26.4.1 decompile/` produced status **`RED (Breaking)`**:

- `src/main/java/net/dasik/social/api/command/UniversalCommandRegistry.java` & `multiloader/v26.3/common/.../UniversalCommandRegistry.java`: `net.minecraft.commands.SharedSuggestionProvider` removed in 26.4.1 (`CommandSourceStack` now implements `ExecutionCommandSource, PermissionSetSupplier`; `SuggestionProviders` moved to `net.minecraft.commands.suggestions.SuggestionProviders`).

---

## 🔬 3. Architectural Blueprint & Target Directories

- **Target Root**: `MC-DasikLibrary/` (Universal / Multi-Era Library or Mod)
- **Lead Codebase Audited**: `MC-DasikLibrary`
- **Toolchain Pins (`26.4.1`)**:
  - `minecraft_version=26.4.1`
  - `fabric_loader_version=0.20.1`
  - `fabric_version=0.170.0+26.4.1`
  - Fabric Loom `1.20.2`, Java `25`, `DSRL v1.0` license
  - `fabric.mod.json`: `"minecraft": ">=26.4- <26.5-"` (or universal `>=26.1.2-` if source-compatible)
- **Reference Diff**: [MC_26_4_1_API_CHANGES.md](file:///E:/Minecraft%20Project/.agents/memory/MC_26_4_1_API_CHANGES.md)

---

## ⚓ 4. Multi-Era Anchor Parity Specifications

1. **Anchor 1 (`1.20.1`)**: Legacy LTS (Java 17, primitive NBT).
2. **Anchor 2 (`1.21.1`)**: Transitional Early (Java 21, `DataComponents`).
3. **Anchor 3 (`1.21.11`)**: Transitional Late / Winter Drop (Java 21, `fabric-loom-remap`).
4. **Anchor 4 (`26.1.2`)**: Modern Initial Sovereign (Java 25, Loom `1.15+`).
5. **Anchor 5 (`26.2`)**: Modern Intermediate Sovereign (Java 25, `SectionTaskDynamicQueue`, `gui.hud.isHidden()`).
6. **Anchor 6 (`26.3`)**: Modern Standard Sovereign (Java 25, pinned `">=26.3- <26.4-"`).
7. **Anchor 7 (`26.4.1`)**: **Modern Sovereign Lead** (Java 25, Loom `1.20.2`, Fabric API `0.170.0+26.4.1`, pinned `">=26.4- <26.5-"`).

---

## 🛡️ 5. Edge Cases, Collisions & Failure Modes

- **CurseForge/Modrinth Tag Collision**: Ensure `v26.3` is pinned `<26.4-` before publishing `+26.4.1`.
- **Knot Runtime Safety**: Never use `Class.forName` on vanilla classes; verify Mixin descriptors against `26.4.1 decompile/`.
- **Saturation & Config Freedom**: Preserve uncapped player configs and saturated arithmetic.

---

## 🚀 6. Implementation Steps (Code-Level Plan)

1. **Prerequisites**: Verify `MC_26_4_1_API_CHANGES.md` and `DasikLibrary` (`BL-DASIK-031`) if applicable.
2. **Scaffold / Migrate**: Update `gradle.properties` / `fabric.mod.json` (or multi-anchor subproject) to target MC `26.4.1`, Loom `1.20.2`, Fabric Loader `0.20.1`, Fabric API `0.170.0+26.4.1`.
3. **Pin Metadata**: Update `gradle.properties`, `fabric.mod.json` (`>=26.4- <26.5-`), and root `settings.gradle` (plus pin `v26.3` `<26.4-`).
4. **Adapt Code & Mixins**: Apply the exact `26.4.1` API/Mixin fixes listed in Section 2 against `26.4.1 decompile/`.
5. **Verify & Archive**: Run `./gradlew test build --no-daemon --console=plain`, `code_auditor.py`, and archive JAR to `Archive Jar of all versions/MC 26.4.1/`.
6. **Sync Queues & Boards**: Update `RELEASE_QUEUE.md`, `MASTER_RELEASE_QUEUE.md`, run `sync_anchor_board.py` & `sync_backlog_board.py`.

---

## 🏁 7. 5-Pillar Verification Checklist

- [ ] **Pillar 1 (Chaos Fuzzing)**: Chaos property fuzzing passes 10k-50k iterations for config/math bounds.
- [ ] **Pillar 2 (Concurrency Load)**: Concurrency stress tests pass 50 virtual threads with zero race conditions.
- [ ] **Pillar 3 (Brigadier AST)**: Brigadier command tree AST validates headlessly (zero `SharedSuggestionProvider` references).
- [ ] **Pillar 4 (GameTest / State Simulation)**: Headless in-engine GameTest / 3-tier behavioral verification passes.
- [ ] **Pillar 5 (Sidedness & License Hygiene)**: Sidedness contract asserts 0 client imports in common/server code; `DSRL v1.0` license/manifest verified.
- [ ] **Clean Build**: `./gradlew test build --no-daemon --console=plain` exits `0`.

---

## 🛡️ 8. Autonomous Goal Dependability & Self-Healing Contract

- Cite `26.4.1 decompile/` classes verified before editing Mixins.
- Use `--no-daemon --console=plain` for all Gradle runs on Windows.
- On compile/Mixin failure, allow 1 targeted self-healing retry against `26.4.1 decompile/` before escalating.
