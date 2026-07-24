# Phase 7 Plan — AI-Friendly Features

**Status:** Ready after Phase 6  
**Depends on:** Phase 1–6  
**Goal:** Turn Studio diagnostics, inspection, configuration coverage, and current context into structured data that both humans and AI clients can use.

## Required outcome

Phase 7 delivers four connected capabilities:

1. Element inspection with stable selection and structured details.
2. Deterministic design-rule diagnostics.
3. Batch state/configuration matrix execution and export.
4. A prompt-context package combining current state, selection, issues, source, events, and errors.

Every capability must be usable from the Studio UI and the control/MCP layer. The UI and APIs must call the same services so results cannot diverge.

## Architecture

```text
Compose preview + semantics + optional studio metadata
                         │
                         ▼
                InspectionSnapshot
                  │      │
                  │      └─ DesignRuleEngine → violations
                  │
                  ├─ Inspector selection UI
                  ├─ Control API / MCP resources & tools
                  ├─ StateMatrixRunner → cell results/artifacts
                  └─ PromptContextExporter
```

### Design decisions

- Extend the existing semantic snapshot pipeline; do not create a second unrelated UI tree.
- Keep rule evaluation pure and deterministic wherever possible.
- Separate observed facts from inferred diagnostics. For example, bounds are observed; likely clipping based only on bounds is an inference and must say so.
- Source location, padding, colors, and typography are not reliably available from standard Compose semantics. Add explicit Studio metadata/instrumentation for them instead of fabricating values.
- Batch runs must be cancellable, sequential by default, and restore the user's original Studio configuration afterward.
- Phase 7 APIs are added to Phase 2 and exposed through Phase 6 MCP. Do not create a third protocol.

## Proposed packages/files

```text
ui-studio-core/src/desktopMain/kotlin/studio/
├── inspection/
│   ├── InspectionModels.kt
│   ├── InspectionController.kt
│   ├── ElementMetadata.kt
│   ├── ElementMetadataModifier.kt
│   └── ElementHitTester.kt
├── diagnostics/
│   ├── DesignRule.kt
│   ├── DesignRuleEngine.kt
│   ├── DesignViolation.kt
│   └── rules/
│       ├── TouchTargetRule.kt
│       ├── SemanticLabelRule.kt
│       ├── BoundsRule.kt
│       ├── ContrastRule.kt
│       ├── TextOverflowRule.kt
│       ├── LargeFontRule.kt
│       └── SafeAreaRule.kt
├── matrix/
│   ├── StateMatrixModels.kt
│   ├── StateMatrixRunner.kt
│   ├── StateMatrixController.kt
│   └── StateMatrixExporter.kt
└── context/
    ├── PromptContextModels.kt
    ├── PromptContextExporter.kt
    └── PromptTemplate.kt
```

Add focused desktop tests for each package. Exact file grouping may change if a smaller structure is clearer, but model, engine, UI/controller, and transport responsibilities must remain separated.

## Phase 7A — Inspection data foundation

Extend `UIElement` without breaking existing snapshot consumers. New fields should have serialization defaults.

Suggested structured fields:

```kotlin
@Serializable
data class ElementStyleInfo(
    val foregroundArgb: Long? = null,
    val backgroundArgb: Long? = null,
    val fontFamily: String? = null,
    val fontSizeSp: Float? = null,
    val fontWeight: Int? = null,
    val lineHeightSp: Float? = null,
)

@Serializable
data class ElementLayoutInfo(
    val paddingStartDp: Float? = null,
    val paddingTopDp: Float? = null,
    val paddingEndDp: Float? = null,
    val paddingBottomDp: Float? = null,
    val clipped: Boolean? = null,
)

@Serializable
data class SourceLocation(
    val file: String,
    val line: Int? = null,
    val symbol: String? = null,
)
```

Add a Studio metadata modifier/API for fields Compose semantics cannot expose. It should compose with `studioTag`, have no visible rendering effect, and be optional. Missing facts remain `null`/`unknown` in API and UI.

Acceptance criteria:

- Existing snapshots deserialize successfully.
- Metadata is preserved in JSON snapshots.
- No fake padding, style, or source values are generated.
- Duplicate stable tags produce a structured diagnostic.
- Unit tests cover metadata present, absent, and malformed/duplicate cases.

## Phase 7B — AI inspection mode

### Selection behavior

- Add an Inspector toggle named `Inspect element`.
- When enabled, pointer movement highlights the smallest visible element containing the pointer.
- Click selects that element without invoking its normal UI action.
- Escape or toggling the mode off clears hover; explicit selection remains until cleared or invalidated by a new snapshot.
- Selection identity prefers `studioTag`, then semantic/test tag, then snapshot element ID.
- Draw highlight and bounds without changing preview layout.

### Inspector detail panel

Show:

- identity: role, generated ID, Studio tag, test tag;
- label/text/content description and relevant semantics;
- window bounds and size;
- known padding/layout metadata;
- known foreground/background colors and calculated contrast;
- typography metadata;
- source file/line/symbol;
- current screen/state/device/theme/font scale;
- violations associated with the selected element.

Unknown values must display `Unavailable`, not zero or guessed data.

### API and MCP

Add commands/endpoints for:

- `select-element` by stable tag or snapshot ID;
- `clear-element-selection`;
- `get-selected-element`;
- `get-inspection-snapshot`.

Expose current selection through Phase 6, preferably `studio://inspection/selected`, and extend `studio_inspect` with `select_element`, `clear_selection`, and `get_selected_element` actions.

Acceptance criteria:

- UI click selection and API selection yield identical serialized details.
- Selecting a missing/ambiguous tag returns a structured error.
- Preview actions are suppressed only while inspection mode captures a click.
- Selection does not crash when recomposition removes the element.

## Phase 7C — Design rule engine

### Common model

```kotlin
@Serializable
data class DesignViolation(
    val id: String,
    val ruleId: String,
    val severity: ViolationSeverity,
    val elementId: String? = null,
    val studioTag: String? = null,
    val message: String,
    val evidence: Map<String, String>,
    val recommendation: String,
    val confidence: DiagnosticConfidence,
)
```

Each rule declares its ID, description, required inputs, and evaluator. If required inputs are unavailable, return `notEvaluated` metadata rather than silently passing.

### Initial rules

1. **Touch target:** clickable target width or height below 48 dp. Convert pixels to dp using the active device density; do not compare raw pixels to 48.
2. **Missing semantic label:** interactive element lacks meaningful text/content description/state description.
3. **Outside bounds:** visible element lies partially or completely outside the preview viewport or declared safe content region.
4. **Poor contrast:** WCAG relative luminance comparison when foreground and effective background are known. Thresholds: 4.5:1 normal text, 3:1 large text and meaningful graphical controls. Report unknown background as not evaluated.
5. **Text overflow/clipping:** use actual layout/overflow metadata when instrumented. Bounds-only heuristics must be labeled low confidence.
6. **Large font layout:** rerun inspection at configured large-font scale and report clipping, overlap, or outside-bounds differences.
7. **Safe area:** compare interactive/important content against device cutout, system-bar, and gesture insets from the active device profile.

Replace or adapt the current coarse `AccessibilityAuditor` so there is one canonical violation model. Preserve any existing UI features that consume its output during migration.

### Real-time behavior

- Debounce evaluation after a new snapshot/configuration.
- Never run expensive screenshot/layout comparisons on every pointer move.
- Display warning/error counts in Inspector and overlays.
- Allow rule and severity filters.

### API and MCP

- `run-design-checks` command with optional rule IDs.
- `GET /violations` returns latest result and not-evaluated rules.
- Add `studio://diagnostics/violations` and `studio_inspect(run_design_checks)` through MCP.

Acceptance criteria:

- Pure rule tests include pass, fail, boundary, and unavailable-input cases.
- Every violation contains evidence and recommendation.
- Results are deterministic for identical inspection snapshots.
- WCAG calculations use tested sRGB linearization and ratio formulas.

## Phase 7D — State matrix viewer and runner

### Matrix definition

Rows are preview states. Columns are configurations formed from selected dimensions:

- device;
- theme;
- font scale.

Do not generate an unbounded Cartesian product silently. Show the planned cell count and require explicit execution. Provide reasonable defaults: current screen, its states, current device plus one compact/one large device, light/dark, and font scales 1.0/1.5/2.0.

### Cell execution

For each cell:

1. Apply screen/state/device/theme/font scale.
2. Wait for recomposition/settling using completion signals, not a fixed delay alone.
3. Capture semantic/inspection snapshot.
4. Run design rules.
5. Optionally capture screenshot and comparison.
6. Store status: `ok`, `warning`, `error`, `executionError`, or `cancelled`.
7. Store artifact paths and timing.

Runner requirements:

- cancellable and sequential initially;
- per-cell and total timeouts;
- progress reporting;
- restore original configuration in `finally`;
- failures isolated to their cell;
- bounded in-memory results with explicit persisted export.

### UI

- Grid with states as rows and configurations as columns.
- Icons: ✓ OK, ⚠ warning, ✕ error; distinguish execution failure.
- Click a cell to apply its combination and show details/artifacts.
- Filters for states, devices, themes, font scales, and rules.
- Progress/cancel controls.

### API and MCP

- `start-matrix-run`, `get-matrix-run`, `cancel-matrix-run`, `apply-matrix-cell`, `export-matrix`.
- APIs use run IDs and must not block one request for the entire batch.
- Add MCP actions/resources for starting, polling, cancelling, applying, and exporting runs.

Export a versioned JSON report containing definition, environment, timestamps, cell results, violations, and artifact paths. Optional HTML is a follow-up, not required for completion.

Acceptance criteria:

- Tests prove cancellation and original-state restoration.
- One bad cell does not abort remaining cells.
- Cell status is derived consistently from violation severity.
- Runtime test covers at least two states × two devices × two themes × two font scales.

## Phase 7E — Prompt context exporter

Build a versioned structured model first, then render it using a template.

Required context:

- current screen/state/device/theme/font scale;
- selected element and source location, if any;
- semantic path and relevant properties;
- current design violations and not-evaluated rules;
- recent bounded events and runtime errors;
- latest screenshot/snapshot/diff paths;
- optional matrix cell/run summary;
- explicit user goal field when supplied.

Outputs:

- canonical JSON for machines;
- concise Markdown for copy/paste;
- customizable template with documented placeholders and safe missing-value behavior.

UI:

- `Copy AI context` button;
- format selector (Markdown/JSON);
- preview before copying;
- options for events/errors and maximum item count;
- export-to-file action.

API/MCP:

- `get-ai-context` with format/options;
- `export-ai-context` with output path/options;
- `studio://context/current` resource;
- MCP prompt can embed this context without requiring the model to assemble it manually.

Safety and size:

- Bound event/error counts and overall text size.
- Do not include environment variables, arbitrary file contents, or secrets.
- Source location is metadata only; do not automatically read the source file.
- Clearly label stale snapshot/screenshot timestamps.

Acceptance criteria:

- Deterministic golden tests for JSON and Markdown rendering.
- Missing selection/artifacts do not break export.
- Clipboard and file export contain the same rendered content.
- MCP and HTTP return the same canonical context model.

## Phase 7F — Automated and runtime verification

### Automated verification

Minimum suites:

- inspection metadata serialization and hit testing;
- selection lifecycle across snapshot replacement;
- each design rule including unavailable inputs;
- WCAG contrast test vectors;
- matrix expansion, status aggregation, cancellation, timeout, and state restoration;
- context JSON/Markdown golden tests;
- HTTP command/endpoint mappings;
- Phase 6 MCP mappings for new tools/resources.

Run the relevant module tests plus:

```bash
ANDROID_HOME=/Users/darlin/Library/Android/sdk \
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  ./gradlew :ui-studio-core:desktopTest \
  :ui-studio-app:compileKotlinDesktop \
  :ui-studio-mcp:test
```

If Phase 6 uses a different MCP task/module name, use its actual test task and document the command.

### Runtime verification

1. Launch Studio and activate inspection mode.
2. Hover/select a tagged element; confirm overlay, panel, HTTP, and MCP report the same identity/bounds.
3. Trigger checks on a known fixture containing a small target, missing label, low contrast, and clipped text.
4. Confirm expected violations and evidence; confirm unknown style data is not guessed.
5. Run a 2 × 2 × 2 × 2 matrix, observe progress, open a cell, and export JSON.
6. Cancel a second run and confirm the original Studio configuration is restored.
7. Copy/export AI context and verify state, selection, violations, events/errors, and artifacts.
8. Exercise the same capabilities from an actual MCP client.

Use deterministic test fixtures/screens rather than depending only on visually complex production previews.

## Guardrails

- Preserve all existing/user-owned changes in the dirty worktree.
- Do not claim exact padding, color, typography, clipping, or source data unless it was observed/instrumented.
- Do not use screenshot pixel sampling as the sole source of semantic foreground/background identity.
- Do not freeze the Compose UI thread during matrix execution.
- Do not allow unlimited matrix combinations or unbounded histories.
- Do not silently mutate the user's configuration after a matrix run.
- Keep API compatibility for Phases 1–6.
- Do not mark a rule as passed when it could not be evaluated.
- Do not mark Phase 7 complete based on UI screenshots or compilation alone.

## Recommended implementation order

1. Inspection models and metadata modifier.
2. Selection/hit testing and Inspector UI.
3. Canonical design-rule engine and initial rules.
4. HTTP API and Phase 6 MCP exposure for inspection/violations.
5. Matrix models and runner.
6. Matrix UI/API/MCP/export.
7. Prompt context model, renderers, UI/API/MCP.
8. Full automated and runtime verification.

## Definition of done

- [x] Inspection mode selects and highlights elements without triggering them.
- [x] Inspector/API/MCP expose the same structured element details.
- [x] Unknown metadata is represented honestly.
- [x] Seven required design checks exist with evidence/confidence/not-evaluated behavior.
- [x] Violations are visible in real time and available through API/MCP.
- [x] Matrix viewer supports states × devices × themes × font scales.
- [x] Matrix runs are cancellable and restore the original configuration.
- [x] Matrix JSON export is versioned and complete.
- [x] AI context exports canonical JSON and concise Markdown.
- [x] Copy/export/API/MCP context outputs agree.
- [x] Automated tests pass.
- [x] UI, HTTP, and real MCP runtime smoke tests pass.
- [x] User-facing setup/usage documentation is updated.
- [x] `improvement-phased.md` records implementation evidence and completion date.

## Completion update template

Only after all Definition of Done items pass, change the roadmap heading to `Phase 7: AI-Friendly Features ✅ COMPLETE`, check each task, and document:

- metadata and inspection implementation;
- shipped rules and limitations/not-evaluated cases;
- matrix dimensions, execution behavior, and export format;
- context formats and customization;
- HTTP/MCP additions;
- automated test command/result;
- runtime verification evidence;
- completion date.
