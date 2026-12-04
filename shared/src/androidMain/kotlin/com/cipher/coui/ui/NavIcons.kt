package com.cipher.coui.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object NavIcons {
    val HomeOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "NavHomeOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3.5f, 10.5f)
                lineTo(12f, 3.5f)
                lineTo(20.5f, 10.5f)
                moveTo(5.5f, 9.2f)
                verticalLineTo(19.2f)
                curveTo(5.5f, 20.0f, 6.1f, 20.5f, 6.9f, 20.5f)
                horizontalLineTo(17.1f)
                curveTo(17.9f, 20.5f, 18.5f, 20.0f, 18.5f, 19.2f)
                verticalLineTo(9.2f)
                moveTo(10f, 20.5f)
                verticalLineTo(14.8f)
                curveTo(10f, 14.3f, 10.4f, 14.0f, 10.9f, 14.0f)
                horizontalLineTo(13.1f)
                curveTo(13.6f, 14.0f, 14.0f, 14.3f, 14.0f, 14.8f)
                verticalLineTo(20.5f)
            }
        }.build()
    }

    val HomeFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "NavHomeFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(12.6f, 3.1f)
                curveTo(12.25f, 2.82f, 11.75f, 2.82f, 11.4f, 3.1f)
                lineTo(3.2f, 9.7f)
                curveTo(2.75f, 10.06f, 3.0f, 10.8f, 3.58f, 10.8f)
                horizontalLineTo(5.2f)
                verticalLineTo(19.2f)
                curveTo(5.2f, 20.2f, 6.0f, 21.0f, 7.0f, 21.0f)
                horizontalLineTo(10.0f)
                verticalLineTo(15.2f)
                curveTo(10.0f, 14.65f, 10.45f, 14.2f, 11.0f, 14.2f)
                horizontalLineTo(13.0f)
                curveTo(13.55f, 14.2f, 14.0f, 14.65f, 14.0f, 15.2f)
                verticalLineTo(21.0f)
                horizontalLineTo(17.0f)
                curveTo(18.0f, 21.0f, 18.8f, 20.2f, 18.8f, 19.2f)
                verticalLineTo(10.8f)
                horizontalLineTo(20.42f)
                curveTo(21.0f, 10.8f, 21.25f, 10.06f, 20.8f, 9.7f)
                close()
            }
        }.build()
    }

    val GenerateOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "NavGenerateOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 3f)
                lineTo(4.5f, 6.2f)
                verticalLineTo(11.6f)
                curveTo(4.5f, 16.4f, 7.7f, 20.2f, 12f, 21.5f)
                curveTo(16.3f, 20.2f, 19.5f, 16.4f, 19.5f, 11.6f)
                verticalLineTo(6.2f)
                close()
                moveTo(12f, 9.2f)
                verticalLineTo(14.8f)
                moveTo(9.2f, 12f)
                horizontalLineTo(14.8f)
            }
        }.build()
    }

    val GenerateFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "NavGenerateFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(12f, 2.8f)
                lineTo(4.3f, 6.1f)
                verticalLineTo(11.6f)
                curveTo(4.3f, 16.6f, 7.6f, 20.5f, 12f, 21.8f)
                curveTo(16.4f, 20.5f, 19.7f, 16.6f, 19.7f, 11.6f)
                verticalLineTo(6.1f)
                close()
                moveTo(11.1f, 8.8f)
                curveTo(11.1f, 8.3f, 11.5f, 7.9f, 12f, 7.9f)
                curveTo(12.5f, 7.9f, 12.9f, 8.3f, 12.9f, 8.8f)
                verticalLineTo(11.1f)
                horizontalLineTo(15.2f)
                curveTo(15.7f, 11.1f, 16.1f, 11.5f, 16.1f, 12f)
                curveTo(16.1f, 12.5f, 15.7f, 12.9f, 15.2f, 12.9f)
                horizontalLineTo(12.9f)
                verticalLineTo(15.2f)
                curveTo(12.9f, 15.7f, 12.5f, 16.1f, 12f, 16.1f)
                curveTo(11.5f, 16.1f, 11.1f, 15.7f, 11.1f, 15.2f)
                verticalLineTo(12.9f)
                horizontalLineTo(8.8f)
                curveTo(8.3f, 12.9f, 7.9f, 12.5f, 7.9f, 12f)
                curveTo(7.9f, 11.5f, 8.3f, 11.1f, 8.8f, 11.1f)
                horizontalLineTo(11.1f)
                close()
            }
        }.build()
    }

    val SettingsFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "NavSettingsFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(8.37f, 5.71f)
                curveTo(9.34f, 5.15f, 9.91f, 4.30f, 10.07f, 3.15f)
                curveTo(10.24f, 2.01f, 10.88f, 1.43f, 12.00f, 1.43f)
                curveTo(13.12f, 1.43f, 13.76f, 2.01f, 13.93f, 3.15f)
                curveTo(14.09f, 4.30f, 14.66f, 5.15f, 15.63f, 5.71f)
                curveTo(16.60f, 6.27f, 17.62f, 6.34f, 18.70f, 5.91f)
                curveTo(19.78f, 5.48f, 20.59f, 5.75f, 21.15f, 6.72f)
                curveTo(21.71f, 7.68f, 21.53f, 8.53f, 20.62f, 9.24f)
                curveTo(19.71f, 9.96f, 19.26f, 10.88f, 19.26f, 12.00f)
                curveTo(19.26f, 13.12f, 19.71f, 14.04f, 20.62f, 14.76f)
                curveTo(21.53f, 15.47f, 21.71f, 16.32f, 21.15f, 17.28f)
                curveTo(20.59f, 18.25f, 19.78f, 18.52f, 18.70f, 18.09f)
                curveTo(17.62f, 17.66f, 16.60f, 17.73f, 15.63f, 18.29f)
                curveTo(14.66f, 18.85f, 14.09f, 19.70f, 13.93f, 20.85f)
                curveTo(13.76f, 21.99f, 13.12f, 22.57f, 12.00f, 22.57f)
                curveTo(10.88f, 22.57f, 10.24f, 21.99f, 10.07f, 20.85f)
                curveTo(9.91f, 19.70f, 9.34f, 18.85f, 8.37f, 18.29f)
                curveTo(7.40f, 17.73f, 6.38f, 17.66f, 5.30f, 18.09f)
                curveTo(4.22f, 18.52f, 3.41f, 18.25f, 2.85f, 17.28f)
                curveTo(2.29f, 16.32f, 2.47f, 15.47f, 3.38f, 14.76f)
                curveTo(4.29f, 14.04f, 4.74f, 13.12f, 4.74f, 12.00f)
                curveTo(4.74f, 10.88f, 4.29f, 9.96f, 3.38f, 9.24f)
                curveTo(2.47f, 8.53f, 2.29f, 7.68f, 2.85f, 6.72f)
                curveTo(3.41f, 5.75f, 4.22f, 5.48f, 5.30f, 5.91f)
                curveTo(6.38f, 6.34f, 7.40f, 6.27f, 8.37f, 5.71f)
                close()
                moveTo(15.55f, 12.00f)
                curveTo(15.55f, 10.04f, 13.96f, 8.45f, 12.00f, 8.45f)
                curveTo(10.04f, 8.45f, 8.45f, 10.04f, 8.45f, 12.00f)
                curveTo(8.45f, 13.96f, 10.04f, 15.55f, 12.00f, 15.55f)
                curveTo(13.96f, 15.55f, 15.55f, 13.96f, 15.55f, 12.00f)
                close()
            }
        }.build()
    }

    val SelectAllOutlined: ImageVector by lazy {
        ImageVector.Builder(
            name = "SelectAllOutlined",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(5.5f, 4.0f)
                horizontalLineTo(18.5f)
                curveTo(19.33f, 4.0f, 20.0f, 4.67f, 20.0f, 5.5f)
                verticalLineTo(18.5f)
                curveTo(20.0f, 19.33f, 19.33f, 20.0f, 18.5f, 20.0f)
                horizontalLineTo(5.5f)
                curveTo(4.67f, 20.0f, 4.0f, 19.33f, 4.0f, 18.5f)
                verticalLineTo(5.5f)
                curveTo(4.0f, 4.67f, 4.67f, 4.0f, 5.5f, 4.0f)
                close()
                moveTo(8.2f, 12.2f)
                lineTo(10.8f, 14.8f)
                lineTo(15.8f, 9.4f)
            }
        }.build()
    }

    val SelectAllFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "SelectAllFilled",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Black),
                pathFillType = PathFillType.EvenOdd,
            ) {
                moveTo(5.5f, 3.2f)
                horizontalLineTo(18.5f)
                curveTo(19.77f, 3.2f, 20.8f, 4.23f, 20.8f, 5.5f)
                verticalLineTo(18.5f)
                curveTo(20.8f, 19.77f, 19.77f, 20.8f, 18.5f, 20.8f)
                horizontalLineTo(5.5f)
                curveTo(4.23f, 20.8f, 3.2f, 19.77f, 3.2f, 18.5f)
                verticalLineTo(5.5f)
                curveTo(3.2f, 4.23f, 4.23f, 3.2f, 5.5f, 3.2f)
                close()
                moveTo(16.55f, 8.75f)
                curveTo(16.92f, 9.12f, 16.92f, 9.72f, 16.55f, 10.09f)
                lineTo(11.45f, 15.19f)
                curveTo(11.08f, 15.56f, 10.48f, 15.56f, 10.11f, 15.19f)
                lineTo(7.45f, 12.53f)
                curveTo(7.08f, 12.16f, 7.08f, 11.56f, 7.45f, 11.19f)
                curveTo(7.82f, 10.82f, 8.42f, 10.82f, 8.79f, 11.19f)
                lineTo(10.78f, 13.18f)
                lineTo(15.21f, 8.75f)
                curveTo(15.58f, 8.38f, 16.18f, 8.38f, 16.55f, 8.75f)
                close()
            }
        }.build()
    }
}
