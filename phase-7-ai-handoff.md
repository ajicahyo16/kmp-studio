# AI Handoff — Execute Phase 7

Implement Phase 7 in `/Users/darlin/Documents/kmp-studio` using `phase-7-plan.md` as the source of truth. Phase 6 must be operational first because Phase 7 includes MCP exposure and live MCP verification.

## Read before editing

1. `phase-7-plan.md`
2. `improvement-phased.md`
3. `phase-6-plan.md` and the actual Phase 6 implementation
4. `ui-studio-core/src/desktopMain/kotlin/studio/semantic/UISnapshotModels.kt`
5. `ui-studio-core/src/desktopMain/kotlin/studio/semantic/UISnapshotCapture.kt`
6. `ui-studio-core/src/desktopMain/kotlin/studio/semantic/SnapshotController.kt`
7. `ui-studio-core/src/desktopMain/kotlin/studio/inspector/StudioInspector.kt`
8. `ui-studio-core/src/desktopMain/kotlin/studio/canvas/StudioCanvas.kt`
9. `ui-studio-core/src/desktopMain/kotlin/studio/accessibility/AccessibilityModels.kt`
10. Control API, error channel, screenshot, state, device profile, and MCP code relevant to the plan.

## Working instructions

- Inspect `git status` first and preserve unrelated/user-owned changes.
- Confirm Phase 6 is implemented and tested. If it is not, stop and report that dependency rather than inventing a parallel integration path.
- Follow the recommended implementation order in the plan.
- Extend the current semantic snapshot; do not build a competing element tree.
- Treat unavailable Compose information as unknown. Never fabricate padding, colors, typography, clipping, or source locations.
- Keep rule evaluation deterministic and test pure logic extensively.
- Keep batch matrix work off the UI thread, cancellable, bounded, and state-restoring.
- Add HTTP and MCP support from the same services used by the Studio UI.
- Use deterministic fixture previews for rule and matrix verification.
- Run automated tests incrementally and finish with real UI + HTTP + MCP smoke tests.
- Update `improvement-phased.md` only when every Definition of Done checkbox is genuinely satisfied.

## Required final report

Report:

- files/modules added or changed;
- inspection metadata supported and fields that remain unavailable;
- exact design rules, thresholds, evidence, and confidence behavior;
- matrix dimensions, tested cell count, cancellation/state-restoration result, and export path;
- AI context formats and example output location;
- HTTP and MCP additions;
- automated test commands/results;
- live UI/HTTP/MCP smoke-test evidence;
- deviations from `phase-7-plan.md` and why;
- whether `improvement-phased.md` was marked complete.

Do not mark Phase 7 complete if inspection data is guessed, matrix state restoration is unverified, or a real MCP client has not exercised the new capabilities.
