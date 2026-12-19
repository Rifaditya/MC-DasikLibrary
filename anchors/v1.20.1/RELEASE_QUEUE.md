# 📋 Dasik Library v1.20.1 Release Queue

This file tracks release builds for the Minecraft 1.20.1 anchor.

> **Live Storefront Audit (2026-12-19, `BL-DASIK-030`)**:
> - Modrinth (`JVMIalSJ`) latest live: `1.4.5+1.20.1` (`EzaCydE8`, fabric, `250975B` — ABI verified `1/1`).
> - **Modrinth cleanup complete (`2026-12-19`)**: `1.4.1+1.20.1` Fabric (`5ar663s1`) is now **`unlisted`** (`1.4.1+1.20.1-neoforge` `nKO97YkW` remains `listed`). Duplicate `1.3.0+1.20.1` entries `v6HtJGOz` & `kxBJ15WE` are now **`unlisted`** (kept `1wtubpPk`, `dl=14`).
> - **CurseForge cleanup complete (`2026-12-19`)**: **Fabric** `1.4.1+1.20.1` (ID `9402686`, `2026-11-02`) is now **`Archived`** in CurseForge project `1453456`. `1.4.5+1.20.1 [Fabric]` and NeoForge files remain `Approved`.
> - **Empty 261B archive stubs (never upload)**: `dasik-library-1.4.3+1.20.1.jar`, `dasik-library-1.4.5+1.20.1.jar`.

## 🚀 Release Queue

- [ ] **1.5.0+1.20.1** - Universal Command Framework v2 (BL-DASIK-029) *(ABI verified `1/1`, prioritized safe baseline after `1.4.6`–`1.4.8`)*
- [ ] **1.4.8+1.20.1** - Once-Ever First-World Greeting & Persistent Milestone Deduplication (BL-DASIK-028) *(ABI verified `1/1`)*
- [ ] **1.4.7+1.20.1** - Unified Creator Support Prompt & Client Config Engine (BL-DASIK-022) *(ABI verified `1/1`)*
- [ ] **1.4.6+1.20.1** - ConfirmLinkScreen URI Validation & Safe Screen Narrowing (BL-DASIK-023) *(ABI verified `1/1`)*
- [x] **1.4.5+1.20.1** - DynamicGameRuleManager Duplicate Method ClassFormatError & Idempotent Bridge Injection (BL-DASIK-025) *(Live on Modrinth `EzaCydE8` & CurseForge; safe minimum runtime floor; note root `.jar` 261B stub is local-only)*
- [!] **1.4.4+1.20.1** - *(QUARANTINED, local archive only: ClassFormatError duplicate Fabric bridge methods — superseded by 1.4.5+1.20.1)* PlayerVisionTracker ClipContext Null Entity NPE Safety (BL-DASIK-024)
- [!] **1.4.3+1.20.1** - *(QUARANTINED, local archive only: PlayerVisionTracker ClipContext null entity NPE; non-fabric `.jar` is 261B empty stub — superseded by 1.4.5+1.20.1)* Fabric API DynamicGameRuleManager ABI Backward Compatibility (Bridge Methods)
- [!] **1.4.2+1.20.1** - *(QUARANTINED, local archive only: missing Fabric `CustomGameRuleCategory` bridge, `NoSuchMethodError` — superseded by 1.4.5+1.20.1)* Transitive Vanilla-Client Server Compatibility: Forge 1.20.1 DisplayTest & DasikSupportHelper Fallback Text (BL-DASIK-021)
- [!] **1.4.1+1.20.1** - *(QUARANTINED: Modrinth `5ar663s1` unlisted & CurseForge `9402686` archived `2026-12-19` — Fabric JAR missing `CustomGameRuleCategory` bridge, `NoSuchMethodError` reported by `@fluo4473` in `DG-natural-reproduction#2`; superseded by `1.4.5+1.20.1`)* Native Multi-Loader (Fabric + NeoForge) Architecture (MC 1.20.1)
- [x] **1.4.0+1.20.1** - Public Headless Testing & VirtualPlayerBot API (MC 1.20.1)
- [x] **1.3.0+1.20.1** - Zero-Boilerplate Universal YACL Config Screen Generator (MC 1.20.1) *(Kept `1wtubpPk`; duplicate Modrinth entries `v6HtJGOz`, `kxBJ15WE` unlisted `2026-12-19`)*
- [x] **1.2.0+1.20.1** - Universal Brigadier Command Framework Parity Update (MC 1.20.1)
- [x] **1.1.0+1.20.1** - Multi-Era API Parity Update (MC 1.20.1)
- [x] **`1.0.0+1.20.1`** - **Initial 1.20.1 Ground-Zero Port:** Complete 1:1 parity suite featuring DynamicGameRuleManager with fluent builders and translation injection, EntityGenetics with LivingEntity duck interface NBT persistence, SizeStatsBuilder with visual client scaling and linked attributes, Boids/Swarm flocking AI (FlockState, FollowLeaderGoal), zero-alloc PlayerVisionTracker, and DasikSupportHelper (Ko-fi, Discord footers).
