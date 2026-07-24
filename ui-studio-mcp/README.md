# KMP UI Studio MCP Server

Model Context Protocol server for KMP UI Studio, enabling AI-native control over the preview environment.

## Status

✅ **Phase 6 Complete**: stdio initialization, 5 tools, 5 resources, 2 prompts, structured failures, automated protocol tests, and live Studio smoke tests are operational on Java 17.

## Architecture

```
MCP Client (Claude/Cursor/etc.)
         ↓ stdio JSON-RPC
ui-studio-mcp process
         ↓ HTTP JSON
StudioControlServer :57321
         ↓
Studio Desktop App (Compose)
```

## Implementation

### Completed

- ✅ `StudioApiClient`: Typed HTTP client with connection handling and error mapping
- ✅ HTTP client tests with a fake Studio server
- ✅ Real subprocess stdio protocol integration tests
- ✅ Module structure and build configuration
- ✅ Java 17 toolchain and Kotlin serialization
- ✅ MCP SDK dependency (`io.modelcontextprotocol:kotlin-sdk-server:0.7.0`)
- ✅ 5 tools, 5 resources, and 2 prompts registered through `Server.connect(StdioServerTransport)`
- ✅ Structured MCP tool failures preserve Studio error code, HTTP status, and message
- ✅ MCP initializes even when Studio is offline; individual requests return `studio_unavailable`

## MCP Interface

### Tools (5)

| Tool | Actions | Description |
|------|---------|-------------|
| `studio_control` | select_screen, select_state, set_device, set_theme, back, get_state | Screen/state/device/theme selection |
| `studio_interact` | tap, enter_text | Semantic tag-based interaction |
| `studio_inspect` | get_snapshot, screenshot, get_events, get_errors | State inspection and capture |
| `studio_scenario` | list, run, start_recording, stop_recording | Scenario management |
| `studio_compare` | capture, approve_baseline, compare | Visual regression testing |

### Resources (5)

| URI | Content |
|-----|---------|
| `studio://state/current` | Current screen, state, device, theme |
| `studio://catalog` | Available screens, states, devices, themes |
| `studio://errors` | Runtime error history |
| `studio://events` | Interaction event log |
| `studio://snapshot/latest` | Latest semantic UI tree |

### Prompts (2)

- `studio_ui_inspection_guide`: Step-by-step UI inspection workflow
- `studio_interaction_patterns`: Deterministic interaction patterns

## Usage

### Prerequisites

1. Start Studio:
   ```bash
   JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
   ./gradlew :ui-studio-app:run
   ```

2. Verify Studio API is running:
   ```bash
   curl http://127.0.0.1:57321/health
   ```

### Running the MCP Server

```bash
# Build
./gradlew :ui-studio-mcp:build

# Run (stdio mode for MCP clients)
./gradlew :ui-studio-mcp:run

# Or use the distribution
./ui-studio-mcp/build/install/ui-studio-mcp/bin/ui-studio-mcp
```

### Configuration

- `STUDIO_URL`: Studio Control API base URL (default: `http://127.0.0.1:57321`)

### Testing with MCP Inspector

```bash
npx @modelcontextprotocol/inspector \
  ./ui-studio-mcp/build/install/ui-studio-mcp/bin/ui-studio-mcp
```

## Development

### Tests

```bash
./gradlew :ui-studio-mcp:test
```

Tests verify:
- Connection handling
- Error response mapping
- Timeout behavior
- Studio error envelope parsing
- MCP initialize/initialized lifecycle over real stdio
- Discovery and execution of every tool action
- Reads of all resources and both prompts
- Server availability and structured errors while Studio is offline

## References

- [MCP Specification](https://modelcontextprotocol.io/specification/latest)
- [Kotlin SDK Documentation](https://kotlin.sdk.modelcontextprotocol.io/)
- [Studio Control API](../ui-studio-core/src/desktopMain/kotlin/studio/control/)
- [Phase 6 Implementation Plan](../phase-6-plan.md)
