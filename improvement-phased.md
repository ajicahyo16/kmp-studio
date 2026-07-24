# Studio Improvement - Phased Implementation Plan

## Phase 0: Foundation & Stability ✅ COMPLETE
**Goal:** Memastikan Studio stabil dan tidak crash saat preview error

### Tasks:
- [x] **Preview error boundary**
  - ✅ Implement error boundary untuk setiap preview
  - ✅ Tampilkan stack trace, tombol retry, copy diagnostic
  - ✅ Show state dan konfigurasi saat crash
  - ✅ Isolasi crash agar tidak menutup seluruh Studio
  - ✅ Handle Material You crash scenario

**Deliverable:** Studio tetap berjalan meskipun preview crash ✅

**Implementation:**
- Created `PreviewErrorBoundary.kt` with error catching mechanism
- Created `PreviewErrorUI.kt` with full error display (stack trace, retry, copy diagnostic)
- Integrated into `StudioCanvas.kt` wrapping all preview content
- Compilation verified successfully

**Completed:** 2026-07-17

---

## Phase 1: Element Identification & Structure Export ✅ COMPLETE
**Goal:** Memberikan AI kemampuan memahami struktur UI secara semantic

### Tasks:
- [x] **Stable element identifiers**
  - ✅ Implement `Modifier.studioTag(id: String)`
  - ✅ ID stabil untuk semua elemen interaktif
  - ✅ Convention: `"screen.element"` (e.g., `"login.email"`, `"login.submit"`)
  - ✅ Update existing screens untuk menggunakan studio tags

- [x] **Semantic UI snapshot**
  - ✅ Export struktur UI dalam format JSON
  - ✅ Include: role, label, bounds, enabled state, studio tag
  - ✅ API untuk mendapatkan snapshot current preview
  - ✅ Export semantics/accessibility information

**Deliverable:** AI dapat membaca struktur UI tanpa hanya mengandalkan screenshot ✅

**Implementation:**
- Created `StudioTag.kt` in composeApp with `Modifier.studioTag(id)` using testTag with "studio:" prefix
- Created semantic snapshot system in ui-studio-core:
  - `UISnapshotModels.kt`: Serializable data models (UISnapshot, UIElement, BoundsInfo, SnapshotMetadata)
  - `UISnapshotCapture.kt`: Traverses semantics tree and extracts structural information
  - `SnapshotController.kt`: Manages capture requests and auto-exports to JSON files
- Integrated SnapshotController into UiStudioApp with "Snapshot" button in toolbar
- Updated ProfileExampleScreen with studioTag modifiers on all interactive elements
- Added comprehensive test suite (UISnapshotModelsTest) - all tests pass
- Example snapshot JSON output at `docs/snapshot-example.json`
- Auto-export to `~/Desktop/studio-snapshots/` directory

**Note:** Full SemanticsOwner integration was completed in Phase 2.

**Completed:** 2026-07-17

---

## Phase 2: Control API ✅ COMPLETE
**Goal:** Memberikan AI kemampuan mengontrol Studio secara programmatic

### Tasks:
- [x] **CLI/HTTP API untuk kontrol Studio**
  - [x] HTTP server lokal, bind khusus `127.0.0.1:57321`
  - [x] Lifecycle server mengikuti lifecycle composition Studio
  - [x] JSON response dan structured error (`400`, `404`, `409`, `501`)
  - [x] CLI wrapper `scripts/studio`
  - [x] Commands: `select-screen`, `select-state`, `set-device`, `set-theme`
  - [x] Commands: `screenshot`, `get-snapshot`, `get-events`
  - [x] Semantics interaction bridge: `enter-text`, `tap`, `back`
  - [x] Event history melalui `/events` dan `get-events`
  - [x] Async completion/timeout untuk screenshot dan snapshot
  - HTTP/WebSocket server lokal
  - Commands:
    - `studio select-screen <id>`
    - `studio select-state <id>`
    - `studio set-device <device>`
    - `studio set-theme <theme>`
    - `studio enter-text <tag> <text>`
    - `studio tap <tag>`
    - `studio back --progress <float>`
    - `studio screenshot <output>`
    - `studio get-snapshot`
    - `studio get-events`
  - Response format: JSON dengan status dan data
  - Error handling dan timeout

**Deliverable:** AI dapat mengontrol Studio dari command line atau HTTP requests

**Implementation (2026-07-17):**
- Added `StudioControlServer.kt`: local HTTP endpoints `/health`, `/state`, `/events`, `/snapshot`, and `/command`.
- Added `StudioControlBridge.kt`: validated control of screen, preview state, device, and light/dark theme on the Swing UI thread.
- Added CLI wrapper at `scripts/studio` (requires `curl` and `jq`).
- Integrated server startup/shutdown into `UiStudioApp` with `DisposableEffect`.
- Verified end-to-end against a running Studio instance: health, state, and `set-theme` returned valid JSON.
- Connected the real Compose `SemanticsOwner`; semantic snapshots now contain live tagged elements and bounds.
- Implemented `tap` through `SemanticsActions.OnClick` and `enter-text` through `SemanticsActions.SetText`.
- Implemented predictive back progress/commit through scenario actions (`BACK_PROGRESS:<float>` and `POP`).
- Screenshot and snapshot commands wait for actual completion, support configurable timeout, and return `504` on timeout.
- Screenshot accepts an explicit output path and copies the completed PNG there.
- Runtime verified: semantic snapshot captured 112 elements/32 studio tags, `tap profile.followButton` emitted `FollowClicked`, screenshot wrote a valid PNG, and back progress/commit appeared in event history.
- WebSocket real-time subscriptions remain scoped to Phase 5 (Runtime Error Channel); Phase 2 event retrieval is complete through HTTP polling.

**Completed:** 2026-07-17

**Estimated effort:** 7-10 hari

---

## Phase 3: Visual Testing & Comparison ✅ COMPLETE
**Goal:** AI dapat menilai perubahan visual

### Tasks:
- [x] **Screenshot capture system**
  - [x] Programmatic screenshot capture
  - [x] Save dengan naming convention: `<screen>/<device>-<theme>-<state>.png`
  - [x] Organized `current/`, `baseline/`, dan `difference/` folder structure

- [x] **Screenshot regression & visual diff**
  - [x] Golden screenshot storage system
  - [x] Pixel-based comparison
  - [x] Generate diff dengan:
    - [x] Highlighted changed pixels
    - [x] Percentage of change
    - [x] Changed bounding box
    - [x] Layout shift detection (x/y translation, confidence, aligned difference)
  - [x] Before/after side-by-side view
  - [x] Overlay dan difference views
  - [x] API/CLI untuk capture, approve baseline, dan trigger comparison

**Deliverable:** AI dapat membandingkan hasil editan dengan baseline

**Implementation:**
- Updated screenshot paths to `screenshots/{current|baseline|difference}/<screen>/<device>-<theme>-<state>.png`.
- Added `PixelBounds` and `LayoutShift` metrics to `ScreenshotComparison`.
- Added translation search (±8 px) to detect layout shifts and report confidence plus aligned difference percentage.
- Difference images highlight changed pixels and explicitly mark dimension mismatches.
- Inspector now displays changed bounds and detected layout shifts alongside side-by-side, overlay, and difference previews.
- Added `approve-baseline` and `compare` HTTP/CLI commands; comparison JSON includes paths, changed pixels, percentage, bounds, and layout shift.
- Added regression tests for deterministic folder naming, baseline round-trip, dimension mismatch, and translated-layout detection.
- Runtime verified capture → approve baseline → compare: generated current/baseline/difference PNGs and returned `0.00%` for an unchanged frame.

**Completed:** 2026-07-17

**Estimated effort:** 7-10 hari

---

## Phase 4: Interaction Scenarios ✅ COMPLETE
**Goal:** Automated interaction flows untuk testing dan demo

### Tasks:
- [x] **Interaction scenario DSL**
  - DSL syntax:
    ```kotlin
    studioScenario("sign-up-flow") {
        startAt("login", state = "empty")
        enterText("login.email", "darlin@example.com")
        tap("login.sign-up")
        expectScreen("sign-up")
        dragBack(progress = 0.5f)
        capture("predictive-back-halfway")
        completeBack()
        expectScreen("login")
    }
    ```
  - Scenario executor
  - Scenario recorder (record user actions)
  - Scenario library/storage
  - Integration dengan screenshot capture

**Deliverable:** Reusable interaction scenarios untuk testing dan documentation

**Implementation:**
- Added serializable `InteractionScenario` and typed steps: `StartAt`, `EnterText`, `Tap`, `Back`, `Capture`, `ExpectScreen`, and `Wait`.
- Added Kotlin DSL with `studioScenario`, `startAt`, `enterText`, `tap`, `expectScreen`, `dragBack`, `completeBack`, `capture`, and `waitFor`.
- Added fail-fast coroutine executor with per-step success, message, and duration reporting.
- Added JSON scenario repository under `studio-scenarios/<id>.json`.
- Added recorder that captures successful control commands and folds screen/state selection into `startAt`.
- Added API/CLI commands: `start-recording`, `stop-recording`, `list-scenarios`, and `run-scenario`.
- Scenario capture steps use the Phase 3 screenshot pipeline and write named checkpoint PNGs under `scenario-captures/`.
- Added tests for DSL construction, JSON round-trip, fail-fast assertions, and command recording.
- Runtime verified record → save → list → replay using `phase4-smoke`: all 3 steps passed, including semantic tap and screenshot checkpoint.

**Completed:** 2026-07-17

**Estimated effort:** 7-10 hari

---

## Phase 5: Runtime Error Channel ✅ COMPLETE
**Goal:** AI mendapat laporan error terstruktur

### Tasks:
- [x] **Structured error reporting**
  - [x] Error channel API
  - Error format:
    ```json
    {
      "type": "PreviewCrash",
      "screen": "login",
      "state": "error",
      "exception": "IndexOutOfBoundsException",
      "message": "index 36 out of bounds for length 20",
      "source": "DeviceFrame.kt:95",
      "stackTrace": [...],
      "timestamp": "..."
    }
    ```
  - [x] Error subscription via WebSocket
  - [x] Error history/log viewer
  - [x] Export error report

**Deliverable:** AI mendapat notifikasi real-time ketika preview error

**Implementation:**
- Added a unified serializable `StudioRuntimeError` model and bounded newest-first error history (100 entries).
- Preview crashes from `PreviewErrorBoundary` are published automatically with screen, state, exception, source, stack trace, and timestamp.
- Added HTTP `GET /errors` plus control commands `report-error`, `get-errors`, `clear-errors`, and `export-errors` with matching `scripts/studio` CLI commands.
- Added a local-only real-time WebSocket subscription at `ws://127.0.0.1:57322/errors`.
- Added a Runtime errors section in Studio Inspector with recent error cards, clear action, and JSON export.
- Added desktop tests for bounded ordering, preview-error conversion, source/stack preservation, and JSON export.
- Runtime verified: a `Phase5Smoke` error was reported through CLI, broadcast over WebSocket, retrieved via HTTP, exported as JSON, and cleared successfully.

**Completed:** 2026-07-17

**Estimated effort:** 3-5 hari

---

## Phase 6: MCP Server Integration ✅ COMPLETE
**Goal:** Native AI integration melalui Model Context Protocol

**Execution docs:** [`phase-6-plan.md`](phase-6-plan.md) · [`phase-6-ai-handoff.md`](phase-6-ai-handoff.md)

### Tasks:
- [x] **Phase 6A: API Catalog Discovery**
  - [x] GET /catalog endpoint
  - [x] Screens, states, devices, themes from registries
  - [x] CLI support

- [x] **Phase 6B: Typed HTTP Client**
  - [x] StudioApiClient with connection handling
  - [x] Error mapping (connection, timeout, HTTP, Studio errors)
  - [x] Comprehensive test suite with fake HTTP server

- [x] **Phase 6C-E: MCP Server**
  - [x] ui-studio-mcp module structure
  - [x] MCP SDK integration (kotlin-sdk-server:0.7.0)
  - [x] 5 tools operational
  - [x] 5 resources operational
  - [x] 2 prompts operational

- [x] **Phase 6F-G: Runtime Verification**
  - [x] MCP initialize/initialized lifecycle over stdio
  - [x] Automated subprocess protocol integration tests
  - [x] Structured Studio failure mapping
  - [x] End-to-end live Studio smoke test

**Deliverable:** AI dapat mengoperasikan Studio secara native tanpa CLI wrapper

**Implementation:**
- Added GET /catalog endpoint to StudioControlServer returning screens, states, devices, and themes from StudioRegistry and DeviceRegistry
- Created ui-studio-mcp module with StudioApiClient providing typed HTTP access to Studio Control API
- Implemented structured error handling for connection, timeout, HTTP, and Studio envelopes; MCP tool errors preserve code/status/message.
- MCP startup no longer blocks on Studio health: stdio initializes immediately and offline requests return `studio_unavailable` without terminating the session.
- Implemented complete MCP interface:
  - **5 Tools:** studio_control, studio_interact, studio_inspect, studio_scenario, studio_compare
  - **5 Resources:** studio://state/current, studio://catalog, studio://errors, studio://events, studio://snapshot/latest
  - **2 Prompts:** studio_ui_inspection_guide, studio_interaction_patterns
- Added real subprocess protocol tests covering initialization, discovery, every tool action, all resources, both prompts, and offline Studio behavior.
- Live verified protocol `2024-11-05`: all capabilities discovered/read, 8 representative tool calls succeeded against Studio, semantic tag interaction succeeded, screenshot wrote `/tmp/studio-phase6-live.png`, and invalid screen returned structured `screen_not_found` status 404.
- Final verification passed: `:ui-studio-mcp:test`, `:ui-studio-core:desktopTest`, and `:ui-studio-app:compileKotlinDesktop` (`BUILD SUCCESSFUL`).

**Completed:** 2026-07-17

**Estimated effort:** 5-7 hari

---

## Phase 7: AI-Friendly Features ✅ COMPLETE
**Goal:** Advanced features yang memudahkan AI bekerja

**Execution docs:** [`phase-7-plan.md`](phase-7-plan.md) · [`phase-7-ai-handoff.md`](phase-7-ai-handoff.md)

### Tasks:
- [x] **AI inspection mode**
  - [x] Click/hover element untuk inspect tanpa memicu action preview
  - Show:
    - Composable name / studio tag
    - Bounds & padding
    - Colors & contrast ratio
    - Typography
    - Semantics
    - Source file & line
    - Associated state
  - [x] API access untuk same data

- [x] **Design rule checker**
  - Automated checks:
    - Touch target < 48dp
    - Text overflow/clipping
    - Content outside bounds
    - Poor contrast (WCAG)
    - Missing semantic labels
    - Layout issues at large font scale
    - Safe area violations
  - [x] Rule violation API
  - [x] Real-time warnings

- [x] **State matrix viewer**
  - Matrix view: States × Configurations
  - Configurations: Device sizes, themes, font scales
  - Visual indicators: ✓ (OK), ⚠ (Warning), ✕ (Error)
  - Click cell to open combination
  - Batch testing API
  - [x] Export matrix results

- [x] **Prompt context exporter**
  - [x] "Copy AI context" button
  - Generate structured summary:
    - Current screen/state/device
    - Selected element
    - Detected issues
    - Relevant source location
    - Recent events
  - [x] Customizable template

**Implementation:**
- Added device-scoped hover/click inspection with selection overlay, semantic path, stable tags, bounds, optional layout/style/source metadata, duplicate handling, and lifecycle-safe explicit metadata registration.
- Added a canonical rule engine for density-aware touch targets, semantic labels, viewport bounds, WCAG contrast, instrumented clipping, large-font clipping/overlap, and safe drawing bounds. Missing inputs are `notEvaluated`, never silently passed.
- Added Inspector, HTTP, CLI, and MCP access for inspection and violations; MCP now exposes 9 live resources.
- Added a validated, bounded state matrix with per-cell/total timeouts, coroutine cancellation, progress, ✓/⚠/✕ cells, cell apply, versioned JSON export, artifacts, and exact full-state restoration.
- Added versioned JSON/Markdown AI context with selection/source, diagnostics, bounded events/errors, artifacts, matrix summary, preview/copy/file export, and customizable placeholders.
- Automated verification passed: 74 core tests and 9 real-subprocess MCP tests; desktop app compilation succeeded.
- Live verified: device-scoped selection succeeded; a 16-cell matrix completed with artifacts for every cell and restored state; a cancelled 120-cell run restored state; context JSON/Markdown/template/export contained errors/artifacts/matrix; a real stdio client read all 9 resources and exercised Phase 7 actions.

**Documentation:** [`docs/PHASE7_AI_FEATURES.md`](docs/PHASE7_AI_FEATURES.md)

**Completed:** 2026-07-24

**Deliverable:** Complete AI-assisted development environment

**Estimated effort:** 10-14 hari

---

## Summary

### Total Estimated Time: 47-68 hari (approx 2-3 bulan)

### Critical Path:
Phase 0 → Phase 1 → Phase 2 → Phase 6

### High ROI Quick Wins:
1. Phase 0 (stability)
2. Phase 1 (semantic understanding)
3. Phase 2 (control API)

### Dependencies:
- Phase 2 requires Phase 1 (element IDs untuk interaction)
- Phase 3 requires Phase 2 (API untuk trigger captures)
- Phase 4 requires Phase 1 & 2 (IDs dan control API)
- Phase 6 requires Phase 1-5 (wraps semua functionality)
- Phase 7 requires Phase 1-2 (inspection dan checking needs structure data)

### Recommended Approach:
1. **Sprint 1 (Week 1-2):** Phase 0 + Phase 1
2. **Sprint 2 (Week 3-4):** Phase 2
3. **Sprint 3 (Week 5-6):** Phase 3 + Phase 5
4. **Sprint 4 (Week 7-8):** Phase 4
5. **Sprint 5 (Week 9-10):** Phase 6
6. **Sprint 6 (Week 11-12):** Phase 7

### MVP (Minimum Viable Product):
Untuk mendapatkan value terbesar secepat mungkin, fokus pada:
- **Phase 0:** Stability
- **Phase 1:** Element IDs + Semantic snapshot
- **Phase 2:** Control API
- **Phase 6 (partial):** Basic MCP integration

Dengan MVP ini, AI sudah dapat:
- Memahami struktur UI
- Mengontrol Studio
- Mengambil screenshot dan snapshot
- Berinteraksi melalui protocol standard

---

## Target End State: AI Development Loop

```
User memberi instruksi
        ↓
AI mengubah commonMain
        ↓
Hot Reload (Compose)
        ↓
AI memilih screen/state/device via MCP
        ↓
AI menjalankan interaction via stable IDs
        ↓
Screenshot + Semantic snapshot + Diagnostics
        ↓
AI mengevaluasi hasil via visual diff & design rules
        ↓
AI memperbaiki jika ada issue
        ↓
Loop sampai perfect ✓
```

**Key Insight:** Kombinasi **MCP/control bridge + semantic snapshot** adalah investasi paling berharga. Ini mengubah Studio dari preview tool menjadi **AI-operable visual development environment**.
