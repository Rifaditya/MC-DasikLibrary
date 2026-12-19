# 📋 Dasik Library v1.21.1 Release Queue

This file tracks release builds for the Minecraft 1.21.1 anchor.

> **Live Storefront Audit (2026-12-19, `BL-DASIK-030`)**:
> - Modrinth (`JVMIalSJ`) latest live: `1.4.3+1.21.1` (`IxTlDwaL`, fabric, `253835B` — ABI verified `1/1`; `PlayerVisionTracker` uses null-safe `CollisionContext.empty()` on 1.21.1).
> - **Modrinth cleanup complete (`2026-12-19`)**: `1.4.1+1.21.1` Fabric (`8sGVj3mO`) is now **`unlisted`** (`1.4.1+1.21.1-neoforge` `cyXaCCWx` remains `listed`). Duplicate `1.3.0+1.21.1` entries `ZKjHpCXZ` & `Ns7znWsI` are now **`unlisted`** (kept `lUGA9Gi1`, `dl=15`).
> - **CurseForge cleanup complete (`2026-12-19`)**: Both **Fabric** `1.4.1+1.21.1` uploads (ID `9413703`, `2026-11-03`, 341 dl; ID `9406780`, `2026-11-02`, 40 dl) are now **`Archived`** (visually verified) in CurseForge project `1453456`. `1.4.3+1.21.1 [Fabric]` and all NeoForge files remain `Approved`.
> - **Empty 261B archive stub (never upload)**: `dasik-library-1.4.3+1.21.1.jar`.

## 🚀 Release Queue

- [ ] **1.5.0+1.21.1** - Universal Command Framework v2 (BL-DASIK-029) *(ABI verified `1/1`, prioritized safe baseline after `1.4.4`–`1.4.6`)*
- [ ] **1.4.6+1.21.1** - Once-Ever First-World Greeting & Persistent Milestone Deduplication (BL-DASIK-028) *(ABI verified `1/1`)*
- [ ] **1.4.5+1.21.1** - Unified Creator Support Prompt & Client Config Engine (BL-DASIK-022) *(ABI verified `1/1`)*
- [ ] **1.4.4+1.21.1** - ConfirmLinkScreen URI Migration for MC 26.3+ (BL-DASIK-023) *(ABI verified `1/1`)*
- [x] **1.4.3+1.21.1** - Fabric API DynamicGameRuleManager ABI Backward Compatibility (Bridge Methods) *(Live on Modrinth `IxTlDwaL` & CurseForge; safe minimum runtime floor; note root `.jar` 261B stub is local-only)*
- [!] **1.4.2+1.21.1** - *(QUARANTINED, local archive only: missing Fabric `CustomGameRuleCategory` bridge, `NoSuchMethodError` — superseded by 1.4.3+1.21.1)* Transitive Vanilla-Client Server Compatibility: DasikSupportHelper Fallback Text (BL-DASIK-021)
- [!] **1.4.1+1.21.1** - *(QUARANTINED: Modrinth `8sGVj3mO` unlisted & CurseForge `9413703` + `9406780` archived `2026-12-19` — Fabric JAR missing `CustomGameRuleCategory` bridge, `NoSuchMethodError`; superseded by `1.4.3+1.21.1`)* Native Multi-Loader (Fabric + NeoForge) Architecture (MC 1.21.1)
- [x] **1.4.0+1.21.1** - Public Headless Testing & VirtualPlayerBot API (MC 1.21.1)
- [x] **1.3.0+1.21.1** - Zero-Boilerplate Universal YACL Config Screen Generator (MC 1.21.1) *(Kept `lUGA9Gi1`; duplicate Modrinth entries `ZKjHpCXZ`, `Ns7znWsI` unlisted `2026-12-19`)*
- [x] **1.2.0+1.21.1** - Universal Brigadier Command Framework Parity Update (MC 1.21.1)
- [x] **1.1.0+1.21.1** - Multi-Era API Parity Update (MC 1.21.1)
- [x] **`1.0.0+1.21.1`** - **Initial 1.21.1 Ground-Zero Port:** Complete 1:1 parity suite featuring DynamicGameRuleManager with fluent builders and LanguageMixin translation injection, EntityGenetics with LivingEntity duck interface NBT persistence, SizeStatsBuilder mapped to native Attributes.SCALE with visual client fallback and linked attributes, Boids/Swarm flocking AI (FlockState, FollowLeaderGoal), zero-alloc PlayerVisionTracker, and DasikSupportHelper (Ko-fi, Discord footers).
