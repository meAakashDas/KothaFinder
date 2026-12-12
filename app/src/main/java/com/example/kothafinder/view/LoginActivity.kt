package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.kothafinder.BuildConfig
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.KothaButtonVariant
import com.example.kothafinder.components.KothaTextField
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.FirebaseStatus
import com.example.kothafinder.utils.Validators
import com.example.kothafinder.viewmodel.UserViewModel

class LoginActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                LoginScreen(
                    onOpenDashboard = {
                        val intent = Intent(this, DashboardActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    },
                    onOpenForgotPassword = {
                        startActivity(Intent(this, ForgetPasswordActivity::class.java))
                    },
                    onOpenRegister = {
                        startActivity(Intent(this, RegistrationActivity::class.java))
                    }
                )
            }
        }
    }
}

@Composable
private fun LoginScreen(
    onOpenDashboard: () -> Unit,
    onOpenForgotPassword: () -> Unit,
    onOpenRegister: () -> Unit
) {
    val context = LocalContext.current
    val userVM = remember { UserViewModel(UserRepoImpl()) }
    val loading by userVM.loading.observeAsState(false)
    val semantics = kothaSemanticColors()
    val reducedMotion = rememberReducedMotion()
    val performHaptic = rememberHapticPerformer()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var authError by remember { mutableStateOf<String?>(null) }

    val isFirebaseReady = remember { FirebaseStatus.isConfigured(context) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = KothaSpacing.xl, vertical = KothaSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.lg)
        ) {
            Spacer(modifier = Modifier.height(KothaSpacing.sm))

            Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)) {
                Surface(
                    modifier = Modifier.size(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.HomeWork,
                            contentDescription = "KothaFinder",
                            modifier = Modifier.size(28.dp),
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }

                Text(
                    text = "Sign in to KothaFinder",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (!isFirebaseReady) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = semantics.warningBg,
                    border = BorderStroke(0.5.dp, semantics.warning.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(KothaSpacing.md),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "Firebase configuration notice",
                            tint = semantics.warning,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = FirebaseStatus.NOT_CONFIGURED_MESSAGE,
                            style = MaterialTheme.typography.bodySmall,
                            color = semantics.warning
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = !authError.isNullOrBlank(),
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
                        text = authError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = semantics.danger,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(KothaSpacing.md)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)) {
                KothaTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        emailError = null
                        authError = null
                    },
                    label = "Email",
                    placeholder = "you@example.com",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email,
                    errorText = emailError
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    KothaTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                            authError = null
                        },
                        label = "Password",
                        placeholder = "Enter your password",
                        leadingIcon = Icons.Default.Lock,
                        isPassword = true,
                        errorText = passwordError
                    )

                    Box(modifier = Modifier.fillMaxWidth()) {
                        TextButton(
                            onClick = {
                                performHaptic(KothaHaptics.TAP)
                                onOpenForgotPassword()
                            },
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Text(
                                text = "Forgot Password?",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            val performSignIn: (String, String) -> Unit = { targetEmail, targetPassword ->
                userVM.login(targetEmail, targetPassword) { success, message ->
                    if (success) {
                        performHaptic(KothaHaptics.CONFIRM)
                        Toast.makeText(context, "Welcome to KothaFinder!", Toast.LENGTH_SHORT).show()
                        onOpenDashboard()
                    } else {
                        authError = message
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
                KothaButton(
                    text = "Sign In",
                    onClick = {
                        val validationError = Validators.validateLogin(email, password)
                        if (validationError != null) {
                            if (validationError.contains("email", ignoreCase = true)) {
                                emailError = validationError
                            } else {
                                passwordError = validationError
                            }
                            return@KothaButton
                        }
                        performSignIn(email, password)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    loading = loading
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = KothaSpacing.xs),
                    verticalArrangement = Arrangement.spacedBy(KothaSpacing.xs)
                ) {
                    Text(
                        text = "Demo Access",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
                    ) {
                        DemoAccessChip(
                            label = "Seeker Demo",
                            enabled = !loading,
                            onClick = {
                                val demoEmail = BuildConfig.DEMO_SEEKER_EMAIL
                                val demoPass = BuildConfig.DEMO_SEEKER_PASSWORD
                                if (demoEmail.isBlank() || demoPass.isBlank()) {
                                    authError = "Demo credentials not configured in local.properties."
                                } else {
                                    emailError = null
                                    passwordError = null
                                    authError = null
                                    performSignIn(demoEmail, demoPass)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        DemoAccessChip(
                            label = "Owner Demo",
                            enabled = !loading,
                            onClick = {
                                val demoEmail = BuildConfig.DEMO_OWNER_EMAIL
                                val demoPass = BuildConfig.DEMO_OWNER_PASSWORD
                                if (demoEmail.isBlank() || demoPass.isBlank()) {
                                    authError = "Demo credentials not configured in local.properties."
                                } else {
                                    emailError = null
                                    passwordError = null
                                    authError = null
                                    performSignIn(demoEmail, demoPass)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        DemoAccessChip(
                            label = "Admin Demo",
                            enabled = !loading,
                            onClick = {
                                val demoEmail = BuildConfig.DEMO_ADMIN_EMAIL
                                val demoPass = BuildConfig.DEMO_ADMIN_PASSWORD
                                if (demoEmail.isBlank() || demoPass.isBlank()) {
                                    authError = "Demo credentials not configured in local.properties."
                                } else {
                                    emailError = null
                                    passwordError = null
                                    authError = null
                                    performSignIn(demoEmail, demoPass)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                KothaButton(
                    text = "Browse as Guest",
                    onClick = onOpenDashboard,
                    modifier = Modifier.fillMaxWidth(),
                    variant = KothaButtonVariant.SECONDARY,
                    enabled = !loading
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "New to KothaFinder?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(KothaSpacing.xs))
                TextButton(
                    onClick = {
                        performHaptic(KothaHaptics.TAP)
                        onOpenRegister()
                    }
                ) {
                    Text(
                        text = "Create Account",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun DemoAccessChip(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val performHaptic = rememberHapticPerformer()

    Surface(
        onClick = {
            performHaptic(KothaHaptics.TAP)
            onClick()
        },
        enabled = enabled,
        interactionSource = interactionSource,
        modifier = modifier
            .height(34.dp)
            .kothaPressable(interactionSource, enabled = enabled, pressedScale = 0.96f),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            0.5.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (enabled) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
