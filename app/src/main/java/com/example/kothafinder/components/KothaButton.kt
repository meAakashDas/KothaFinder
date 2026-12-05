package com.example.kothafinder.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion

enum class KothaButtonVariant {
    PRIMARY,
    SECONDARY,
    OUTLINED,
    DANGER
}

@Composable
fun KothaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: KothaButtonVariant = KothaButtonVariant.PRIMARY,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: ImageVector? = null
) {
    val isInteractive = enabled && !loading
    val interactionSource = remember { MutableInteractionSource() }
    val performHaptic = rememberHapticPerformer()
    val semantics = kothaSemanticColors()
    val shape = RoundedCornerShape(14.dp)

    val buttonModifier = modifier
        .defaultMinSize(minHeight = 50.dp)
        .kothaPressable(
            interactionSource = interactionSource,
            enabled = isInteractive,
            pressedScale = 0.97f
        )

    val handleClick: () -> Unit = {
        performHaptic(KothaHaptics.TAP)
        onClick()
    }

    if (variant == KothaButtonVariant.OUTLINED) {
        val contentColor = MaterialTheme.colorScheme.primary
        OutlinedButton(
            onClick = handleClick,
            modifier = buttonModifier,
            enabled = isInteractive,
            interactionSource = interactionSource,
            shape = shape,
            border = BorderStroke(
                width = 0.75.dp,
                color = if (isInteractive) {
                    MaterialTheme.colorScheme.outlineVariant
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                }
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = contentColor,
                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        ) {
            KothaButtonContent(
                text = text,
                loading = loading,
                leadingIcon = leadingIcon,
                indicatorColor = contentColor
            )
        }
        return
    }

    val containerColor = when (variant) {
        KothaButtonVariant.PRIMARY -> MaterialTheme.colorScheme.primary
        KothaButtonVariant.SECONDARY -> MaterialTheme.colorScheme.primaryContainer
        KothaButtonVariant.DANGER -> semantics.dangerBg
        KothaButtonVariant.OUTLINED -> MaterialTheme.colorScheme.surface
    }
    val contentColor = when (variant) {
        KothaButtonVariant.PRIMARY -> MaterialTheme.colorScheme.onPrimary
        KothaButtonVariant.SECONDARY -> MaterialTheme.colorScheme.primary
        KothaButtonVariant.DANGER -> semantics.danger
        KothaButtonVariant.OUTLINED -> MaterialTheme.colorScheme.primary
    }

    Button(
        onClick = handleClick,
        modifier = buttonModifier,
        enabled = isInteractive,
        interactionSource = interactionSource,
        shape = shape,
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
            disabledElevation = 0.dp
        ),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        KothaButtonContent(
            text = text,
            loading = loading,
            leadingIcon = leadingIcon,
            indicatorColor = contentColor
        )
    }
}

@Composable
private fun KothaButtonContent(
    text: String,
    loading: Boolean,
    leadingIcon: ImageVector?,
    indicatorColor: Color
) {
    val reducedMotion = rememberReducedMotion()
    AnimatedContent(
        targetState = loading,
        transitionSpec = {
            fadeIn(
                animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring()
            ) togetherWith fadeOut(
                animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring()
            )
        },
        label = "kothaButtonLoading"
    ) { isLoading ->
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.2.dp,
                color = indicatorColor
            )
        } else if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = text,
                modifier = Modifier.size(18.dp)
            )
        }
    }
    if (loading || leadingIcon != null) {
        Spacer(modifier = Modifier.width(KothaSpacing.sm))
    }
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge
    )
}
