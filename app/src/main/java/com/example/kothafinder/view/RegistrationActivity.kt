package com.example.kothafinder.view

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddHomeWork
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Checkbox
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kothafinder.components.KothaButton
import com.example.kothafinder.components.KothaTextField
import com.example.kothafinder.model.UserModel
import com.example.kothafinder.repository.UserRepoImpl
import com.example.kothafinder.ui.theme.KothaFinderTheme
import com.example.kothafinder.ui.theme.KothaHaptics
import com.example.kothafinder.ui.theme.KothaMotion
import com.example.kothafinder.ui.theme.KothaSpacing
import com.example.kothafinder.ui.theme.KothaTopBar
import com.example.kothafinder.ui.theme.kothaPressable
import com.example.kothafinder.ui.theme.kothaSemanticColors
import com.example.kothafinder.ui.theme.rememberHapticPerformer
import com.example.kothafinder.ui.theme.rememberReducedMotion
import com.example.kothafinder.utils.UserRoles
import com.example.kothafinder.utils.Validators
import com.example.kothafinder.viewmodel.UserViewModel

class RegistrationActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KothaFinderTheme {
                RegistrationScreen(
                    onBack = { finish() },
                    onOpenTerms = {
                        startActivity(Intent(this, TermsActivity::class.java))
                    },
                    onOpenDashboard = {
                        val intent = Intent(this, DashboardActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                        startActivity(intent)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun RegistrationScreen(
    onBack: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenDashboard: () -> Unit
) {
    val context = LocalContext.current
    val userVM = remember { UserViewModel(UserRepoImpl()) }
    val loading by userVM.loading.observeAsState(false)
    val semantics = kothaSemanticColors()
    val reducedMotion = rememberReducedMotion()
    val performHaptic = rememberHapticPerformer()
    val scrollState = rememberScrollState()

    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf(UserRoles.SEEKER) }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var acceptedTerms by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            KothaTopBar(
                title = "Create Account",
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
                    top = innerPadding.calculateTopPadding() + KothaSpacing.sm,
                    bottom = innerPadding.calculateBottomPadding() + KothaSpacing.xl,
                    start = KothaSpacing.xl,
                    end = KothaSpacing.xl
                ),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.lg)
        ) {

            AnimatedVisibility(
                visible = !formError.isNullOrBlank(),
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
                        text = formError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = semantics.danger,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(KothaSpacing.md)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)) {
                Text(
                    text = "I am joining as",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(KothaSpacing.md)
                ) {
                    RoleSelectorCard(
                        title = "Room Seeker",
                        icon = Icons.Default.Search,
                        selected = selectedRole == UserRoles.SEEKER,
                        onClick = {
                            performHaptic(KothaHaptics.TAP)
                            selectedRole = UserRoles.SEEKER
                            formError = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                    RoleSelectorCard(
                        title = "Property Owner",
                        icon = Icons.Default.AddHomeWork,
                        selected = selectedRole == UserRoles.OWNER,
                        onClick = {
                            performHaptic(KothaHaptics.TAP)
                            selectedRole = UserRoles.OWNER
                            formError = null
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)) {

                KothaTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        formError = null
                    },
                    label = "Full Name",
                    placeholder = "Sita Shrestha",
                    leadingIcon = Icons.Default.Person
                )

                KothaTextField(
                    value = email,
                    onValueChange = {
                        email = it
                        formError = null
                    },
                    label = "Email",
                    placeholder = "you@example.com",
                    leadingIcon = Icons.Default.Email,
                    keyboardType = KeyboardType.Email
                )

                KothaTextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        formError = null
                    },
                    label = "Phone (Optional)",
                    placeholder = "9841000000",
                    leadingIcon = Icons.Default.Phone,
                    keyboardType = KeyboardType.Phone
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(KothaSpacing.md)) {

                KothaTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        formError = null
                    },
                    label = "Password",
                    placeholder = "Minimum 6 characters",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = true
                )

                KothaTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        formError = null
                    },
                    label = "Confirm Password",
                    placeholder = "Re-enter password",
                    leadingIcon = Icons.Default.Lock,
                    isPassword = true
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = (-10).dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = acceptedTerms,
                        onCheckedChange = {
                            performHaptic(KothaHaptics.TAP)
                            acceptedTerms = it
                            formError = null
                        }
                    )
                    Text(
                        text = "I agree to the ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Terms & Conditions",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable(onClick = onOpenTerms)
                    )
                }
            }

            KothaButton(
                text = "Create Account",
                onClick = {
                    val error = Validators.validateRegister(
                        name = name,
                        email = email,
                        phone = phone,
                        password = password,
                        confirmPassword = confirmPassword,
                        role = selectedRole,
                        acceptedTerms = acceptedTerms
                    )
                    if (error != null) {
                        formError = error
                        return@KothaButton
                    }
                    userVM.register(email, password) { regSuccess, regMessage, uid ->
                        if (!regSuccess || uid.isNullOrBlank()) {
                            formError = regMessage
                            return@register
                        }
                        val userModel = UserModel(
                            id = uid,
                            name = name.trim(),
                            email = email.trim(),
                            phone = phone.trim(),
                            role = selectedRole,
                            isVerified = false,
                            createdAt = System.currentTimeMillis()
                        )
                        userVM.addUserToDatabase(uid, userModel) { dbSuccess, dbMessage ->
                            if (dbSuccess) {
                                performHaptic(KothaHaptics.CONFIRM)
                                Toast.makeText(context, "Account created!", Toast.LENGTH_SHORT).show()
                                onOpenDashboard()
                            } else {
                                formError = dbMessage
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                loading = loading
            )

            Spacer(modifier = Modifier.height(KothaSpacing.md))
        }
    }
}

@Composable
private fun RoleSelectorCard(
    title: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val reducedMotion = rememberReducedMotion()

    val containerColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring(),
        label = "roleCardBg"
    )
    val borderColor by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
        },
        animationSpec = if (reducedMotion) KothaMotion.reducedTween() else KothaMotion.snappySpring(),
        label = "roleCardBorder"
    )

    Surface(
        onClick = onClick,
        modifier = modifier.kothaPressable(interactionSource, pressedScale = 0.96f),
        interactionSource = interactionSource,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 0.5.dp,
            color = borderColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(KothaSpacing.md),
            verticalArrangement = Arrangement.spacedBy(KothaSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(36.dp),
                    shape = CircleShape,
                    color = if (selected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            modifier = Modifier.size(19.dp),
                            tint = if (selected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }
                if (selected) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Selected",
                        modifier = Modifier.size(20.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
