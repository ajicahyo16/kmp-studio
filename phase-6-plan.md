# Phase 6 Plan — MCP Server Integration

**Status:** Ready for implementation  
**Depends on:** Phase 1–5 (complete)  
**Goal:** AI client can operate KMP UI Studio natively through Model Context Protocol without using `scripts/studio`.

## Required outcome

Provide a local MCP server over stdio that wraps the existing Studio Control API at `http://127.0.0.1:57321`. The MCP process must not duplicate Studio state or UI logic. `StudioControlBridge`, `InteractionScenarioManager`, and `StudioErrorChannel` remain the source of truth inside the running desktop app.

The implementation is complete only when an MCP client can:

1. Discover tools, resources, and prompts.
2. Select a screen/state/device/theme.
3. Interact using stable semantic tags.
4. Capture semantic snapshots and screenshots.
5. Run scenarios and visual comparisons.
6. Read current state, available screens/states, and runtime errors.
7. Receive structured MCP errors when Studio is unavailable or rejects a request.

## Architecture

```text
MCP client (Codex/Claude/etc.)
          │ stdio JSON-RPC
          ▼
ui-studio-mcp process
  protocol + schemas + response mapping
          │ localhost HTTP JSON
          ▼
StudioControlServer :57321
          │
          ├─ StudioControlBridge
          ├─ InteractionScenarioManager
          ├─ Screenshot/Snapshot controllers
          └─ StudioErrorChannel
```

### Decisions

- Create a separate JVM module named `ui-studio-mcp`; do not put the stdio loop in the Compose desktop process.
- Use MCP stdio transport first. Never write logs to stdout because stdout is reserved for JSON-RPC; diagnostics go to stderr.
- Reuse the existing HTTP API through a typed `StudioApiClient` rather than calling Compose classes directly.
- Bind all network access to the existing localhost endpoint. Support `STUDIO_URL`, defaulting to `http://127.0.0.1:57321`.
- Prefer an official/stable Kotlin or JVM MCP SDK compatible with Java 17. If dependency compatibility is uncertain, verify its current official documentation before changing Gradle files.
- Do not remove or change the existing CLI; it remains useful for debugging and parity tests.

## Proposed files

```text
ui-studio-mcp/
├── build.gradle.kts
└── src/
    ├── main/kotlin/studio/mcp/
    │   ├── Main.kt
    │   ├── StudioMcpServer.kt
    │   ├── StudioApiClient.kt
    │   ├── StudioMcpTools.kt
    │   ├── StudioMcpResources.kt
    │   ├── StudioMcpPrompts.kt
    │   └── McpResponseMapper.kt
    └── test/kotlin/studio/mcp/
        ├── StudioApiClientTest.kt
        ├── StudioMcpToolsTest.kt
        └── StudioMcpProtocolTest.kt
```

Also update `settings.gradle.kts`, documentation, and optionally add `scripts/studio-mcp` as a launcher only. Do not embed business logic in shell scripts.

## Phase 6A — Stabilize the API contract

Before implementing MCP, inventory every command and its exact request/response shape. Add only the missing discovery endpoint needed by resources.

Existing read endpoints:

- `GET /health`
- `GET /state`
- `GET /events`
- `GET /errors`
- `GET /snapshot`
- `POST /command`

Existing commands to preserve:

- Control: `select-screen`, `select-state`, `set-device`, `set-theme`, `back`
- Interaction: `tap`, `enter-text`
- Inspection: `get-snapshot`, `screenshot`
- Visual testing: `approve-baseline`, `compare`
- Scenarios: `start-recording`, `stop-recording`, `list-scenarios`, `run-scenario`
- Errors: `report-error`, `get-errors`, `clear-errors`, `export-errors`

Add a read-only discovery response, preferably `GET /catalog`, containing:

```json
{
  "screens": [
    {
      "id": "login",
      "name": "Login",
      "states": [{"id": "empty", "name": "Empty"}]
    }
  ],
  "devices": [{"id": "pixel-8", "name": "Pixel 8"}],
  "themes": ["light", "dark"]
}
```

Acceptance criteria:

- Catalog is generated from `StudioRegistry` and `DeviceRegistry`, not hard-coded.
- Existing HTTP and CLI behavior remains compatible.
- API errors retain `{ok:false,error:{code,message}}`.
- Tests cover catalog serialization and unknown commands.

## Phase 6B — Typed MCP-to-HTTP client

Implement `StudioApiClient` using Java 17 `HttpClient` and kotlinx serialization.

Required behavior:

- Configurable base URL and request timeout.
- Typed methods for health, state, catalog, events, errors, snapshot, and commands.
- Preserve successful JSON payloads without lossy string conversion.
- Map connection failures, timeouts, non-2xx responses, invalid JSON, and Studio error envelopes into explicit client exceptions.
- Never retry mutating commands automatically. One bounded retry is acceptable for idempotent GET requests only.

Acceptance criteria:

- Tests use an in-process fake HTTP server; no running Studio is required.
- Connection-refused and timeout tests return actionable messages mentioning that Studio must be running.
- No Compose dependency in `ui-studio-mcp`.

## Phase 6C — MCP tools

Expose exactly five public tools initially. Use an `action` discriminator so discovery stays small while all existing operations remain accessible.

### `studio_control`

Actions and required arguments:

- `select_screen`: `screen`
- `select_state`: `state`
- `set_device`: `device`
- `set_theme`: `theme` (`light|dark`)
- `back`: optional `progress` (`0..1`, default `1`)
- `get_state`: none

### `studio_interact`

- `tap`: `tag`
- `enter_text`: `tag`, `text`

### `studio_inspect`

- `get_snapshot`: optional `timeoutMs`
- `screenshot`: optional `output`, `timeoutMs`
- `get_events`: none
- `get_errors`: none

### `studio_scenario`

- `list`: none
- `run`: `id`
- `start_recording`: `id`, optional `name`
- `stop_recording`: none

### `studio_compare`

- `capture`: optional `output`, `timeoutMs`
- `approve_baseline`: none
- `compare`: optional `output`, `timeoutMs`

Tool response rules:

- Return concise human-readable text plus structured JSON content when supported by the selected MCP SDK.
- Set the MCP error flag for failed operations; do not return an HTTP error envelope as a successful tool call.
- Preserve Studio error codes such as `screen_not_found`, `semantics_unavailable`, and `screenshot_timeout`.
- Tool descriptions must tell the model when to call discovery resources before guessing IDs/tags.
- Validate schemas before issuing HTTP requests.

## Phase 6D — MCP resources

Expose these resources:

| URI | Source | Content |
|---|---|---|
| `studio://state/current` | `GET /state` | Current screen, state, device, theme, Material You |
| `studio://catalog` | `GET /catalog` | Available screens, preview states, devices, themes |
| `studio://errors` | `GET /errors` | Bounded structured runtime error history |
| `studio://events` | `GET /events` | Recent interaction/control events |
| `studio://snapshot/latest` | `GET /snapshot` | Latest semantic UI tree; unavailable is a clear resource error |

Return `application/json`. Resource reads should always fetch current data rather than cache mutable Studio state.

## Phase 6E — MCP prompts

Add two prompts:

### `studio_ui_inspection_guide`

Guide the model to:

1. Read catalog and current state.
2. Capture/read a semantic snapshot.
3. Use stable tags for interaction.
4. Capture a screenshot and compare against baseline.
5. Read runtime errors after failed rendering or interaction.

Arguments: optional `goal`, `screen`, and `device`.

### `studio_interaction_patterns`

Explain deterministic patterns for screen/state setup, tagged tap/text input, predictive-back progress, scenario execution, checkpoints, and failure recovery.

Arguments: optional `scenarioGoal`.

Prompts must describe current capabilities only; do not promise Phase 7 inspection/design-rule features.

## Phase 6F — Tests and runtime verification

### Automated tests

- Protocol initialization and capability negotiation.
- `tools/list`, `resources/list`, `prompts/list` contain the required names.
- Each tool action maps to the correct HTTP method, command, and arguments.
- Validation rejects missing/invalid fields before HTTP calls.
- Studio HTTP errors become MCP tool errors with preserved code/message.
- Resources return fresh JSON.
- stdout contains protocol frames only.

Run:

```bash
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  ./gradlew :ui-studio-mcp:test :ui-studio-core:desktopTest :ui-studio-app:compileKotlinDesktop
```

### Runtime smoke test

Start Studio:

```bash
ANDROID_HOME=/Users/darlin/Library/Android/sdk \
JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
  ./gradlew :ui-studio-app:run
```

Then connect an MCP inspector/client to the `ui-studio-mcp` stdio command and verify this sequence:

1. Initialize and list capabilities.
2. Read `studio://catalog` and `studio://state/current`.
3. Use returned IDs with `studio_control` to select a screen/state/device.
4. Call `studio_inspect(get_snapshot)`.
5. Call `studio_interact(tap)` using a tag from the snapshot.
6. Call `studio_compare(capture)` and confirm a valid PNG path.
7. Call `studio_scenario(list)` and run one scenario if available.
8. Read `studio://errors`.
9. Stop Studio and verify the next request produces an actionable MCP error, not a server crash.

Record exact commands and observed outputs in the Phase 6 completion notes.

## Guardrails

- Preserve all user changes in the dirty worktree.
- Do not replace the Phase 2 HTTP API or Phase 5 WebSocket server.
- Do not expose a non-local network listener.
- Do not accept arbitrary command names or arbitrary filesystem operations through MCP.
- Screenshot/export output paths follow the current Studio behavior; document that these tools can write files.
- Avoid blocking the MCP request thread indefinitely; cap timeouts at the existing 30 seconds.
- Keep serialization models explicit and testable.
- Do not mark Phase 6 complete based only on compilation.

## Definition of done

- [x] `ui-studio-mcp` builds and runs on Java 17.
- [x] MCP initialization succeeds over stdio.
- [x] Five required tools are discoverable and operational.
- [x] Five resources are discoverable and return live Studio data.
- [x] Two prompts are discoverable with correct optional arguments.
- [x] Catalog/discovery is sourced from runtime registries.
- [x] Studio failures are mapped to structured MCP errors.
- [x] Automated tests pass.
- [x] End-to-end runtime smoke test passes.
- [x] Setup/configuration documentation is added.
- [x] `improvement-phased.md` is updated with implementation and verification evidence.

## Completion update template

When all acceptance criteria pass, change the roadmap heading to `Phase 6: MCP Server Integration ✅ COMPLETE`, check its tasks, and add:

- implementation summary;
- MCP transport and launcher command;
- exact tools/resources/prompts shipped;
- automated test command and result;
- runtime smoke-test evidence;
- completion date.
