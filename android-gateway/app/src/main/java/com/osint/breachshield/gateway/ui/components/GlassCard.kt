package com.osint.breachshield.gateway.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.osint.breachshield.gateway.ui.theme.BreachRadii
import com.osint.breachshield.gateway.ui.theme.BreachSpacing
import com.osint.breachshield.gateway.ui.theme.liquidGlass
import com.osint.breachshield.gateway.ui.theme.tactilePress

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(BreachRadii.lg),
    backgroundColor: Color = Color.Unspecified,
    borderColor: Color? = null,
    borderBrush: Brush? = null,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
    hasSheen: Boolean = true,
    useLiveBlur: Boolean = true,
    padding: PaddingValues = PaddingValues(BreachSpacing.md),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val effectiveBorderBrush = if (borderColor != null) {
        Brush.verticalGradient(
            listOf(
                borderColor.copy(alpha = 0.85f),
                borderColor.copy(alpha = 0.30f)
            )
        )
    } else {
        borderBrush
    }

    val glassModifier = modifier
        .liquidGlass(
            shape = shape,
            fillColor = backgroundColor,
            borderBrush = effectiveBorderBrush,
            borderWidth = borderWidth,
            elevation = elevation,
            hasSheen = hasSheen,
            useLiveBlur = useLiveBlur
        )
        .run {
            if (onClick != null) {
                tactilePress(onClick = onClick)
            } else {
                this
            }
        }

    Box(modifier = glassModifier) {
        Column(
            modifier = Modifier.padding(padding),
            content = content
        )
    }
}
