package com.metalref.app.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private const val GRINDING_WHEEL_PATH = "M2.40,13.20 a6.4,6.4 0 1,0 12.8,0 a6.4,6.4 0 1,0 -12.8,0 Z M7.00,13.20 a1.8,1.8 0 1,0 3.6,0 a1.8,1.8 0 1,0 -3.6,0 Z"

private val GRINDING_SPARKS = listOf(
    "M14.75,16.25 L19.85,11.75" to 0.62f,
    "M15.30,17.30 L20.85,16.65" to 0.58f,
    "M15.25,18.35 L19.45,20.45" to 0.55f,
    "M15.05,14.40 L17.20,10.65" to 0.52f,
)

private val GRINDING_STARS = listOf(
    "M20.65,10.05 L20.84,10.91 L21.70,11.10 L20.84,11.29 L20.65,12.15 L20.46,11.29 L19.60,11.10 L20.46,10.91 Z",
    "M21.70,15.55 L21.88,16.37 L22.70,16.55 L21.88,16.73 L21.70,17.55 L21.52,16.73 L20.70,16.55 L21.52,16.37 Z",
    "M20.20,19.87 L20.37,20.65 L21.15,20.82 L20.37,20.99 L20.20,21.77 L20.03,20.99 L19.25,20.82 L20.03,20.65 Z",
    "M17.62,9.12 L17.78,9.86 L18.52,10.02 L17.78,10.18 L17.62,10.92 L17.46,10.18 L16.72,10.02 L17.46,9.86 Z",
)

/** Иконка раздела «Шлифование»: сплошной круг с отверстием и тонкие искры со звёздочками. */
val GrindingIcon: ImageVector by lazy {
    val builder = ImageVector.Builder(
        name = "GrindingIcon",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    )
    builder.addPath(
        pathData = PathParser().parsePathString(GRINDING_WHEEL_PATH).toNodes(),
        pathFillType = PathFillType.EvenOdd,
        fill = SolidColor(Color.Black),
    )
    GRINDING_SPARKS.forEach { (d, strokeWidth) ->
        builder.addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
        )
    }
    GRINDING_STARS.forEach { d ->
        builder.addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            fill = SolidColor(Color.Black),
        )
    }
    builder.build()
}
