package io.github.fun7772ei.onecompose.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.dp

/**
 * Shape tokens for OneCompose matching One UI 9's signature 26dp card/dialog/popup radius and pills.
 */
@Immutable
data class OneShapes(
    val small: CornerBasedShape = RoundedCornerShape(14.dp),
    val medium: CornerBasedShape = RoundedCornerShape(18.dp),
    val card: CornerBasedShape = RoundedCornerShape(26.dp),
    val dialog: CornerBasedShape = RoundedCornerShape(26.dp),
    val popup: CornerBasedShape = RoundedCornerShape(26.dp),
    val pill: CornerBasedShape = CircleShape,
)

internal fun OneShapes.toMaterialShapes(): Shapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = small,
    medium = medium,
    large = card,
    extraLarge = dialog,
)
