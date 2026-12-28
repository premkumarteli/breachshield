package com.osint.breachshield.gateway.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.osint.breachshield.gateway.ui.theme.LocalSemanticColors

/**
 * 6-cell segmented OTP code input backed by a single BasicTextField so clipboard paste,
 * SMS autofill, and backspace work seamlessly without focus-hopping glitches.
 */
@Composable
fun OtpCodeInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    onComplete: (() -> Unit)? = null
) {
    val semantic = LocalSemanticColors.current
    val sanitized = value.filter { it.isDigit() }.take(length)

    BasicTextField(
        value = sanitized,
        onValueChange = { raw ->
            val next = raw.filter { it.isDigit() }.take(length)
            onValueChange(next)
            if (next.length == length) {
                onComplete?.invoke()
            }
        },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.NumberPassword,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(
            onDone = {
                if (sanitized.length == length) {
                    onComplete?.invoke()
                }
            }
        ),
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                for (index in 0 until length) {
                    val char = sanitized.getOrNull(index)
                    val isActive = index == sanitized.length.coerceAtMost(length - 1) && sanitized.length < length
                    val isFilled = char != null

                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isActive -> MaterialTheme.colorScheme.primary
                            isFilled -> semantic.success.copy(alpha = 0.65f)
                            else -> semantic.hairline
                        },
                        label = "otpCellBorder"
                    )
                    val borderWidth by animateDpAsState(
                        targetValue = if (isActive) 1.6.dp else 1.dp,
                        label = "otpCellBorderWidth"
                    )
                    val scale by animateFloatAsState(
                        targetValue = if (isFilled) 1.03f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "otpCellScale"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .scale(scale)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isFilled) MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
                                else semantic.subtleFill
                            )
                            .border(borderWidth, borderColor, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char?.toString() ?: if (isActive) "•" else "",
                            color = if (isFilled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    )
}
