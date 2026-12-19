# 🎫 [BL-DASIK-030] Add Pillar 5 Fabric `DynamicGameRuleManager` Bridge ABI Guard & Flag Bad `1.4.1`/`1.4.2`/`1.4.4` Releases

- **Ticket ID**: `[BL-DASIK-030]`
- **Category**: `[TECH_DEBT]`
- **Priority**: `[HIGH]`
- **Status**: `✅ RESOLVED` *(Closed `2026-12-19`: 100% complete — Modrinth cleanup, all 3 broken CurseForge `1.4.1` Fabric files `9402686`, `9413703`, & `9406780` archived and visually verified, and all local guard/test/queue work verified)*
- **Target Component(s)**: `MC-DasikLibrary` Pillar 5 test suite, `anchors/v1.20.1`, `anchors/v1.21.1`, Modrinth/CurseForge version hygiene checklist
- **Date Added**: `2026-12-19`
- **Repository**: [Rifaditya/MC-DasikLibrary](https://github.com/Rifaditya/MC-DasikLibrary)
- **Triggering Community Report**: [Rifaditya/DG-natural-reproduction#2](https://github.com/Rifaditya/DG-natural-reproduction/issues/2) (reported by `@fluo4473`, `2026-11-05`)
- **Changelog Credit**: **Mandatory** if shipping code/docs referencing this regression (`@fluo4473`, `DG-natural-reproduction#2`)
- **Related Tickets**: [`BL-DASIK-025`](./BL-DASIK-025.md), [`BL-NR-021`](file:///e:/Minecraft%20Project/Delayed%20Gratification%20Collection/Natural%20Reproduction/tickets/BL-NR-021.md)

---

### 🎯 1. Goal & Definition of Done (4-Pillar Architecture)
1. **North Star Objective**: Guarantee that `MC-DasikLibrary` legacy Fabric JARs (`1.20.1`, `1.21.1`) never again drop or duplicate the `net.fabricmc.fabric.api.gamerule.v1.CustomGameRuleCategory` bridge methods on `DynamicGameRuleManager`, and record the exact bad archived versions so the Director can yank/archive-warn them on Modrinth and CurseForge.
2. **System Behavior (Before vs. After)**:
   - *Before*: `dasik-library` `1.4.1` and `1.4.2` (`1.20.1` and `1.21.1`) shipped without the `fabric.api.gamerule.v1.CustomGameRuleCategory` return/parameter bridge methods (causing `NoSuchMethodError` in `@fluo4473`'s `DG-natural-reproduction#2`), and `1.4.4+1.20.1-fabric` shipped **two duplicate** `registerCategory` bridge methods (`ClassFormatError`, fixed in `BL-DASIK-025`). Meanwhile, `anchors/v1.20.1/` and `anchors/v1.21.1/` only hold metadata/changelogs (`_Quarantine_Legacy` holds the legacy source projects).
   - *After*: A bytecode contract test checks that every built `1.20.1`/`1.21.1` Fabric JAR contains **exactly 1** `net.dasik.social.api.gamerule.CustomGameRuleCategory` overload AND **exactly 1** `net.fabricmc.fabric.api.gamerule.v1.CustomGameRuleCategory` overload for `registerCategory`, `booleanRule`, and `integerRule`; bad releases (`1.4.1`, `1.4.2`, `1.4.4` on `1.20.1`; `1.4.1`, `1.4.2`, stub `1.4.3` on `1.21.1`) are flagged for yanking/deprecation on storefronts.
3. **🚫 Anti-Goals (3+ Strict Boundaries / Do Not Touch)**:
   - ❌ **Do NOT modify `1.21.11` or `26.x` `DynamicGameRuleManager`** — those versions use vanilla `GameRuleCategory` (`class_5198` / unobfuscated) and were unaffected.
   - ❌ **Do NOT delete historical archive JARs locally** from `minecraft-mod-release-hub/archives/` (keep for forensic reproducibility).
   - ❌ **Do NOT remove the Fabric bridge overload** from `1.20.1`/`1.21.1` `FabricBridgeInjector.java` (older consumer mods like `Natural Reproduction <=1.4.48` depend on it).
4. **✅ Definition of Done (Binary Verification Checklist)**:
   - [x] Modrinth cleanup completed (`2026-12-19`, verified via authenticated `GET /v2/version/{id}`): `5ar663s1` (`1.4.1+1.20.1` Fabric) & `8sGVj3mO` (`1.4.1+1.21.1` Fabric) set to `unlisted`; duplicate byte-identical entries unlisted (`v6HtJGOz`, `kxBJ15WE`, `ZKjHpCXZ`, `Ns7znWsI`, `ZZOBCz4C`), keeping highest-download versions (`1wtubpPk`, `lUGA9Gi1`, `ne45JF5Q`). CurseForge `1453456` `1.4.1+1.20.1` Fabric (ID `9402686`, `2026-11-02`, 185 dl) and both `1.4.1+1.21.1` Fabric uploads (ID `9413703`, `2026-11-03`, 341 dl; ID `9406780`, `2026-11-02`, 40 dl) **archived and visually verified** (`1.4.5+1.20.1 [Fabric]`, `1.4.3+1.21.1 [Fabric]`, and all NeoForge files remain `Approved`). *(`1.4.2`, `1.4.4`, and the three 261B empty stubs `1.4.3+1.20.1.jar`, `1.4.3+1.21.1.jar`, `1.4.5+1.20.1.jar` are local archive only — not live on Modrinth/CurseForge.)*
   - [x] Add automated ASM/`javap` bridge-count verification (`== 1` Dasik overload AND `== 1` Fabric overload for `registerCategory`, `booleanRule`, `integerRule`, plus zero duplicate signatures, `ACC_PUBLIC | ACC_STATIC`, delegation target checks, and atomic JAR swap) into `FabricBridgeInjector.java` / `inject_fabric_bridge.py` (`--verify`) and Pillar 5 `DasikLibrarySidednessContractTest.testDynamicGameRuleManagerAbiContract()`.
   - [x] Confirm & update `anchors/v1.20.1/RELEASE_QUEUE.md` and `anchors/v1.21.1/RELEASE_QUEUE.md` with verified live storefront state, quarantine flags, 261B stub warnings, and `1.5.0` ABI-verified baseline notes.

---

### ❓ 2. Problem Statement & Verified Bytecode Evidence
In [Rifaditya/DG-natural-reproduction#2](https://github.com/Rifaditya/DG-natural-reproduction/issues/2), `@fluo4473` crashed twice on `dasik-library-1.4.1+1.20.1` with:
```
java.lang.NoSuchMethodError: 'net.fabricmc.fabric.api.gamerule.v1.CustomGameRuleCategory net.dasik.social.api.gamerule.DynamicGameRuleManager.registerCategory(net.minecraft.class_2960, net.minecraft.class_2561)'
```
Direct `javap -p` audit of `E:\Minecraft Project\minecraft-mod-release-hub\archives\Dasik Library`:
- **Broken `1.20.1` JARs**:
  - `dasik-library-1.4.1+1.20.1-fabric.jar` -> missing Fabric bridge (`NoSuchMethodError`).
  - `dasik-library-1.4.2+1.20.1-fabric.jar` & `1.4.2+1.20.1.jar` -> missing Fabric bridge (`NoSuchMethodError`).
  - `dasik-library-1.4.4+1.20.1-fabric.jar` -> **duplicate** Fabric bridge (`ClassFormatError`, resolved in `BL-DASIK-025` -> `1.4.5+1.20.1`).
- **Good `1.20.1` JARs**: `1.4.0+1.20.1.jar` (Fabric only), `1.4.3+1.20.1-fabric.jar`, `1.4.5+1.20.1-fabric.jar` (`250,975B`, exact Modrinth `EzaCydE8` match), `1.4.6`–`1.4.8+1.20.1-fabric.jar`, `1.5.0+1.20.1-fabric.jar` (1x Dasik + 1x Fabric). *(Note: `dasik-library-1.4.5+1.20.1.jar` is ALSO a 261B empty stub with only `META-INF/MANIFEST.MF` — local archive only.)*
- **Broken `1.21.1` JARs**:
  - `dasik-library-1.4.1+1.21.1-fabric.jar` & `.jar` -> missing Fabric bridge (`NoSuchMethodError`). **Still live on Modrinth (`8sGVj3mO`) & CurseForge (`2026-11-03`).**
  - `dasik-library-1.4.2+1.21.1-fabric.jar` & `.jar` -> missing Fabric bridge (`NoSuchMethodError`, local archive only).
  - `dasik-library-1.4.3+1.21.1.jar` (legacy non-fabric stub, 261B) -> **0** classes (local archive only).
- **Good `1.21.1` JARs**: `1.4.0+1.21.1.jar`, `1.4.3+1.21.1-fabric.jar` (`253,835B`, exact Modrinth `IxTlDwaL` match; `PlayerVisionTracker` uses null-safe `CollisionContext.empty()`), `1.4.4+1.21.1-fabric.jar`, `1.4.5+1.21.1-fabric.jar`, `1.4.6+1.21.1-fabric.jar`, `1.5.0+1.21.1-fabric.jar` (1x Dasik + 1x Fabric).
- **`1.21.11` & `26.x` JARs**: unaffected (uses vanilla `net.minecraft.class_5198` / unobfuscated `GameRuleCategory`).
- **Additional Live Findings (2026-12-19)**:
  - Duplicate listed Modrinth versions: `1.3.0+1.20.1` (`1wtubpPk`, `kxBJ15WE`, `v6HtJGOz`), `1.3.0+1.21.1` (`lUGA9Gi1`, `Ns7znWsI`, `ZKjHpCXZ`), `1.4.0+1.21.11` (`ne45JF5Q`, `ZZOBCz4C`).
  - Cross-checked all 394 archived `1.20.1`/`1.21.1` consumer JARs across 15 mods referencing `DynamicGameRuleManager`: 100% of remapped Fabric consumer call signatures resolve cleanly against `1.4.5+1.20.1-fabric.jar` / `1.5.0+1.20.1-fabric.jar` and `1.4.3+1.21.1-fabric.jar` / `1.5.0+1.21.1-fabric.jar`.
  - No local Modrinth launcher profiles contain broken `1.4.1`/`1.4.2`/`1.4.4` JARs (all `1.20.1`/`1.21.1` profiles already run `1.5.0`).
  - CurseForge read API (`api.curseforge.com/v1`) returned `403` with the upload token; CurseForge live status was cross-referenced from `minecraft-mod-release-hub` `publish_history` (exact 1:1 timestamp match with Modrinth).

---

### 🔬 3. Architectural Blueprint & Target Files
1. `E:\Minecraft Project\.agents\scripts\FabricBridgeInjector.java` (referenced in `BL-DASIK-025.md`): verify post-injection descriptor counts explicitly (fail build if count != 1 for any bridged signature).
2. `MC-DasikLibrary/anchors/v1.20.1/RELEASE_QUEUE.md` & `anchors/v1.21.1/RELEASE_QUEUE.md`: flag bad versions and ensure `1.4.5+`/`1.5.0+` are clearly documented as the required safe versions.
3. Optional: Modrinth/CurseForge version cleanup (ask Director before mutating live platform versions!).

---

### 🛡️ 4. Edge Cases & Failure Modes
- **Multi-loader `1.4.3+1.21.1.jar` empty stub**: Ensure no consumer resolves the non-`-fabric` stub on Fabric; confirm only `-fabric.jar` is uploaded to Modrinth/CurseForge for Fabric.
- **`_Quarantine_Legacy` location**: Legacy `Dasik Library v1.20.1` / `v1.21.1` source trees live under `_Quarantine_Legacy/`; confirm canonical rebuild location with Director before rebuilding any `1.20.1`/`1.21.1` JAR.

---

### 🚀 5. Implementation Steps & 🏁 6. Verification Checklist
1. Audit Modrinth/CurseForge live version lists for `dasik-library` (`1.20.1`, `1.21.1`) -> confirm with Director before yanking/deprecating `1.4.1`, `1.4.2`, `1.4.4`.
2. Add post-injection assertion (exact count == 1 per bridged signature) to `FabricBridgeInjector` or a Python/JUnit verification script.
3. Verify `dasik-library-1.5.0+1.20.1-fabric.jar` and `1.5.0+1.21.1-fabric.jar` pass the check -> `javap -cp <jar> -p net.dasik.social.api.gamerule.DynamicGameRuleManager`.
4. Credit `@fluo4473` (`DG-natural-reproduction#2`) in any release/doc notes referencing this guard.
