# Screens in this template

This directory contains reference previews for KMP UI Studio. They are not required application features.

- `examples/` contains one complete stateless screen example with typed UI state and actions. It is safe to delete after registering your first real screen.
- `sandbox/` contains optional diagnostics used to exercise navigation, back handling, lifecycle, permissions, network, sensors, and animations inside Studio.

Place real application screens in packages that match the product, for example `screens/auth`, `screens/home`, or `screens/settings`.

When deleting a screen, also remove its preview data and its entry from `ui-studio/src/desktopMain/kotlin/studio/registry/StudioScreenRegistry.kt`.
