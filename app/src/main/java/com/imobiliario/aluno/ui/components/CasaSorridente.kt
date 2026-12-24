package com.imobiliario.aluno.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/** Casa com olhos e sorriso recortados (EvenOdd), tingida pelo Icon. */
val CasaSorridente: ImageVector by lazy {
    ImageVector.Builder(
        name = "CasaSorridente",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
        // casa
        moveTo(12f, 2f)
        lineTo(1.5f, 11f)
        lineTo(4f, 11f)
        lineTo(4f, 22f)
        lineTo(20f, 22f)
        lineTo(20f, 11f)
        lineTo(22.5f, 11f)
        close()
        // olho esquerdo
        moveTo(7.5f, 12.5f)
        arcToRelative(1.5f, 1.5f, 0f, true, true, 3f, 0f)
        arcToRelative(1.5f, 1.5f, 0f, true, true, -3f, 0f)
        close()
        // olho direito
        moveTo(13.5f, 12.5f)
        arcToRelative(1.5f, 1.5f, 0f, true, true, 3f, 0f)
        arcToRelative(1.5f, 1.5f, 0f, true, true, -3f, 0f)
        close()
        // sorriso
        moveTo(7.5f, 15.5f)
        quadTo(12f, 17.5f, 16.5f, 15.5f)
        quadTo(15.5f, 20f, 12f, 20f)
        quadTo(8.5f, 20f, 7.5f, 15.5f)
        close()
    }.build()
}
