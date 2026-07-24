# Material You Color Space Crash Fix

## Issue
When Material You preview is enabled in UI Studio, the application crashes with:
```
java.lang.ArrayIndexOutOfBoundsException: Index 36 out of bounds for length 20
at androidx.compose.ui.graphics.Color.getColorSpace-impl(Color.kt:660)
```

## Root Cause
The `Hsl.toColor()` function in `MaterialYou.kt` was creating `Color` objects using the short constructor:
```kotlin
return Color(r + m, g + m, b + m)
```

This constructor attempts to infer the color space, which can lead to an invalid color space index when the RGB values are in certain ranges. The Compose framework then tries to access a color space array with an out-of-bounds index.

## Solution
Explicitly specify the sRGB color space and clamp RGB values to valid range [0, 1]:

```kotlin
return Color(
    red = (r + m).coerceIn(0f, 1f),
    green = (g + m).coerceIn(0f, 1f),
    blue = (b + m).coerceIn(0f, 1f),
    alpha = 1f,
    colorSpace = androidx.compose.ui.graphics.colorspace.ColorSpaces.Srgb
)
```

## Why This Works
1. **Explicit Color Space**: By explicitly specifying `ColorSpaces.Srgb`, we avoid the inference logic that was selecting an invalid color space
2. **Value Clamping**: `coerceIn(0f, 1f)` ensures RGB values are always in valid range, preventing edge cases
3. **Standard Color Space**: sRGB is the standard color space for UI rendering and is guaranteed to be supported

## Files Modified
- `ui-studio-core/src/desktopMain/kotlin/studio/shared/ui/theme/MaterialYou.kt`

## Testing
To test the fix:
1. Run UI Studio: `./run_gradle.sh :ui-studio-app:run`
2. Open any screen preview
3. Enable "Material You preview" from the Inspector panel
4. Change seed colors and styles
5. Verify no crashes occur

## Related
This fix complements the Phase 0 Preview Error Boundary system. While the error boundary catches errors at the composable level, this fix prevents the crash at the graphics rendering level where error boundaries cannot intercept.

## Date
2026-07-17
