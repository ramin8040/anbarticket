package com.example.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Custom Iconsax-style (iconsax.io) rounded geometric vector icons (24x24 grid,
 * smooth rounded caps/joins, signature Iconsax curved squircles and isometric curves).
 */
object IconsaxVectors {

    val Warehouse: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxWarehouse",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // Outer warehouse building roof & walls (Iconsax buildings-2 / house-2 style)
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2f, 22f)
                lineTo(22f, 22f)
                moveTo(3.5f, 22f)
                lineTo(3.5f, 9.8f)
                curveTo(3.5f, 8.7f, 4.1f, 7.7f, 5.1f, 7.2f)
                lineTo(10.6f, 4.2f)
                curveTo(11.5f, 3.7f, 12.5f, 3.7f, 13.4f, 4.2f)
                lineTo(18.9f, 7.2f)
                curveTo(19.9f, 7.7f, 20.5f, 8.7f, 20.5f, 9.8f)
                lineTo(20.5f, 22f)
            }
            // Cargo bay door & top vent window
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8.5f, 22f)
                lineTo(8.5f, 15.5f)
                curveTo(8.5f, 14.4f, 9.4f, 13.5f, 10.5f, 13.5f)
                lineTo(13.5f, 13.5f)
                curveTo(14.6f, 13.5f, 15.5f, 14.4f, 15.5f, 15.5f)
                lineTo(15.5f, 22f)
                moveTo(8.5f, 17.8f)
                lineTo(15.5f, 17.8f)
                moveTo(10f, 9.5f)
                lineTo(14f, 9.5f)
            }
        }.build()
    }

    val Map1: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxMap1",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2.5f, 7.2f)
                lineTo(2.5f, 17.5f)
                curveTo(2.5f, 19.4f, 3.9f, 20.2f, 5.5f, 19.3f)
                lineTo(9f, 17.3f)
                lineTo(15f, 20.3f)
                lineTo(18.5f, 18.3f)
                curveTo(20.1f, 17.4f, 21.5f, 15.6f, 21.5f, 13.8f)
                lineTo(21.5f, 6.5f)
                curveTo(21.5f, 4.6f, 20.1f, 3.8f, 18.5f, 4.7f)
                lineTo(15f, 6.7f)
                lineTo(9f, 3.7f)
                lineTo(5.5f, 5.7f)
                curveTo(3.9f, 6.6f, 2.5f, 5.4f, 2.5f, 7.2f)
                close()
                moveTo(9f, 4f)
                lineTo(9f, 17f)
                moveTo(15f, 6.8f)
                lineTo(15f, 20f)
            }
        }.build()
    }

    val SearchStatus: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxSearchStatus",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Magnifying circle
                moveTo(11f, 3f)
                curveTo(15.42f, 3f, 19f, 6.58f, 19f, 11f)
                curveTo(19f, 15.42f, 15.42f, 19f, 11f, 19f)
                curveTo(6.58f, 19f, 3f, 15.42f, 3f, 11f)
                curveTo(3f, 6.58f, 6.58f, 3f, 11f, 3f)
                close()
                // Handle
                moveTo(17.2f, 17.2f)
                lineTo(21f, 21f)
                // Inner status lines (Iconsax search-status)
                moveTo(8f, 9.5f)
                lineTo(14f, 9.5f)
                moveTo(8f, 12.8f)
                lineTo(11.5f, 12.8f)
            }
        }.build()
    }

    val ChartSquare: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxChartSquare",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // Iconsax squircle outer frame
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 22f)
                lineTo(15f, 22f)
                curveTo(20f, 22f, 22f, 20f, 22f, 15f)
                lineTo(22f, 9f)
                curveTo(22f, 4f, 20f, 2f, 15f, 2f)
                lineTo(9f, 2f)
                curveTo(4f, 2f, 2f, 4f, 2f, 9f)
                lineTo(2f, 15f)
                curveTo(2f, 20f, 4f, 22f, 9f, 22f)
                close()
                // Chart bars
                moveTo(7.5f, 16.5f)
                lineTo(7.5f, 13f)
                moveTo(12f, 16.5f)
                lineTo(12f, 8f)
                moveTo(16.5f, 16.5f)
                lineTo(16.5f, 10.8f)
            }
        }.build()
    }

    val Box3D: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxBox3D",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            // Iconsax box-1 isometric cube
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3.17f, 7.44f)
                lineTo(12f, 12.55f)
                lineTo(20.77f, 7.47f)
                moveTo(12f, 21.61f)
                lineTo(12f, 12.54f)
                moveTo(9.93f, 2.48f)
                lineTo(4.59f, 5.45f)
                curveTo(3.38f, 6.12f, 2.39f, 7.8f, 2.39f, 9.18f)
                lineTo(2.39f, 14.83f)
                curveTo(2.39f, 16.21f, 3.38f, 17.89f, 4.59f, 18.56f)
                lineTo(9.93f, 21.53f)
                curveTo(11.07f, 22.16f, 12.94f, 22.16f, 14.08f, 21.53f)
                lineTo(19.42f, 18.56f)
                curveTo(20.63f, 17.89f, 21.62f, 16.21f, 21.62f, 14.83f)
                lineTo(21.62f, 9.18f)
                curveTo(21.62f, 7.8f, 20.63f, 6.12f, 19.42f, 5.45f)
                lineTo(14.08f, 2.48f)
                curveTo(12.93f, 1.84f, 11.07f, 1.84f, 9.93f, 2.48f)
                close()
                // Tape line across top
                moveTo(17f, 13.24f)
                lineTo(17f, 9.58f)
                lineTo(7.51f, 4.1f)
            }
        }.build()
    }

    val RowVertical: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxRowVertical",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Top rounded rack
                moveTo(19.9f, 10f)
                lineTo(4.1f, 10f)
                curveTo(2.6f, 10f, 2f, 9.36f, 2f, 7.77f)
                lineTo(2f, 5.23f)
                curveTo(2f, 3.64f, 2.6f, 3f, 4.1f, 3f)
                lineTo(19.9f, 3f)
                curveTo(21.4f, 3f, 22f, 3.64f, 22f, 5.23f)
                lineTo(22f, 7.77f)
                curveTo(22f, 9.36f, 21.4f, 10f, 19.9f, 10f)
                close()
                // Bottom rounded rack
                moveTo(19.9f, 21f)
                lineTo(4.1f, 21f)
                curveTo(2.6f, 21f, 2f, 20.36f, 2f, 18.77f)
                lineTo(2f, 16.23f)
                curveTo(2f, 14.64f, 2.6f, 14f, 4.1f, 14f)
                lineTo(19.9f, 14f)
                curveTo(21.4f, 14f, 22f, 14.64f, 22f, 16.23f)
                lineTo(22f, 18.77f)
                curveTo(22f, 20.36f, 21.4f, 21f, 19.9f, 21f)
                close()
            }
        }.build()
    }

    val Layer: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxLayer",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(13.01f, 2.92f)
                lineTo(18.91f, 5.54f)
                curveTo(20.61f, 6.29f, 20.61f, 7.53f, 18.91f, 8.28f)
                lineTo(13.01f, 10.9f)
                curveTo(12.34f, 11.2f, 11.24f, 11.2f, 10.57f, 10.9f)
                lineTo(4.67f, 8.28f)
                curveTo(2.97f, 7.53f, 2.97f, 6.29f, 4.67f, 5.54f)
                lineTo(10.57f, 2.92f)
                curveTo(11.24f, 2.62f, 12.34f, 2.62f, 13.01f, 2.92f)
                close()
                moveTo(3f, 11.5f)
                curveTo(3f, 12.34f, 3.63f, 13.31f, 4.4f, 13.65f)
                lineTo(11.19f, 16.67f)
                curveTo(11.71f, 16.9f, 12.3f, 16.9f, 12.81f, 16.67f)
                lineTo(19.6f, 13.65f)
                curveTo(20.37f, 13.31f, 21f, 12.34f, 21f, 11.5f)
                moveTo(3f, 16.5f)
                curveTo(3f, 17.43f, 3.55f, 18.27f, 4.4f, 18.65f)
                lineTo(11.19f, 21.67f)
                curveTo(11.71f, 21.9f, 12.3f, 21.9f, 12.81f, 21.67f)
                lineTo(19.6f, 18.65f)
                curveTo(20.45f, 18.27f, 21f, 17.43f, 21f, 16.5f)
            }
        }.build()
    }

    val Camera: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxCamera",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6.76f, 22f)
                lineTo(17.24f, 22f)
                curveTo(20f, 22f, 21.1f, 20.31f, 21.23f, 18.25f)
                lineTo(21.75f, 9.99f)
                curveTo(21.89f, 7.83f, 20.17f, 6f, 18f, 6f)
                curveTo(17.39f, 6f, 16.83f, 5.65f, 16.55f, 5.11f)
                lineTo(15.83f, 3.66f)
                curveTo(15.37f, 2.75f, 14.17f, 2f, 13.15f, 2f)
                lineTo(10.86f, 2f)
                curveTo(9.83f, 2f, 8.63f, 2.75f, 8.17f, 3.66f)
                lineTo(7.45f, 5.11f)
                curveTo(7.17f, 5.65f, 6.61f, 6f, 6f, 6f)
                curveTo(3.83f, 6f, 2.11f, 7.83f, 2.25f, 9.99f)
                lineTo(2.77f, 18.25f)
                curveTo(2.89f, 20.31f, 4f, 22f, 6.76f, 22f)
                close()
                moveTo(10.5f, 8f)
                lineTo(13.5f, 8f)
                moveTo(12f, 18f)
                curveTo(13.79f, 18f, 15.25f, 16.54f, 15.25f, 14.75f)
                curveTo(15.25f, 12.96f, 13.79f, 11.5f, 12f, 11.5f)
                curveTo(10.21f, 11.5f, 8.75f, 12.96f, 8.75f, 14.75f)
                curveTo(8.75f, 16.54f, 10.21f, 18f, 12f, 18f)
                close()
            }
        }.build()
    }

    val Gallery: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxGallery",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 22f)
                lineTo(15f, 22f)
                curveTo(20f, 22f, 22f, 20f, 22f, 15f)
                lineTo(22f, 9f)
                curveTo(22f, 4f, 20f, 2f, 15f, 2f)
                lineTo(9f, 2f)
                curveTo(4f, 2f, 2f, 4f, 2f, 9f)
                lineTo(2f, 15f)
                curveTo(2f, 20f, 4f, 22f, 9f, 22f)
                close()
                // Sun circle
                moveTo(9f, 10f)
                curveTo(10.1f, 10f, 11f, 9.1f, 11f, 8f)
                curveTo(11f, 6.9f, 10.1f, 6f, 9f, 6f)
                curveTo(7.9f, 6f, 7f, 6.9f, 7f, 8f)
                curveTo(7f, 9.1f, 7.9f, 10f, 9f, 10f)
                close()
                // Landscape curve
                moveTo(2.67f, 18.95f)
                lineTo(7.6f, 15.64f)
                curveTo(8.39f, 15.11f, 9.53f, 15.17f, 10.24f, 15.78f)
                lineTo(10.57f, 16.07f)
                curveTo(11.35f, 16.74f, 12.61f, 16.74f, 13.39f, 16.07f)
                lineTo(17.55f, 12.5f)
                curveTo(18.33f, 11.83f, 19.59f, 11.83f, 20.37f, 12.5f)
                lineTo(22f, 13.9f)
            }
        }.build()
    }

    val FolderOpen: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxFolderOpen",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21.67f, 14.3f)
                lineTo(21.27f, 19.3f)
                curveTo(21.12f, 20.83f, 21f, 22f, 18.29f, 22f)
                lineTo(5.71f, 22f)
                curveTo(3f, 22f, 2.88f, 20.83f, 2.73f, 19.3f)
                lineTo(2.33f, 14.3f)
                curveTo(2.25f, 13.47f, 2.51f, 12.7f, 2.98f, 12.11f)
                curveTo(3.55f, 11.42f, 4.38f, 11f, 5.41f, 11f)
                lineTo(18.59f, 11f)
                curveTo(19.62f, 11f, 20.46f, 11.42f, 21.02f, 12.11f)
                curveTo(21.49f, 12.7f, 21.75f, 13.47f, 21.67f, 14.3f)
                close()
                moveTo(3.5f, 11.43f)
                lineTo(3.5f, 6.28f)
                curveTo(3.5f, 2.88f, 4.35f, 2.03f, 7.75f, 2.03f)
                lineTo(9.02f, 2.03f)
                curveTo(10.29f, 2.03f, 10.58f, 2.41f, 11.06f, 3.05f)
                lineTo(12.33f, 4.75f)
                curveTo(12.65f, 5.17f, 12.84f, 5.43f, 13.69f, 5.43f)
                lineTo(16.24f, 5.43f)
                curveTo(19.64f, 5.43f, 20.49f, 6.28f, 20.49f, 9.68f)
                lineTo(20.49f, 11.47f)
                moveTo(9.43f, 17f)
                lineTo(14.57f, 17f)
            }
        }.build()
    }

    val CloudConnection: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxCloudConnection",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(6.37f, 9.51f)
                curveTo(2.29f, 9.8f, 2.3f, 15.71f, 6.37f, 16f)
                lineTo(16.03f, 16f)
                curveTo(17.2f, 16.01f, 18.33f, 15.57f, 19.2f, 14.78f)
                curveTo(22.06f, 12.28f, 20.53f, 7.28f, 16.76f, 6.8f)
                curveTo(15.41f, -1.34f, 3.62f, 1.75f, 6.41f, 9.51f)
                moveTo(12f, 16f)
                lineTo(12f, 19f)
                moveTo(12f, 22f)
                curveTo(12.83f, 22f, 13.5f, 21.33f, 13.5f, 20.5f)
                curveTo(13.5f, 19.67f, 12.83f, 19f, 12f, 19f)
                curveTo(11.17f, 19f, 10.5f, 19.67f, 10.5f, 20.5f)
                curveTo(10.5f, 21.33f, 11.17f, 22f, 12f, 22f)
                close()
                moveTo(18f, 20.5f)
                lineTo(13.5f, 20.5f)
                moveTo(10.5f, 20.5f)
                lineTo(6f, 20.5f)
            }
        }.build()
    }

    val Sun1: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxSun1",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 17.5f)
                curveTo(15.04f, 17.5f, 17.5f, 15.04f, 17.5f, 12f)
                curveTo(17.5f, 8.96f, 15.04f, 6.5f, 12f, 6.5f)
                curveTo(8.96f, 6.5f, 6.5f, 8.96f, 6.5f, 12f)
                curveTo(6.5f, 15.04f, 8.96f, 17.5f, 12f, 17.5f)
                close()
                moveTo(19.14f, 19.14f)
                lineTo(19.01f, 19.01f)
                moveTo(19.01f, 4.99f)
                lineTo(19.14f, 4.86f)
                moveTo(4.86f, 19.14f)
                lineTo(4.99f, 19.01f)
                moveTo(4.99f, 4.99f)
                lineTo(4.86f, 4.86f)
                moveTo(12f, 2.08f)
                lineTo(12f, 3f)
                moveTo(12f, 21f)
                lineTo(12f, 21.92f)
                moveTo(2.08f, 12f)
                lineTo(3f, 12f)
                moveTo(21f, 12f)
                lineTo(21.92f, 12f)
            }
        }.build()
    }

    val Moon: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxMoon",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(2.03f, 12.42f)
                curveTo(2.39f, 17.57f, 6.76f, 21.76f, 11.99f, 21.99f)
                curveTo(15.68f, 22.15f, 18.98f, 20.43f, 20.96f, 17.72f)
                curveTo(21.78f, 16.61f, 21.34f, 15.87f, 19.97f, 16.12f)
                curveTo(19.3f, 16.24f, 18.61f, 16.29f, 17.89f, 16.26f)
                curveTo(13f, 16.06f, 9f, 11.97f, 8.98f, 7.14f)
                curveTo(8.97f, 5.84f, 9.24f, 4.61f, 9.73f, 3.49f)
                curveTo(10.27f, 2.25f, 9.62f, 1.66f, 8.37f, 2.19f)
                curveTo(4.41f, 3.86f, 1.7f, 7.85f, 2.03f, 12.42f)
                close()
            }
        }.build()
    }

    val ArrowSwapHorizontal: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxArrowSwapHorizontal",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(20.5f, 14.99f)
                lineTo(15.49f, 20.01f)
                moveTo(3.5f, 14.99f)
                lineTo(20.5f, 14.99f)
                moveTo(3.5f, 9.01f)
                lineTo(8.51f, 3.99f)
                moveTo(20.5f, 9.01f)
                lineTo(3.5f, 9.01f)
            }
        }.build()
    }

    val RefreshSquare: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxRefreshSquare",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(9f, 22f)
                lineTo(15f, 22f)
                curveTo(20f, 22f, 22f, 20f, 22f, 15f)
                lineTo(22f, 9f)
                curveTo(22f, 4f, 20f, 2f, 15f, 2f)
                lineTo(9f, 2f)
                curveTo(4f, 2f, 2f, 4f, 2f, 9f)
                lineTo(2f, 15f)
                curveTo(2f, 20f, 4f, 22f, 9f, 22f)
                close()
                moveTo(17.5f, 12f)
                curveTo(17.5f, 15.04f, 15.04f, 17.5f, 12f, 17.5f)
                curveTo(8.96f, 17.5f, 7.11f, 14.44f, 7.11f, 14.44f)
                moveTo(7.11f, 14.44f)
                lineTo(9.59f, 14.44f)
                moveTo(7.11f, 14.44f)
                lineTo(7.11f, 17.19f)
                moveTo(6.5f, 12f)
                curveTo(6.5f, 8.96f, 8.94f, 6.5f, 12f, 6.5f)
                curveTo(15.67f, 6.5f, 17.5f, 9.56f, 17.5f, 9.56f)
                moveTo(17.5f, 9.56f)
                lineTo(17.5f, 6.81f)
                moveTo(17.5f, 9.56f)
                lineTo(15.06f, 9.56f)
            }
        }.build()
    }

    val Edit2: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxEdit2",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(13.26f, 3.6f)
                lineTo(5.05f, 12.29f)
                curveTo(4.74f, 12.62f, 4.44f, 13.27f, 4.38f, 13.72f)
                lineTo(4.01f, 16.96f)
                curveTo(3.88f, 18.13f, 4.72f, 18.93f, 5.88f, 18.73f)
                lineTo(9.1f, 18.18f)
                curveTo(9.55f, 18.1f, 10.18f, 17.77f, 10.49f, 17.43f)
                lineTo(18.7f, 8.74f)
                curveTo(20.12f, 7.24f, 20.76f, 5.53f, 18.55f, 3.44f)
                curveTo(16.35f, 1.37f, 14.68f, 2.1f, 13.26f, 3.6f)
                close()
                moveTo(11.89f, 5.05f)
                curveTo(12.32f, 7.81f, 14.56f, 9.92f, 17.34f, 10.2f)
                moveTo(3f, 22f)
                lineTo(21f, 22f)
            }
        }.build()
    }

    val Trash: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxTrash",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(21f, 5.98f)
                curveTo(17.67f, 5.65f, 14.32f, 5.48f, 10.98f, 5.48f)
                curveTo(9f, 5.48f, 7.02f, 5.58f, 5.04f, 5.78f)
                lineTo(3f, 5.98f)
                moveTo(8.5f, 4.97f)
                lineTo(8.72f, 3.66f)
                curveTo(8.88f, 2.71f, 9f, 2f, 10.69f, 2f)
                lineTo(13.31f, 2f)
                curveTo(15f, 2f, 15.13f, 2.75f, 15.28f, 3.67f)
                lineTo(15.5f, 4.97f)
                moveTo(18.85f, 9.14f)
                lineTo(18.2f, 19.21f)
                curveTo(18.09f, 20.78f, 18f, 22f, 15.21f, 22f)
                lineTo(8.79f, 22f)
                curveTo(6f, 22f, 5.91f, 20.78f, 5.8f, 19.21f)
                lineTo(5.15f, 9.14f)
                moveTo(10.33f, 16.5f)
                lineTo(13.66f, 16.5f)
                moveTo(9.5f, 12.5f)
                lineTo(14.5f, 12.5f)
            }
        }.build()
    }

    val Calendar1: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxCalendar1",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8f, 2f)
                lineTo(8f, 5f)
                moveTo(16f, 2f)
                lineTo(16f, 5f)
                moveTo(3.5f, 9.09f)
                lineTo(20.5f, 9.09f)
                moveTo(21f, 8.5f)
                lineTo(21f, 17f)
                curveTo(21f, 20f, 19.5f, 22f, 16f, 22f)
                lineTo(8f, 22f)
                curveTo(4.5f, 22f, 3f, 20f, 3f, 17f)
                lineTo(3f, 8.5f)
                curveTo(3f, 5.5f, 4.5f, 3.5f, 8f, 3.5f)
                lineTo(16f, 3.5f)
                curveTo(19.5f, 3.5f, 21f, 5.5f, 21f, 8.5f)
                close()
                moveTo(11.99f, 13.7f)
                lineTo(12.01f, 13.7f)
                moveTo(8.29f, 13.7f)
                lineTo(8.31f, 13.7f)
                moveTo(8.29f, 16.7f)
                lineTo(8.31f, 16.7f)
            }
        }.build()
    }

    val Eye: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxEye",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15.58f, 12f)
                curveTo(15.58f, 13.98f, 13.98f, 15.58f, 12f, 15.58f)
                curveTo(10.02f, 15.58f, 8.42f, 13.98f, 8.42f, 12f)
                curveTo(8.42f, 10.02f, 10.02f, 8.42f, 12f, 8.42f)
                curveTo(13.98f, 8.42f, 15.58f, 10.02f, 15.58f, 12f)
                close()
                moveTo(12f, 20.27f)
                curveTo(15.53f, 20.27f, 18.82f, 18.19f, 21.11f, 14.59f)
                curveTo(22.01f, 13.18f, 22.01f, 10.81f, 21.11f, 9.4f)
                curveTo(18.82f, 5.8f, 15.53f, 3.72f, 12f, 3.72f)
                curveTo(8.47f, 3.72f, 5.18f, 5.8f, 2.89f, 9.4f)
                curveTo(1.99f, 10.81f, 1.99f, 13.18f, 2.89f, 14.59f)
                curveTo(5.18f, 18.19f, 8.47f, 20.27f, 12f, 20.27f)
                close()
            }
        }.build()
    }

    val ArchiveBox: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxArchiveBox",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(19.5f, 10.22f)
                lineTo(19.5f, 19f)
                curveTo(19.5f, 21f, 19f, 22f, 16.5f, 22f)
                lineTo(7.5f, 22f)
                curveTo(5f, 22f, 4.5f, 21f, 4.5f, 19f)
                lineTo(4.5f, 10.22f)
                moveTo(5f, 2f)
                lineTo(19f, 2f)
                curveTo(21f, 2f, 22f, 3f, 22f, 5f)
                lineTo(22f, 7f)
                curveTo(22f, 9f, 21f, 10f, 19f, 10f)
                lineTo(5f, 10f)
                curveTo(3f, 10f, 2f, 9f, 2f, 7f)
                lineTo(2f, 5f)
                curveTo(2f, 3f, 3f, 2f, 5f, 2f)
                close()
                moveTo(10.18f, 14f)
                lineTo(13.82f, 14f)
            }
        }.build()
    }

    val Share: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxShare",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Top-right node
                moveTo(18f, 8.2f)
                curveTo(19.55f, 8.2f, 20.8f, 6.95f, 20.8f, 5.4f)
                curveTo(20.8f, 3.85f, 19.55f, 2.6f, 18f, 2.6f)
                curveTo(16.45f, 2.6f, 15.2f, 3.85f, 15.2f, 5.4f)
                curveTo(15.2f, 6.95f, 16.45f, 8.2f, 18f, 8.2f)
                close()
                // Middle-left node
                moveTo(6f, 14.8f)
                curveTo(7.55f, 14.8f, 8.8f, 13.55f, 8.8f, 12f)
                curveTo(8.8f, 10.45f, 7.55f, 9.2f, 6f, 9.2f)
                curveTo(4.45f, 9.2f, 3.2f, 10.45f, 3.2f, 12f)
                curveTo(3.2f, 13.55f, 4.45f, 14.8f, 6f, 14.8f)
                close()
                // Bottom-right node
                moveTo(18f, 21.4f)
                curveTo(19.55f, 21.4f, 20.8f, 20.15f, 20.8f, 18.6f)
                curveTo(20.8f, 17.05f, 19.55f, 15.8f, 18f, 15.8f)
                curveTo(16.45f, 15.8f, 15.2f, 17.05f, 15.2f, 18.6f)
                curveTo(15.2f, 20.15f, 16.45f, 21.4f, 18f, 21.4f)
                close()
                // Connecting lines
                moveTo(8.5f, 10.6f)
                lineTo(15.5f, 6.8f)
                moveTo(8.5f, 13.4f)
                lineTo(15.5f, 17.2f)
            }
        }.build()
    }

    val Sort: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxSort",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(3f, 7f)
                lineTo(21f, 7f)
                moveTo(6f, 12f)
                lineTo(18f, 12f)
                moveTo(10f, 17f)
                lineTo(14f, 17f)
            }
        }.build()
    }

    val Element3: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxElement3",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                // Top-right tile
                moveTo(22f, 8.52f)
                lineTo(22f, 3.98f)
                curveTo(22f, 2.57f, 21.36f, 2f, 19.77f, 2f)
                lineTo(15.73f, 2f)
                curveTo(14.14f, 2f, 13.5f, 2.57f, 13.5f, 3.98f)
                lineTo(13.5f, 8.51f)
                curveTo(13.5f, 9.93f, 14.14f, 10.49f, 15.73f, 10.49f)
                lineTo(19.77f, 10.49f)
                curveTo(21.36f, 10.5f, 22f, 9.93f, 22f, 8.52f)
                close()
                // Bottom-right tile
                moveTo(22f, 19.77f)
                lineTo(22f, 15.73f)
                curveTo(22f, 14.14f, 21.36f, 13.5f, 19.77f, 13.5f)
                lineTo(15.73f, 13.5f)
                curveTo(14.14f, 13.5f, 13.5f, 14.14f, 13.5f, 15.73f)
                lineTo(13.5f, 19.77f)
                curveTo(13.5f, 21.36f, 14.14f, 22f, 15.73f, 22f)
                lineTo(19.77f, 22f)
                curveTo(21.36f, 22f, 22f, 21.36f, 22f, 19.77f)
                close()
                // Top-left tile
                moveTo(10.5f, 8.52f)
                lineTo(10.5f, 3.98f)
                curveTo(10.5f, 2.57f, 9.86f, 2f, 8.27f, 2f)
                lineTo(4.23f, 2f)
                curveTo(2.64f, 2f, 2f, 2.57f, 2f, 3.98f)
                lineTo(2f, 8.51f)
                curveTo(2f, 9.93f, 2.64f, 10.49f, 4.23f, 10.49f)
                lineTo(8.27f, 10.49f)
                curveTo(9.86f, 10.5f, 10.5f, 9.93f, 10.5f, 8.52f)
                close()
                // Bottom-left tile
                moveTo(10.5f, 19.77f)
                lineTo(10.5f, 15.73f)
                curveTo(10.5f, 14.14f, 9.86f, 13.5f, 8.27f, 13.5f)
                lineTo(4.23f, 13.5f)
                curveTo(2.64f, 13.5f, 2f, 14.14f, 2f, 15.73f)
                lineTo(2f, 19.77f)
                curveTo(2f, 21.36f, 2.64f, 22f, 4.23f, 22f)
                lineTo(8.27f, 22f)
                curveTo(9.86f, 22f, 10.5f, 21.36f, 10.5f, 19.77f)
                close()
            }
        }.build()
    }

    val TickCircle: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxTickCircle",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(12f, 22f)
                curveTo(17.5f, 22f, 22f, 17.5f, 22f, 12f)
                curveTo(22f, 6.5f, 17.5f, 2f, 12f, 2f)
                curveTo(6.5f, 2f, 2f, 6.5f, 2f, 12f)
                curveTo(2f, 17.5f, 6.5f, 22f, 12f, 22f)
                close()
                moveTo(7.75f, 12f)
                lineTo(10.58f, 14.83f)
                lineTo(16.25f, 9.17f)
            }
        }.build()
    }

    val ArrowRight2: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxArrowRight2",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(8.91f, 19.92f)
                lineTo(15.43f, 13.4f)
                curveTo(16.2f, 12.63f, 16.2f, 11.37f, 15.43f, 10.6f)
                lineTo(8.91f, 4.08f)
            }
        }.build()
    }

    val ArrowLeft2: ImageVector by lazy {
        ImageVector.Builder(
            name = "IconsaxArrowLeft2",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).apply {
            path(
                fill = SolidColor(Color.Transparent),
                stroke = SolidColor(Color.White),
                strokeLineWidth = 2.1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(15f, 19.92f)
                lineTo(8.48f, 13.4f)
                curveTo(7.71f, 12.63f, 7.71f, 11.37f, 8.48f, 10.6f)
                lineTo(15f, 4.08f)
            }
        }.build()
    }
}

