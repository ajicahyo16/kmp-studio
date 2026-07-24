# Phase 7 — AI-Friendly Features

Phase 7 adds element inspection, deterministic design diagnostics, state/configuration matrices, and an AI context exporter. The same services are available in the Studio UI, HTTP API, CLI, and MCP server.

## Inspection

Enable **Inspect element** in Inspector. Hover highlights the smallest semantic element under the pointer; click selects it without invoking the preview action. Details include stable tag, role, bounds, semantics, optional layout/style/source metadata, and associated diagnostics.

Facts unavailable from standard Compose semantics remain `null`. Screen code can explicitly add them:

```kotlin
Modifier
    .studioTag("login.submit")
    .studioElementMetadata(
        tag = "login.submit",
        source = SourceLocation("LoginScreen.kt", 42, "LoginScreen"),
        layout = ElementLayoutInfo(clipped = false),
    )
```

The metadata registry is composition-lifecycle-aware and removes stale registrations.

```bash
scripts/studio get-snapshot
scripts/studio select-element profile.followButton
scripts/studio get-selected-element
scripts/studio clear-element-selection
```

## Design checks

`scripts/studio run-design-checks` evaluates:

- 48 dp touch targets using the active Compose density;
- missing semantic labels;
- content outside the active device viewport;
- WCAG contrast when explicit colors are known;
- clipping when explicit layout metadata is known;
- large-font clipping/overlap at 1.3× or larger;
- active device safe-drawing bounds.

Rules lacking required facts return `evaluated=false` with an explanation. They are never silently reported as passing.

## State matrix

The Inspector matrix section runs states × devices × themes × font scales. It shows progress and ✓/⚠/✕ cells; clicking a cell applies its configuration.

```bash
scripts/studio start-matrix-run \
  '["default","loading"]' \
  '["pixel-standard","responsive-compact"]' \
  '["light","dark"]' \
  '[1,1.5]'
scripts/studio get-matrix-run
scripts/studio cancel-matrix-run
scripts/studio export-matrix /tmp/matrix.json
```

Runs are sequential, limited to 256 cells, cancellable, and protected by per-cell/total timeouts. Every cell records diagnostics, duration, snapshot, screenshot, and difference artifact paths. The complete original `StudioState` is restored in `finally`.

## AI context

Inspector supports JSON/Markdown selection, preview, clipboard copy, file export, and an optional template. Placeholders:

`{screen}`, `{state}`, `{device}`, `{theme}`, `{fontScale}`, `{selected}`, `{diagnostics}`, `{events}`, `{errors}`, `{artifacts}`, `{matrix}`, `{goal}`.

```bash
scripts/studio get-ai-context json
scripts/studio get-ai-context markdown 'Screen={screen}; Selected={selected}; Issues={diagnostics}'
scripts/studio export-ai-context /tmp/context.json json
```

Context is versioned and bounded. It contains active configuration, selection/source, diagnostics, recent events/errors, artifact paths, and matrix summary. It never reads arbitrary source files or environment variables.

## MCP

Phase 7 adds:

- `studio://inspection/selected`
- `studio://diagnostics/violations`
- `studio://context/current`
- `studio://matrix/current`

Inspection, diagnostics, context, and matrix operations are exposed through `studio_inspect`.

## Verification

```bash
./run_gradle.sh \
  :ui-studio-core:desktopTest \
  :ui-studio-app:compileKotlinDesktop \
  :ui-studio-mcp:test \
  --no-daemon --console=plain --rerun-tasks
```

Verified 2026-07-24: 74 core tests and 9 MCP tests passed; a live 16-cell matrix generated artifacts for every cell; a cancelled 120-cell run restored the original state; HTTP/CLI context exports included errors/artifacts/matrix; a real stdio client read all nine resources and exercised Phase 7 actions.
