# AI Handoff — Execute Phase 6

Implement Phase 6 in `/Users/darlin/Documents/kmp-studio` by following `phase-6-plan.md` as the source of truth.

## Start here

Read these files before editing:

1. `phase-6-plan.md`
2. `improvement-phased.md`
3. `ui-studio-core/src/desktopMain/kotlin/studio/control/StudioControlServer.kt`
4. `ui-studio-core/src/desktopMain/kotlin/studio/control/StudioControlBridge.kt`
5. `ui-studio-core/src/desktopMain/kotlin/studio/app/UiStudioApp.kt`
6. `ui-studio-core/src/desktopMain/kotlin/studio/scenario/InteractionScenarioManager.kt`
7. `ui-studio-core/src/desktopMain/kotlin/studio/error/StudioErrorChannel.kt`
8. `scripts/studio`

## Working instructions

- Inspect `git status` first and preserve unrelated/user-owned changes.
- Implement the phases in order: API catalog → typed client → MCP tools → resources → prompts → tests → runtime verification.
- Keep the MCP server as a separate stdio JVM process/module named `ui-studio-mcp`.
- Reuse the localhost Control API. Do not duplicate Compose state or business logic in the MCP process.
- Verify any MCP dependency against current official documentation before adding it.
- Keep stdout protocol-clean; send diagnostics to stderr.
- Add tests as each layer is implemented rather than postponing all tests.
- Do not stop after compilation. Run the complete automated and live MCP smoke tests defined in the plan.
- Update `improvement-phased.md` only after every Definition of Done item is satisfied.

## Expected final report

Report:

- files/modules added or changed;
- exact MCP tools, resources, and prompts available;
- test commands and results;
- live smoke-test result;
- any deliberate deviations from `phase-6-plan.md` and their reason;
- whether `improvement-phased.md` was marked complete.

Do not mark Phase 6 complete if a real MCP client has not successfully initialized and exercised the running Studio.
