package com.example.funduscare.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings

object FundusCareIcons {

    // EYE LOGO
    val EyeLogo: ImageVector
        get() {
            if (_eyeLogo != null) return _eyeLogo!!
            _eyeLogo = ImageVector.Builder(
                name = "EyeLogo",
                defaultWidth = 120.dp,
                defaultHeight = 120.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    fill = SolidColor(Color(0xFF4B2C20)),
                    pathFillType = PathFillType.NonZero
                ) {
                    moveTo(12f, 4.5f)
                    // cubicTo → curveTo
                    curveTo(6f, 4.5f, 3f, 12f, 3f, 12f)
                    curveTo(3f, 12f, 6f, 19.5f, 12f, 19.5f)
                    curveTo(18f, 19.5f, 21f, 12f, 21f, 12f)
                    curveTo(21f, 12f, 18f, 4.5f, 12f, 4.5f)
                    close()

                    moveTo(12f, 15.75f)
                    curveTo(10f, 15.75f, 8.25f, 14f, 8.25f, 12f)
                    curveTo(8.25f, 10f, 10f, 8.25f, 12f, 8.25f)
                    curveTo(14.75f, 8.25f, 15.75f, 10f, 15.75f, 12f)
                    curveTo(15.75f, 14f, 14f, 15.75f, 12f, 15.75f)
                    close()

                    moveTo(12f, 10.5f)
                    curveTo(10.62f, 10.5f, 9.5f, 11.62f, 9.5f, 13f)
                    curveTo(9.5f, 14.38f, 10.62f, 15.5f, 12f, 15.5f)
                    curveTo(13.38f, 15.5f, 14.5f, 14.38f, 14.5f, 13f)
                    curveTo(14.5f, 11.62f, 13.38f, 10.5f, 12f, 10.5f)
                    close()
                }
            }.build()
            return _eyeLogo!!
        }
    private var _eyeLogo: ImageVector? = null


    // PREVIOUS REPORTS ICON
    val PreviousReports: ImageVector
        get() {
            if (_prevReports != null) return _prevReports!!
            _prevReports = ImageVector.Builder(
                name = "PreviousReports",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    fill = SolidColor(Color(0xFF4B2C20)),
                    pathFillType = PathFillType.NonZero
                ) {
                    moveTo(3f, 13f)
                    horizontalLineTo(5f)
                    verticalLineTo(11f)
                    horizontalLineTo(3f)
                    verticalLineTo(13f)
                    close()

                    moveTo(7f, 13f)
                    horizontalLineTo(21f)
                    verticalLineTo(11f)
                    horizontalLineTo(7f)
                    verticalLineTo(13f)
                    close()

                    moveTo(7f, 17f)
                    horizontalLineTo(21f)
                    verticalLineTo(15f)
                    horizontalLineTo(7f)
                    verticalLineTo(17f)
                    close()

                    moveTo(7f, 9f)
                    horizontalLineTo(21f)
                    verticalLineTo(7f)
                    horizontalLineTo(7f)
                    verticalLineTo(9f)
                    close()

                    moveTo(3f, 17f)
                    horizontalLineTo(5f)
                    verticalLineTo(15f)
                    horizontalLineTo(3f)
                    verticalLineTo(17f)
                    close()

                    moveTo(3f, 9f)
                    horizontalLineTo(5f)
                    verticalLineTo(7f)
                    horizontalLineTo(3f)
                    verticalLineTo(9f)
                    close()
                }
            }.build()
            return _prevReports!!
        }
    private var _prevReports: ImageVector? = null


    // CONSULT DOCTOR ICON
    val ConsultDoctor: ImageVector
        get() {
            if (_doctor != null) return _doctor!!
            _doctor = ImageVector.Builder(
                name = "ConsultDoctor",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    fill = SolidColor(Color(0xFF4B2C20)),
                    pathFillType = PathFillType.NonZero
                ) {
                    moveTo(12f, 12f)
                    curveToRelative(2.21f, 0f, 4f, -1.79f, 4f, -4f)
                    reflectiveCurveToRelative(-1.79f, -4f, -4f, -4f)
                    reflectiveCurveToRelative(-4f, 1.79f, -4f, 4f)
                    reflectiveCurveToRelative(1.79f, 4f, 4f, 4f)
                    close()

                    moveTo(12f, 14f)
                    curveToRelative(-2.67f, 0f, -8f, 1.34f, -8f, 4f)
                    verticalLineToRelative(2f)
                    horizontalLineToRelative(16f)
                    verticalLineToRelative(-2f)
                    curveToRelative(0f, -2.66f, -5.33f, -4f, -8f, -4f)
                    close()
                }
            }.build()
            return _doctor!!
        }
    private var _doctor: ImageVector? = null


    // HOME TAB
    val HomeTab: ImageVector
        get() {
            if (_home != null) return _home!!
            _home = ImageVector.Builder(
                name = "HomeTab",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    fill = SolidColor(Color(0xFF4B2C20)),
                    pathFillType = PathFillType.NonZero
                ) {
                    moveTo(10f, 20f)
                    verticalLineToRelative(-6f)
                    horizontalLineToRelative(4f)
                    verticalLineToRelative(6f)
                    horizontalLineToRelative(5f)
                    verticalLineToRelative(-8f)
                    horizontalLineToRelative(3f)
                    lineToRelative(-10f, -9f)
                    lineToRelative(-10f, 9f)
                    horizontalLineToRelative(3f)
                    verticalLineToRelative(8f)
                    horizontalLineToRelative(5f)
                    close()
                }
            }.build()
            return _home!!
        }
    private var _home: ImageVector? = null


    // CAMERA TAB
    val CameraTab: ImageVector
        get() {
            if (_camera != null) return _camera!!
            _camera = ImageVector.Builder(
                name = "CameraTab",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    fill = SolidColor(Color(0xFF4B2C20)),
                    pathFillType = PathFillType.NonZero
                ) {
                    moveTo(20f, 5f)
                    horizontalLineToRelative(-3.17f)
                    lineToRelative(-1.83f, -2f)
                    horizontalLineToRelative(-4f)
                    lineToRelative(-1.83f, 2f)
                    horizontalLineToRelative(-3.17f)
                    curveToRelative(-1.1f, 0f, -2f, 0.9f, -2f, 2f)
                    verticalLineToRelative(10f)
                    curveToRelative(0f, 1.1f, 0.9f, 2f, 2f, 2f)
                    horizontalLineToRelative(16f)
                    curveToRelative(1.1f, 0f, 2f, -0.9f, 2f, -2f)
                    verticalLineToRelative(-10f)
                    curveToRelative(0f, -1.1f, -0.9f, -2f, -2f, -2f)
                    close()

                    moveTo(12f, 17f)
                    curveToRelative(-2.76f, 0f, -5f, -2.24f, -5f, -5f)
                    reflectiveCurveToRelative(2.24f, -5f, 5f, -5f)
                    reflectiveCurveToRelative(5f, 2.24f, 5f, 5f)
                    reflectiveCurveToRelative(-2.24f, 5f, -5f, 5f)
                    close()

                    moveTo(12f, 9f)
                    arcToRelative(3f, 3f, 0f, true, false, 0f, 6f)
                    arcToRelative(3f, 3f, 0f, false, false, 0f, -6f)
                    close()
                }
            }.build()
            return _camera!!
        }
    private var _camera: ImageVector? = null


    // INSTRUCTIONS TAB
    val InstructionsTab: ImageVector
        get() {
            if (_instructions != null) return _instructions!!
            _instructions = ImageVector.Builder(
                name = "InstructionsTab",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    fill = SolidColor(Color(0xFF4B2C20)),
                    pathFillType = PathFillType.NonZero
                ) {
                    moveTo(3f, 6f)
                    horizontalLineTo(21f)
                    verticalLineTo(8f)
                    horizontalLineTo(3f)
                    close()

                    moveTo(3f, 11f)
                    horizontalLineTo(21f)
                    verticalLineTo(13f)
                    horizontalLineTo(3f)
                    close()

                    moveTo(3f, 16f)
                    horizontalLineTo(21f)
                    verticalLineTo(18f)
                    horizontalLineTo(3f)
                    close()
                }
            }.build()
            return _instructions!!
        }
    private var _instructions: ImageVector? = null


    // SETTINGS TAB (built-in Material Icon)
    val SettingsTab: ImageVector = Icons.Filled.Settings
}
