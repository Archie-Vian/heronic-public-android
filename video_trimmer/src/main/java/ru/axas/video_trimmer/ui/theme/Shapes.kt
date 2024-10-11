package ru.axas.video_trimmer.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object HeronicShapes {
    private val smallShapeSize: Dp = 6.dp
    private val mapControlsShapeSize: Dp = 15.dp
    private val mediumShapeSize: Dp = 20.dp
    private val largeShapeSize: Dp = 40.dp

    val Shapes = ShapeScheme(
        smallTop = RoundedCornerShape(
            topStart = smallShapeSize,
            topEnd = smallShapeSize
        ),
        smallAll = RoundedCornerShape(smallShapeSize),
        smallRight = RoundedCornerShape(
            topEnd = smallShapeSize,
            bottomEnd = smallShapeSize
        ),
        mediumTop = RoundedCornerShape(
            topStart = mediumShapeSize,
            topEnd = mediumShapeSize
        ),
        mediumBottom = RoundedCornerShape(
            bottomStart = mediumShapeSize,
            bottomEnd = mediumShapeSize
        ),
        mediumAll = RoundedCornerShape(mediumShapeSize),
        mediumLeft = RoundedCornerShape(
            topStart = mediumShapeSize,
            bottomStart = mediumShapeSize
        ),
        mediumRight = RoundedCornerShape(
            topEnd = mediumShapeSize,
            bottomEnd = mediumShapeSize
        ),
        largeAll = RoundedCornerShape(largeShapeSize),
        mapControlsAll = RoundedCornerShape(mapControlsShapeSize)
    )
}