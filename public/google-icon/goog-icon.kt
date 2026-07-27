package com.composables

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val GoogIcon: ImageVector
    get() {
        if (_GoogIcon != null) return _GoogIcon!!
        
        _GoogIcon = ImageVector.Builder(
            name = "GoogIcon",
            defaultWidth = 20.dp,
            defaultHeight = 20.dp,
            viewportWidth = 20f,
            viewportHeight = 20f
        ).apply {
            path(
                fill = SolidColor(Color(0xFF4285F4))
            ) {
                moveTo(18.8f, 10.2083f)
                curveTo(18.8f, 9.55825f, 18.7417f, 8.93325f, 18.6333f, 8.33325f)
                horizontalLineTo(10f)
                verticalLineTo(11.8833f)
                horizontalLineTo(14.9333f)
                curveTo(14.7167f, 13.0249f, 14.0667f, 13.9916f, 13.0917f, 14.6416f)
                verticalLineTo(16.9499f)
                horizontalLineTo(16.0667f)
                curveTo(17.8f, 15.3499f, 18.8f, 12.9999f, 18.8f, 10.2083f)
                verticalLineTo(10.2083f)
            }
            path(
                fill = SolidColor(Color(0xFF34A853))
            ) {
                moveTo(9.99998f, 19.1667f)
                curveTo(12.475f, 19.1667f, 14.55f, 18.35f, 16.0667f, 16.95f)
                lineTo(13.0917f, 14.6417f)
                curveTo(12.275f, 15.1917f, 11.2333f, 15.525f, 9.99998f, 15.525f)
                curveTo(7.61665f, 15.525f, 5.59165f, 13.9167f, 4.86665f, 11.75f)
                horizontalLineTo(1.81665f)
                verticalLineTo(14.1167f)
                curveTo(3.32498f, 17.1083f, 6.41665f, 19.1667f, 9.99998f, 19.1667f)
                verticalLineTo(19.1667f)
            }
            path(
                fill = SolidColor(Color(0xFFFBBC05))
            ) {
                moveTo(4.86671f, 11.7416f)
                curveTo(4.68337f, 11.1916f, 4.57504f, 10.6083f, 4.57504f, 9.99993f)
                curveTo(4.57504f, 9.3916f, 4.68337f, 8.80827f, 4.86671f, 8.25827f)
                verticalLineTo(5.8916f)
                horizontalLineTo(1.81671f)
                curveTo(1.19171f, 7.12493f, 0.833374f, 8.5166f, 0.833374f, 9.99993f)
                curveTo(0.833374f, 11.4833f, 1.19171f, 12.8749f, 1.81671f, 14.1083f)
                lineTo(4.86671f, 11.7416f)
                verticalLineTo(11.7416f)
            }
            path(
                fill = SolidColor(Color(0xFFEA4335))
            ) {
                moveTo(9.99998f, 4.48325f)
                curveTo(11.35f, 4.48325f, 12.55f, 4.94992f, 13.5083f, 5.86659f)
                lineTo(16.1333f, 3.24159f)
                curveTo(14.5417f, 1.74159f, 12.475f, 0.833252f, 9.99998f, 0.833252f)
                curveTo(6.41665f, 0.833252f, 3.32498f, 2.89159f, 1.81665f, 5.89159f)
                lineTo(4.86665f, 8.25825f)
                curveTo(5.59165f, 6.09159f, 7.61665f, 4.48325f, 9.99998f, 4.48325f)
                verticalLineTo(4.48325f)
            }
        }.build()
        
        return _GoogIcon!!
    }

private var _GoogIcon: ImageVector? = null

