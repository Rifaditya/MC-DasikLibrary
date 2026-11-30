# 🎫 [BL-DASIK-027] Replace Deleted BlockState.blocksMotion() in AerialFlockingStrategy for MC 26.3+ Compatibility (GitHub Issue #2)

- **Ticket ID**: `[BL-DASIK-027]`
- **Category**: `[BUGFIX]`
- **Priority**: `[CRITICAL]`
- **Target Version**: `MC 26.2 / 26.3+ Universal Binary (MC-DasikLibrary 1.13.3) & Parity Alignment on v26.1.2 / v1.21.11`
- **Scope**: `AerialFlockingStrategy.java` (`MC-DasikLibrary`, `Dasik Library v26.1.2`, `Dasik Library v1.21.11`), Pillar 5 bytecode contract test, `gradle.properties`, `CHANGELOG.md`, `History.md`
- **Status**: `✅ RESOLVED`
- **Grilling Status**: `✅ PASSED`
- **Target Repository / Root**: `MC-DasikLibrary` (`E:\Minecraft Project\MC-DasikLibrary`)
- **Reported By**: `@D3M0NQTR` via [GitHub Issue #2](https://github.com/Rifaditya/MC-DasikLibrary/issues/2)
- **Changelog Credit**: **Mandatory** in every anchor's `CHANGELOG.md` and `Doc/Develop/Changelogs/History.md` (`@D3M0NQTR`, GitHub Issue #2)
- **GitHub Reference**: [Issue #2](https://github.com/Rifaditya/MC-DasikLibrary/issues/2) | **Reporter**: `@D3M0NQTR`
- **Related Resolved Ticket**: [`BL-DASIK-023`](./BL-DASIK-023.md) *(resolved the `ConfirmLinkScreen.confirmLinkNow(Screen, String)` half of Issue #2 in commit `74b0852`)*
- **Date Added**: `2026-11-28`

---

## 🎯 1. Goal & Definition of Done (The 4-Pillar Objective Architecture)

1. **North Star Objective**: Replace both `BlockState.blocksMotion()` calls in `AerialFlockingStrategy.execute(...)` (lines 82 & 85) with the cross-era collision-shape check `!state.getCollisionShape(level, checkPos).isEmpty()` so flying mobs using `AerialFlockingStrategy` never throw `NoSuchMethodError` on MC `26.3+` while preserving identical floor/ceiling obstacle avoidance across all anchors.
2. **In-Game Experience (Before vs. After)**:
   - *Before*: `MC-DasikLibrary` compiles against `minecraft_version=26.2` and ships a universal `26.2`/`26.3` JAR whose `AerialFlockingStrategy.java:82,85` calls `BlockBehaviour$BlockStateBase.blocksMotion()`. Because Mojang deleted `blocksMotion()` in MC `26.3`, the first flying flock entity executing `AerialFlockingStrategy` on MC `26.3` crashes the server tick with `java.lang.NoSuchMethodError`.
   - *After*: `AerialFlockingStrategy` checks `!level.getBlockState(checkPos).getCollisionShape(level, checkPos).isEmpty()`, which resolves cleanly on MC `1.20.1` through `26.3+` with zero `NoSuchMethodError` and accurate physical collision avoidance.
3. **🚫 Anti-Goals (Off-Limits / Do Not Touch)**:
   - ❌ **Do NOT Change `AerialFlockingStrategy` Public API or `FlockingStrategy` Interface Signatures**: Keep binary compatibility 100% intact for all consumer mods.
   - ❌ **Do NOT Use Deprecated `BlockState.isSolid()`**: `isSolid()` is deprecated since 1.20 and treats non-colliding blocks (signs, banners) inconsistently; use `!state.getCollisionShape(level, checkPos).isEmpty()`.
   - ❌ **Do NOT Re-Open `ConfirmLinkScreen` / `ClientSupportScreenHelper`**: That half of GitHub Issue #2 is already resolved and bytecode-tested in [`BL-DASIK-023`](./BL-DASIK-023.md) (`74b0852`).
   - ❌ **Do NOT Refactor Boids Cohesion/Alignment/Separation Math or Teleport Logic**: Limit changes strictly to the floor/ceiling obstacle checks (lines 81–87) plus Pillar 5 bytecode verification.
4. **✅ Definition of Done (Binary Verification Checklist)**:
   - [x] `AerialFlockingStrategy.java` lines 82 & 85 in `MC-DasikLibrary` (and companion anchors `v26.1.2`, `v1.21.11` for parity) replace `.blocksMotion()` with `!level.getBlockState(checkPos).getCollisionShape(level, checkPos).isEmpty()`.
   - [x] Zero `.blocksMotion()` bytecode references remain in `AerialFlockingStrategy.class` (verified by a Pillar 5 ASM/constant-pool bytecode test asserting absence of `blocksMotion()Z` and presence of `getCollisionShape`).
   - [x] `./gradlew.bat test build publishToMavenLocal --no-daemon --console=plain` passes across updated anchors + 4-point distribution synced.
   - [x] Community reporter (`@D3M0NQTR`, GitHub Issue #2) is explicitly credited in every updated anchor's `CHANGELOG.md` and `Doc/Develop/Changelogs/History.md`, and Issue #2 receives the Phase 2 resolution reply upon release.

---

## ❓ 2. Problem Statement & Player Impact

1. **Community Report (`@D3M0NQTR`, GitHub Issue #2)**:
   - On `2026-11-20`, `@D3M0NQTR` ran a bytecode link audit of `dasik-library-1.13.0.jar` against Minecraft `26.3` client/server jars and flagged two removed methods:
     1. `ConfirmLinkScreen.confirmLinkNow(Screen, String)` in `ClientSupportScreenHelper.java` -> fixed in commit `74b0852` ([`BL-DASIK-023`](./BL-DASIK-023.md)).
     2. `BlockState.blocksMotion()` in `AerialFlockingStrategy.java` lines 82 & 85 -> **confirmed still present** on `2026-11-24` follow-up comment:
        ```java
        if (bat.level().getBlockState(pos.below()).blocksMotion()) { ... }
        if (bat.level().getBlockState(pos.above()).blocksMotion()) { ... }
        ```
2. **MC 26.3 Bytecode Verification (`minecraft-merged-deobf-26.3.jar`)**:
   - `javap -p net.minecraft.world.level.block.state.BlockBehaviour$BlockStateBase` confirms `blocksMotion()` no longer exists in MC `26.3`. Available non-deprecated spatial/collision methods are `getCollisionShape(BlockGetter, BlockPos)` and `isCollisionShapeFullBlock(BlockGetter, BlockPos)` (alongside `isSolid()`, `isAir()`, `isSolidRender()`).
   - Because `AerialFlockingStrategy.execute` has no `try/catch`, the first flying flock member running this strategy on MC `26.3` throws `java.lang.NoSuchMethodError` in the entity tick.

---

## 🔬 3. Architectural Blueprint & Target Classes

1. **Target Replacement in `net.dasik.social.api.group.strategy.AerialFlockingStrategy` (lines 81–87)**:
   ```java
   BlockPos pos = bat.blockPosition();
   BlockPos belowPos = pos.below();
   if (!bat.level().getBlockState(belowPos).getCollisionShape(bat.level(), belowPos).isEmpty()) {
       newVelocity = newVelocity.add(0.0, 0.1, 0.0);
   }
   BlockPos abovePos = pos.above();
   if (!bat.level().getBlockState(abovePos).getCollisionShape(bat.level(), abovePos).isEmpty()) {
       newVelocity = newVelocity.add(0.0, -0.1, 0.0);
   }
   ```
2. **Pillar 5 Bytecode Contract Guard**:
   - Add a JUnit test inspecting `AerialFlockingStrategy.class` constant pool / ASM method instructions to assert **zero** `blocksMotion` method references and **present** `getCollisionShape` invocation.

---

## ⚓ 4. Multi-Era Anchor Parity Specifications

| Anchor | Path / Artifact | Current State | Target Action |
| :--- | :--- | :--- | :--- |
| **Universal Lead (`MC 26.2` / `26.3+`)** | `MC-DasikLibrary` (`1.13.2` -> `1.13.3`) | Calls `.blocksMotion()` at lines 82 & 85 | **Primary fix**: switch to `!getCollisionShape(...).isEmpty()` + Pillar 5 bytecode guard |
| **MC `26.1.2` (Multi-Loader)** | `Dasik Library v26.1.2` | Calls `.blocksMotion()` in `common/` | Align to `!getCollisionShape(...).isEmpty()` for cross-anchor parity |
| **MC `1.21.11` (Multi-Loader)** | `Dasik Library v1.21.11` | Calls `.blocksMotion()` in `common/` | Align to `!getCollisionShape(...).isEmpty()` for cross-anchor parity |
| **MC `1.21.1` / `1.20.1`** | `Dasik Library v1.21.1`, `v1.20.1` | Audit during execution | Align if `AerialFlockingStrategy` exists and calls `blocksMotion()` |

*(Note: Workspace scan confirmed zero consumer mods on MC `26.3` call `.blocksMotion()` directly.)*

---

## 🛡️ 5. Edge Cases, Collisions & Failure Modes

| Dimension / Risk | Intended Impact | Forbidden Collateral Impact | Safeguard |
| :--- | :--- | :--- | :--- |
| **Non-Colliding Blocks (Air, Tall Grass, Torches, Cobwebs)** | Empty `VoxelShape` -> no false vertical nudge | Flying mobs bouncing off grass/flowers | `.getCollisionShape(level, pos).isEmpty()` returns `true` for non-colliding blocks |
| **Solid / Partial Colliders (Stone, Slabs, Fences)** | Non-empty `VoxelShape` -> `+/- 0.1` vertical avoidance | Flying mobs clipping into ceiling/floor | `!getCollisionShape(...).isEmpty()` catches both full and partial collision boxes |
| **Dedicated Server Sidedness** | Executes on server entity tick cleanly | Client class references | Uses only `BlockPos`, `BlockState`, `Level` (`VoxelShape`) |
| **Universal `26.2`-Compiled JAR on `26.3` JVM** | Zero `NoSuchMethodError` on `26.2` and `26.3+` | Calling `26.2`-only methods deleted in `26.3` | `getCollisionShape(BlockGetter, BlockPos)` verified present in `26.2` and `26.3` bytecode; enforced by Pillar 5 bytecode test |

---

## 🚀 6. Implementation Steps (Code-Level Plan)

1. **SemVer Pre-Bump**: Bump `mod_version` by 1 patch (`1.13.2` -> `1.13.3` in `MC-DasikLibrary/gradle.properties`, plus aligned bumps on `v26.1.2` / `v1.21.11` as scoped).
2. **Replace `blocksMotion()` in `AerialFlockingStrategy.java`**: Apply `!bat.level().getBlockState(pos).getCollisionShape(bat.level(), pos).isEmpty()` at lines 82 & 85 across `MC-DasikLibrary`, `v26.1.2`, and `v1.21.11`.
3. **Add Pillar 5 Bytecode Guard Test**: Assert zero `blocksMotion` references and verified `getCollisionShape` call in `AerialFlockingStrategy.class`.
4. **Build, Publish Local & 4-Point Distribute**: Run `./gradlew.bat test build publishToMavenLocal --no-daemon --console=plain` and sync archives + Modrinth profiles.
5. **Changelog Credit & GitHub Issue Closure**: Credit `@D3M0NQTR` (GitHub Issue #2) in every updated anchor's `CHANGELOG.md` and `Doc/Develop/Changelogs/History.md`, and post the Phase 2 resolution reply on GitHub Issue #2.

---

## 🏁 7. 5-Pillar Verification Checklist

- [x] **Pillar 1 (Chaos Property Fuzzing)**: `AerialFlockingStrategy` handles extreme/arbitrary block positions and speeds without NaN or uncaught exceptions.
- [x] **Pillar 2 (Concurrency Load)**: Concurrent flocking strategy executions pass cleanly without races.
- [x] **Pillar 3 (Public API & Binary Compatibility)**: Zero breaking changes to `AerialFlockingStrategy` / `FlockingStrategy` signatures.
- [x] **Pillar 4 (Behavioral State Simulation)**: Empty vs. non-empty collision shapes trigger expected vertical avoidance (`+0.1` / `-0.1`).
- [x] **Pillar 5 (Bytecode Descriptor & License Hygiene)**: ASM/constant-pool test confirms zero `blocksMotion` calls in `AerialFlockingStrategy.class`, single-line GPLv3 headers intact, and `./gradlew.bat test build publishToMavenLocal --no-daemon --console=plain` exits `0`.
- [x] **Community Credit**: `@D3M0NQTR` credited in every updated anchor's `CHANGELOG.md` and `Doc/Develop/Changelogs/History.md`.

---

## 🛡️ 8. Autonomous Goal Dependability & Self-Healing Contract

- **Pre-Flight Disk Truth**: Verified against `MC-DasikLibrary/gradle.properties` (`mod_version=1.13.2`, `minecraft_version=26.2`), `AerialFlockingStrategy.java:82,85`, and `minecraft-merged-deobf-26.3.jar` (`BlockBehaviour$BlockStateBase`).
- **Windows Process Hygiene**: Run Gradle strictly with `--no-daemon --console=plain` and PowerShell `;`.

---

## 🏷️ 9. GitHub Triage, Pre-Drafted Replies & Anti-Regression Invariant

### Phase 1 Pickup Reply Draft (Ready to Post)
> *"Hi @D3M0NQTR! 👋 Thanks for following up and catching the remaining `BlockState.blocksMotion()` calls in `AerialFlockingStrategy` after `74b0852` fixed `ConfirmLinkScreen`.*
>
> *I've logged this remaining half of Issue #2 into my backlog as **`[BL-DASIK-027]`** (`[CRITICAL]`). I'll replace `blocksMotion()` with `getCollisionShape(...).isEmpty()` and add a bytecode regression check so `DasikLibrary` stays clean across both 26.2 and 26.3+. I'll post another update here as soon as the new patch is compiled and published!"*

### Phase 2 Resolution Reply Draft (Ready to Post on Release)
> *"Hi @D3M0NQTR! 👋 Here is an update on the remaining half of Issue #2:*
>
> *### 🔍 Why This Happened (Root Cause)*
> *Because `MC-DasikLibrary` compiles against `minecraft_version=26.2` while serving both 26.2 and 26.3, `AerialFlockingStrategy.execute` (lines 82 and 85) still emitted `BlockBehaviour$BlockStateBase.blocksMotion()`, which Mojang removed in MC `26.3`.*
>
> *### 🛠️ The Fix Implemented*
> *Replaced both `.blocksMotion()` checks in `AerialFlockingStrategy` with `!bat.level().getBlockState(checkPos).getCollisionShape(bat.level(), checkPos).isEmpty()` (verified present in both 26.2 and 26.3 bytecode) and added a Pillar 5 bytecode contract test banning `blocksMotion` references.*
>
> *### 📦 Release & Testing*
> *The fix is included in **`1.13.3`**, and you've been credited in `CHANGELOG.md` and `History.md`! It is queued/published on [Modrinth](https://modrinth.com/mod/dasik-library) and [CurseForge](https://www.curseforge.com/minecraft/mc-mods/dasik-library). Thanks again for running the bytecode check and helping keep 26.3 compatibility rock-solid! 🚀"*

### Anti-Regression & Studio Learning Invariant
- **Root Cause Category**: `Vanilla Method Removal on Universal Cross-Drop Library JARs`
- **Studio Policy Enforced**: [Testing & Runtime Verification Policy](file:///E:/Minecraft%20Project/.agents/rules/Testing%20&%20Runtime%20Verification%20Policy.md) & [Minecraft Modern Sovereign Anchors Policy](file:///E:/Minecraft%20Project/.agents/rules/Minecraft%20Modern%20Sovereign%20Anchors%20Policy.md)
- **Related Ticket**: [`BL-DASIK-023`](./BL-DASIK-023.md)
