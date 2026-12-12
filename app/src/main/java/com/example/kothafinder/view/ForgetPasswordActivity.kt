package com.example.kothafinder.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.KothaButtonVariant
import com.example.kothafinder.components.KothaTextField
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.Validators
import com.example.kothafinder.viewmodel.UserViewModel

class ForgetPasswordActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                ForgetPasswordScreen(onBack = { finish() })
            }
        }
    }
}

@Composable
private fun ForgetPasswordScreen(onBack: () -> Unit) {
    val userVM = remember { UserViewModel(UserRepoImpl()) }
    val loading by userVM.loading.observeAsState(false)
    val semantics = kothaSemanticColors()
    val reducedMotion = rememberReducedMotion()
    val performHaptic = rememberHapticPerformer()
    val scrollState = rememberScrollState()

    var email by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var resetSentMessage by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            KothaTopBar(
                title = "Reset Password",
                scrolled = scrollState.canScrollBackward,
                onBack = onBack
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(
                    top = innerPadding.calculateTopPadding() + KothaSpacing.lg,
                    bottom = innerPadding.calculateBottomPadding() + KothaSpacing.xl,
                    start = KothaSpacing.xl,
                    end = KothaSpacing.xl
                ),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.lg)
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.LockReset,
                        contentDescription = null,
                        modifier = Modifier.size(26.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Text(
                text = "Enter your email to receive a password reset link.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            AnimatedVisibility(
                visible = !submitError.isNullOrBlank(),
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
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = semantics.dangerBg,
                    border = BorderStroke(0.5.dp, semantics.danger.copy(alpha = 0.25f))
                ) {
                    Text(
                        text = submitError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = semantics.danger,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(KothaSpacing.md)
                    )
                }
            }

            AnimatedContent(
                targetState = resetSentMessage,
                transitionSpec = {
                    fadeIn(
                        animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.standardSpring()
                    ) togetherWith fadeOut(
                        animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.standardSpring()
                    )
                },
                label = "resetPasswordResult"
            ) { sentMessage ->
                if (sentMessage != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = semantics.successBg,
                            border = BorderStroke(0.5.dp, semantics.success.copy(alpha = 0.25f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(KothaSpacing.lg),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MarkEmailRead,
                                    contentDescription = "Reset link sent",
                                    tint = semantics.success,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)) {
                                    Text(
                                        text = "Check your inbox",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = semantics.success
                                    )
                                    Text(
                                        text = sentMessage,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = semantics.success
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(KothaSpacing.xs))

                        KothaButton(
                            text = "Back to Login",
                            onClick = onBack,
                            modifier = Modifier.fillMaxWidth(),
                            variant = KothaButtonVariant.SECONDARY
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)) {
                        KothaTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                emailError = null
                                submitError = null
                            },
                            label = "Email",
                            placeholder = "you@example.com",
                            leadingIcon = Icons.Default.Email,
                            keyboardType = KeyboardType.Email,
                            errorText = emailError
                        )

                        KothaButton(
                            text = "Send Reset Link",
                            onClick = {
                                val validationError = Validators.validateEmailOnly(email)
                                if (validationError != null) {
                                    emailError = validationError
                                    return@KothaButton
                                }
                                userVM.forgetPassword(email) { success, message ->
                                    if (success) {
                                        performHaptic(KothaHaptics.CONFIRM)
                                        resetSentMessage = message
                                    } else {
                                        submitError = message
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            loading = loading
                        )
                    }
                }
            }
        }
    }
}
