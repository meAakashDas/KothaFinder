package com.example.kothafinder.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion

@Composable
fun KothaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: ImageVector? = null,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = 1,
    keyboardType: KeyboardType = KeyboardType.Text,
    errorText: String? = null,
    enabled: Boolean = true
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val semantics = kothaSemanticColors()
    val reducedMotion = rememberReducedMotion()
    val performHaptic = rememberHapticPerformer()

    val hasError = !errorText.isNullOrBlank()
    val effectiveMinLines = if (singleLine) 1 else minLines
    val effectiveMaxLines = if (singleLine) 1 else maxOf(minLines, maxLines)
    val fieldShape = RoundedCornerShape(14.dp)

    val borderColor by animateColorAsState(
        targetValue = when {
            hasError -> semantics.danger
            isFocused -> MaterialTheme.colorScheme.primary
            else -> Color.Transparent
        },
        animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring(),
        label = "textFieldBorderColor"
    )

    val iconTint by animateColorAsState(
        targetValue = when {
            hasError -> semantics.danger
            isFocused -> MaterialTheme.colorScheme.primary
            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
        },
        animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring(),
        label = "textFieldIconTint"
    )

    Column(modifier = modifier) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .clip(fieldShape)
                .border(
                    width = if (hasError || isFocused) 1.5.dp else 0.dp,
                    color = borderColor,
                    shape = fieldShape
                ),
            enabled = enabled,
            interactionSource = interactionSource,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            label = {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            placeholder = if (placeholder.isNotEmpty()) {
                {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                }
            } else {
                null
            },
            leadingIcon = if (leadingIcon != null) {
                {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = label,
                        tint = iconTint
                    )
                }
            } else {
                null
            },
            trailingIcon = if (isPassword) {
                {
                    IconButton(
                        onClick = {
                            performHaptic(KothaHaptics.TAP)
                            passwordVisible = !passwordVisible
                        }
                    ) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = if (passwordVisible) {
                                "Hide password"
                            } else {
                                "Show password"
                            },
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                null
            },
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType
            ),
            singleLine = singleLine,
            minLines = effectiveMinLines,
            maxLines = effectiveMaxLines,
            isError = hasError,
            shape = fieldShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = semantics.inputSurface,
                disabledContainerColor = semantics.inputSurface.copy(alpha = 0.5f),
                errorContainerColor = semantics.dangerBg.copy(alpha = 0.4f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                errorIndicatorColor = Color.Transparent,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
                unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                errorLabelColor = semantics.danger,
                cursorColor = MaterialTheme.colorScheme.primary
            )
        )

        AnimatedVisibility(
            visible = hasError,
            enter = if (reducedMotion) {
                fadeIn(KothaMotion.reducedTween())
            } else {
                fadeIn(KothaMotion.snappySpring()) + expandVertically(KothaMotion.standardSpring())
            },
            exit = if (reducedMotion) {
                fadeOut(KothaMotion.reducedTween())
            } else {
                fadeOut(KothaMotion.snappySpring()) + shrinkVertically(KothaMotion.standardSpring())
            }
        ) {
            Text(
                text = errorText.orEmpty(),
                color = semantics.danger,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = KothaSpacing.sm, top = KothaSpacing.xs)
            )
        }
    }
}
