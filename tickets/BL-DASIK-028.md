# 🎫 [BL-DASIK-028] Once-Ever First-World Greeting & Persistent Milestone Deduplication

- **Ticket ID**: `[BL-DASIK-028]`
- **Category**: `[REFINEMENT]` / `[BUGFIX]`
- **Priority**: `[HIGH]`
- **Target Version**: `1.13.4` (MC 26.2/26.3), `1.13.4+26.1.2`, `1.4.5+1.21.11`, `1.4.6+1.21.1`, `1.4.8+1.20.1`
- **Scope**: `DasikClientConfig.java`, `ClientPromptManager.java`, `DasikClientConfigTest.java`, `ClientPromptManagerTest.java`, and [Monetization & Creator Support Policy](file:///E:/Minecraft%20Project/.agents/rules/Monetization%20&%20Creator%20Support%20Policy.md) §7
- **Status**: `✅ RESOLVED`
- **Related Ticket**: [`BL-DASIK-022`](BL-DASIK-022.md)
- **Date Added**: `2026-12-01`

---

## 🎯 1. Goal & Definition of Done (The 4-Pillar Objective Architecture)

1. **North Star Objective**: Eliminate repetitive creator support ads on every world join and save reload by persisting delivery state in `config/dasik_library_client.json`:
   - Deliver the 8-second (160-tick) welcome greeting **once ever per Minecraft install** (`worldStartGreetingShown`), instead of once per connection/world join.
   - Persist earned milestone prompt IDs (`shownMilestones`) on delivery so `SHOWN_ADVANCEMENTS.clear()` on disconnect never causes already-earned advancements to re-fire on save reload.
2. **In-Game Experience (Before vs. After)**:
   - *Before*: Players saw the welcome greeting on every world join/reconnect, and earned milestone prompts re-triggered on subsequent world reloads.
   - *After*: Players see the welcome greeting once on their first world load, and each milestone advancement prompt fires once across its entire install lifetime (unless manually cleared in `dasik_library_client.json`).
3. **🚫 Anti-Goals (The Creep Shield)**:
   - ❌ **Zero Server GameRules or Server Broadcasts**: Persistence remains 100% client-side in `config/dasik_library_client.json`.
   - ❌ **Zero Breaking Public API Changes**: Existing `showSupportPrompts`, `showWorldStartGreeting`, and `DasikPromptRegistry.register(...)` signatures remain 100% backwards-compatible.
   - ❌ **Zero Downstream Mod Edits**: All behavior is centralized inside `DasikLibrary`.
4. **✅ Definition of Done**:
   - [x] `DasikClientConfig` adds backwards-compatible `worldStartGreetingShown` (`false` default) and null-safe `shownMilestones` (`LinkedHashSet`) with atomic `markWorldStartGreetingShown()` and `markMilestoneShown(String)` helpers.
   - [x] `ClientPromptManager` checks and updates persistent state on join, tick, and prompt delivery across all 5 active anchors (`26.2/26.3`, `26.1.2`, `1.21.11`, `1.21.1`, `1.20.1`).
   - [x] Headless JUnit tests verify legacy JSON compatibility, `null` `shownMilestones` safety, once-ever greeting suppression across reconnect/reload, and milestone deduplication across disconnect/reload.
   - [x] Policy §7 updated and validated with `code_auditor.py --check-rules`.
